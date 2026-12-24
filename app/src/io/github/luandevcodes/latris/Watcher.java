// Latris - toggles the flashlight with a double shake
// SPDX-License-Identifier: GPL-3.0-only
// No warranty, see the LICENSE file

package io.github.luandevcodes.latris;

import android.app.AlarmManager;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.hardware.TriggerEvent;
import android.hardware.TriggerEventListener;
import android.hardware.camera2.CameraAccessException;
import android.hardware.camera2.CameraCharacteristics;
import android.hardware.camera2.CameraManager;
import android.media.AudioAttributes;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.PowerManager;
import android.os.SystemClock;
import android.os.VibrationEffect;
import android.os.Vibrator;
import java.io.File;
import java.io.FileDescriptor;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

// The watcher: it stays in the background, notices the gesture and toggles the flashlight
//
// To save battery, the processor sleeps. The accelerometer stores the readings on its
// own, and the "pick up" and "tilt" sensors wake the app when there is movement
public class Watcher extends Service implements SensorEventListener {

    static final int CHECK_HOUR = 9;   // once a day, makes sure Latris is still running

    // Numbers of the sensors that wake the phone (22 = tilt detector, 25 = pick up gesture)
    static final int TYPE_TILT = 22, TYPE_PICK_UP = 25;

    static final int SAMPLING_US = 20_000;      // one reading every 20 ms (50 per second)
    static final int STORE_US = 50_000_000;     // the sensor may store up to 50 s of readings

    static final long ALERT_MS = 3000;          // time spent alert after waking up
    static final long FLUSH_EVERY_MS = 250;     // while alert, reads 4 times per second
    static final double STALE_GESTURE_S = 4;    // gestures older than this are ignored

    static final long MAX_LOG_SIZE = 200_000;   // in bytes, starts over after that

    static final int HISTORY = 100;        // readings saved with each gesture (2 seconds)
    // Numbers only (time, x, y, z), because building text 50 times per second is wasteful
    final long[] times = new long[HISTORY];
    final float[][] values = new float[HISTORY][3];
    long totalReadings = 0;

    final Handler handler = new Handler(Looper.getMainLooper());
    final Detector detector = new Detector();

    SensorManager sensors;
    Sensor accelerometer, tilt, pickUp;
    CameraManager cameras;
    PowerManager.WakeLock wakeLock;

    String torchId = null;       // back camera that has a flash
    boolean torchOn = false;
    boolean litByLatris = false;   // false when it was turned on in Quick Settings, for example
    boolean sensorsOk = false;
    boolean wakes = false;       // this phone has a sensor that wakes it
    static boolean wakeFailed = false;   // it has one, but Android refused to turn it on
    boolean screenOn = false;
    boolean reading = false;
    long alertUntil = 0;
    long runningSince = 0;

    // ---------- Starting and stopping ----------

    // Runs once, when the service is created
    @Override
    public void onCreate() {
        super.onCreate();
        runningSince = SystemClock.elapsedRealtime();

        createChannel();
        showOngoingNotification();
        setUpTorch();
        setUpSensors();
        log("STARTED sensors=" + sensorsOk + " wakes=" + wakes + " flashlight=" + (torchId != null));
    }

    // Starts the service, or asks it to stop, according to the person's choice
    // Turning off also goes through here: Android closes the app if a service that has
    // just been requested is stopped before it shows its notification
    static void sync(Context context) {
        context.startForegroundService(new Intent(context, Watcher.class));
    }

    // Runs on every request (the button on the screen, phone restart, daily check)
    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        showOngoingNotification();

        if (!SettingsProvider.isEnabled(this)) {
            cancelNextCheck();
            stopSelf(startId);   // if there is a newer request, Android keeps the service
            return START_NOT_STICKY;
        }

        // If something failed before, try again
        if (!sensorsOk) registerSensors();
        if (torchId == null) lookForTorch();

        scheduleNextCheck(this);
        return START_STICKY;   // if Android stops the service, asks Android to start it again
    }

    @Override
    public void onDestroy() {
        handler.removeCallbacksAndMessages(null);
        sensors.unregisterListener(this);

        if (pickUp != null) sensors.cancelTriggerSensor(pickUpListener, pickUp);
        unregisterReceiver(screenReceiver);
        turnOffTorch();
        cameras.unregisterTorchCallback(torchCallback);

        if (wakeLock.isHeld()) wakeLock.release();
        log("STOPPED");
        super.onDestroy();
    }

    // ---------- Sensors ----------

    void setUpSensors() {
        sensors = getSystemService(SensorManager.class);
        PowerManager power = getSystemService(PowerManager.class);
        wakeLock = power.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "latris:watcher");
        wakeLock.setReferenceCounted(false);

        accelerometer = sensors.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
        tilt = sensors.getDefaultSensor(TYPE_TILT, true);   // true = the version that wakes the phone
        pickUp = sensors.getDefaultSensor(TYPE_PICK_UP, true);
        wakes = canWake(sensors);
        if (accelerometer != null) detector.fitTo(accelerometer.getMaximumRange());

        IntentFilter filter = new IntentFilter(Intent.ACTION_SCREEN_ON);
        filter.addAction(Intent.ACTION_SCREEN_OFF);
        registerReceiver(screenReceiver, filter);

        // Read after registering, so that a change in between is not missed
        screenOn = power.isInteractive();
        registerSensors();
        if (screenOn) startReading();
    }

    // Without these sensors, the gesture only works while the screen is on
    static boolean canWake(SensorManager sensors) {
        return sensors.getDefaultSensor(TYPE_TILT, true) != null
                || sensors.getDefaultSensor(TYPE_PICK_UP, true) != null;
    }

    void registerSensors() {

        // Clears what was already on, because registering twice returns "false"
        sensors.unregisterListener(this);

        if (pickUp != null) sensors.cancelTriggerSensor(pickUpListener, pickUp);

        // Nothing would wake the app with the screen off, so the accelerometer rests too
        if (!wakes && !screenOn) return;

        boolean accelerometerOk = sensors.registerListener(
                this, accelerometer, SAMPLING_US, STORE_US, handler);
        boolean tiltOk = tilt != null && sensors.registerListener(
                this, tilt, SensorManager.SENSOR_DELAY_NORMAL, handler);
        boolean pickUpOk = armPickUp();

        // If no sensor accepted to wake the app, it works like a phone without them
        wakeFailed = canWake(sensors) && !tiltOk && !pickUpOk;
        wakes = tiltOk || pickUpOk;
        sensorsOk = accelerometerOk && !wakeFailed;
    }

    // The "pick up" sensor fires only once and turns itself off, so it must be armed again
    boolean armPickUp() {
        return pickUp != null && sensors.requestTriggerSensor(pickUpListener, pickUp);
    }

    final TriggerEventListener pickUpListener = new TriggerEventListener() {
        @Override
        public void onTrigger(TriggerEvent event) {
            stayAlert();
        }
    };

    // With the screen on, the processor is already awake, so the app reads directly
    final BroadcastReceiver screenReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            screenOn = Intent.ACTION_SCREEN_ON.equals(intent.getAction());
            if (wakes) armPickUp();   // a safeguard, in case it failed before
            else registerSensors();   // turns the accelerometer on or off with the screen
            if (screenOn) startReading();
        }
    };

    // There was movement: keeps the processor awake for a few seconds
    void stayAlert() {
        alertUntil = SystemClock.elapsedRealtime() + ALERT_MS;
        wakeLock.acquire(ALERT_MS + 500);   // releases itself when the time is up
        armPickUp();   // does nothing if it is already armed
        startReading();
    }

    void startReading() {
        if (reading) return;
        reading = true;
        handler.post(readStored);
    }

    // Asks the accelerometer for the stored readings, and repeats while needed
    final Runnable readStored = new Runnable() {
        @Override
        public void run() {
            sensors.flush(Watcher.this);
            if (screenOn || SystemClock.elapsedRealtime() < alertUntil) {
                handler.postDelayed(this, FLUSH_EVERY_MS);
            } else {
                reading = false;
            }
        }
    };

    // Every accelerometer reading and every tilt event arrives here
    @Override
    public void onSensorChanged(SensorEvent event) {
        if (event.sensor.getType() != Sensor.TYPE_ACCELEROMETER) {
            stayAlert();
            return;
        }

        // Stores the reading in place of the oldest one
        int slot = (int) (totalReadings % HISTORY);
        times[slot] = event.timestamp / 1_000_000;
        System.arraycopy(event.values, 0, values[slot], 0, 3);
        totalReadings++;

        int result = detector.read(event.timestamp, event.values[0]);
        if (result == Detector.NOTHING) return;

        // How long ago the movement happened
        double delay = (SystemClock.elapsedRealtimeNanos() - event.timestamp) / 1e9;
        String details = String.format(Locale.ROOT,
                " sides=%d force=%.0f delay=%.1fs screen=%b",
                detector.countedSides, detector.peakForce, delay, screenOn);

        if (result == Detector.ALMOST) {
            log("ALMOST" + details);
        } else if (delay > STALE_GESTURE_S) {
            log("STALE (ignored)" + details);
            detector.reset();   // so that it does not get in the way of the next gesture
        } else {
            toggleTorch();   // the flashlight comes first, writing the log can wait
            log("GESTURE" + details);
        }
        write("readings.txt", readingsAsText());
    }

    // Builds a line with the latest readings, from oldest to newest
    String readingsAsText() {
        StringBuilder line = new StringBuilder();
        for (long i = Math.max(0, totalReadings - HISTORY); i < totalReadings; i++) {
            int slot = (int) (i % HISTORY);
            float[] v = values[slot];
            line.append(String.format(Locale.ROOT, "%d,%.1f,%.1f,%.1f ",
                    times[slot], v[0], v[1], v[2]));
        }
        return line.toString();
    }

    // ---------- Flashlight ----------

    void setUpTorch() {
        cameras = getSystemService(CameraManager.class);
        lookForTorch();
        cameras.registerTorchCallback(torchCallback, handler);
    }

    // Returns the back camera with a flash, or any other one with a flash, or null
    static String findTorch(CameraManager cameras) throws CameraAccessException {
        String found = null;
        for (String id : cameras.getCameraIdList()) {
            CameraCharacteristics info = cameras.getCameraCharacteristics(id);
            if (!Boolean.TRUE.equals(info.get(CameraCharacteristics.FLASH_INFO_AVAILABLE))) continue;
            Integer facing = info.get(CameraCharacteristics.LENS_FACING);
            if (facing != null && facing == CameraCharacteristics.LENS_FACING_BACK) return id;
            if (found == null) found = id;
        }
        return found;
    }

    void lookForTorch() {
        try {
            torchId = findTorch(cameras);
        } catch (CameraAccessException | IllegalArgumentException e) {
            log("ERROR looking for the flashlight: " + e.getMessage());
        }
    }

    // Tracks the real state of the flashlight, even if you use the Quick Settings button
    final CameraManager.TorchCallback torchCallback = new CameraManager.TorchCallback() {
        @Override
        public void onTorchModeChanged(String id, boolean on) {
            // The camera service may only answer some time after the phone starts
            if (torchId == null) lookForTorch();
            if (!id.equals(torchId)) return;
            torchOn = on;
            if (!on) litByLatris = false;
        }
    };

    void toggleTorch() {
        if (torchId == null) return;
        try {
            cameras.setTorchMode(torchId, !torchOn);
            litByLatris = !torchOn;
            vibrate(this);
        } catch (CameraAccessException | IllegalArgumentException e) {
            // Happens, for example, when another app is using the camera
            log("ERROR toggling the flashlight: " + e.getMessage());
        }
    }

    // When Latris stops, the gesture can no longer turn off the light that it turned on
    void turnOffTorch() {
        if (!litByLatris) return;
        try {
            cameras.setTorchMode(torchId, false);
        } catch (CameraAccessException | IllegalArgumentException e) {
            log("ERROR turning off the flashlight: " + e.getMessage());
        }
    }

    // Vibrates for the time chosen on the screen, or does nothing if vibration is off
    static void vibrate(Context context) { vibrate(context, SettingsProvider.vibrationTime(context)); }

    static void vibrate(Context context, long time) {
        Vibrator vibrator = context.getSystemService(Vibrator.class);
        if (time <= 0 || vibrator == null) return;
        // "Alarm" type: vibrates even in silent mode or with touch vibration turned off
        vibrator.vibrate(
                VibrationEffect.createOneShot(time, VibrationEffect.DEFAULT_AMPLITUDE),
                new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ALARM).build());
    }

    // ---------- Notification ----------
    // The text is in res/values (English) and res/values-pt (Portuguese)

    void createChannel() {
        NotificationManager notifications = getSystemService(NotificationManager.class);
        notifications.createNotificationChannel(new NotificationChannel("ongoing",
                getString(R.string.channel_ongoing), NotificationManager.IMPORTANCE_LOW));
        notifications.deleteNotificationChannel("daily");   // existed until version 1.5
    }

    // Every foreground service needs an ongoing notification. From Android 13 on, it stays
    // hidden, because Latris does not ask for permission to show notifications
    void showOngoingNotification() {
        PendingIntent openScreen = PendingIntent.getActivity(this, 0,
                new Intent(this, MainActivity.class), PendingIntent.FLAG_IMMUTABLE);
        startForeground(1, new Notification.Builder(this, "ongoing")
                .setSmallIcon(R.drawable.flashlight)
                .setContentTitle(getString(R.string.running))
                .setContentIntent(openScreen)
                .build());
    }

    // ---------- Daily check ----------

    // Asks Android to call the WakeReceiver at the next 09:00, without telling the person
    static void scheduleNextCheck(Context context) {
        LocalDateTime next = LocalDate.now().atTime(CHECK_HOUR, 0);
        if (!next.isAfter(LocalDateTime.now())) next = next.plusDays(1);
        long time = next.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();

        context.getSystemService(AlarmManager.class)
                .setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, time, nextCheck(context));
    }

    void cancelNextCheck() { getSystemService(AlarmManager.class).cancel(nextCheck(this)); }

    static PendingIntent nextCheck(Context context) {
        return PendingIntent.getBroadcast(context, 0, new Intent(context, WakeReceiver.class),
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
    }

    String uptime() {
        long minutes = (SystemClock.elapsedRealtime() - runningSince) / 60_000;
        return (minutes / 1440) + " d " + (minutes / 60 % 24) + " h " + (minutes % 60) + " min";
    }

    // ---------- Log ----------

    void log(String text) { write("log.txt", text); }

    // Writes a line with the date and time to the given file
    void write(String name, String text) {
        File file = new File(getFilesDir(), name);
        boolean append = file.length() < MAX_LOG_SIZE;   // otherwise, starts over
        String time = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        try (FileWriter writer = new FileWriter(file, append)) {
            writer.write(time + " " + text + "\n");
        } catch (IOException e) {
            android.util.Log.e("Latris", "could not write the log", e);
        }
    }

    // Shows the status and the log when 'view-log.sh' asks for them
    // With the word "readings", shows the accelerometer readings of each gesture
    @Override
    protected void dump(FileDescriptor fd, PrintWriter out, String[] args) {
        boolean readings = args != null && args.length > 0 && args[0].equals("readings");
        File file = new File(getFilesDir(), readings ? "readings.txt" : "log.txt");
        out.println("Running for " + uptime() + " | sensors=" + sensorsOk
                + " | flashlight on=" + torchOn);
        try {
            // A damaged character becomes "?", instead of hiding the whole file
            out.println(new String(Files.readAllBytes(file.toPath()), StandardCharsets.UTF_8));
        } catch (IOException e) {
            out.println("no log: " + e.getMessage());
        }
    }

    // Required by Android, but not used here
    @Override public void onAccuracyChanged(Sensor sensor, int accuracy) { }
    @Override public IBinder onBind(Intent intent) { return null; }
}