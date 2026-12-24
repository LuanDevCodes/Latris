// Latris - toggles the flashlight with a double shake
// SPDX-License-Identifier: GPL-3.0-only
// No warranty, see the LICENSE file

package io.github.luandevcodes.latris;

import android.app.ActivityManager;
import android.content.ContentProvider;
import android.content.ContentValues;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.hardware.Sensor;
import android.hardware.SensorManager;
import android.hardware.camera2.CameraAccessException;
import android.hardware.camera2.CameraManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.PowerManager;
import android.os.Vibrator;

// Keeps the person's choices and tells the screen what this phone can do
//
// The screen runs in a separate process, to free its memory when it closes. Two processes
// cannot safely share a settings file, so the screen asks this class, which lives with the
// service. Only Latris itself can use it (exported=false in the manifest)
public class SettingsProvider extends ContentProvider {

    static final Uri ADDRESS = Uri.parse("content://io.github.luandevcodes.latris.settings");

    // Vibration time of each level, in milliseconds: light, medium and strong
    static final long[] VIBRATION_MS = {30, 50, 100};

    static SharedPreferences settings(Context context) {
        return context.getSharedPreferences("settings", Context.MODE_PRIVATE);
    }

    // Latris starts off: the person decides when to turn it on
    static boolean isEnabled(Context context) {
        return settings(context).getBoolean("enabled", false);
    }

    static long vibrationTime(Context context) {
        if (!settings(context).getBoolean("vibration", true)) return 0;
        return VIBRATION_MS[level(context)];
    }

    static int level(Context context) {
        int level = settings(context).getInt("level", 1);
        return Math.max(0, Math.min(level, VIBRATION_MS.length - 1));
    }

    // "get" only reads the state, and "set" saves one choice first. Both return the state
    @Override
    public Bundle call(String method, String name, Bundle data) {
        Context context = getContext();
        if ("set".equals(method) && name != null && data != null) {
            SharedPreferences.Editor editor = settings(context).edit();
            if (name.equals("level")) editor.putInt(name, data.getInt("value", 1));
            else if (name.equals("enabled") || name.equals("vibration"))
                editor.putBoolean(name, data.getBoolean("value"));
            editor.apply();
        }
        return state(context);
    }

    Bundle state(Context context) {
        SensorManager sensors = context.getSystemService(SensorManager.class);
        Bundle state = new Bundle();
        state.putString("language", context.getString(R.string.language));

        // Choices
        state.putBoolean("enabled", isEnabled(context));
        state.putBoolean("vibration", settings(context).getBoolean("vibration", true));
        state.putInt("level", level(context));

        // What this phone has
        Sensor accelerometer = sensors.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
        state.putBoolean("flash", hasFlash(context));
        state.putBoolean("accelerometer", accelerometer != null);
        state.putBoolean("wakes", Watcher.canWake(sensors) && !Watcher.wakeFailed);
        // Without its own memory, the accelerometer loses what happens while the phone sleeps
        state.putBoolean("stores", accelerometer != null && accelerometer.getFifoMaxEventCount() > 0);
        state.putBoolean("vibrator", context.getSystemService(Vibrator.class).hasVibrator());
        state.putBoolean("unrestricted", isUnrestricted(context));
        return state;
    }

    // Some phones say they have a flash, but no camera has one. So this looks at the cameras too
    static boolean hasFlash(Context context) {
        if (!context.getPackageManager().hasSystemFeature(PackageManager.FEATURE_CAMERA_FLASH)) return false;
        CameraManager cameras = context.getSystemService(CameraManager.class);
        try {
            // An empty list means that the cameras have not answered yet, so it proves nothing
            return cameras.getCameraIdList().length == 0 || Watcher.findTorch(cameras) != null;
        } catch (CameraAccessException | IllegalArgumentException e) {
            return true;
        }
    }

    // True when Android will not stop Latris to save battery
    static boolean isUnrestricted(Context context) {
        if (Build.VERSION.SDK_INT >= 28
                && context.getSystemService(ActivityManager.class).isBackgroundRestricted()) return false;
        return context.getSystemService(PowerManager.class)
                .isIgnoringBatteryOptimizations(context.getPackageName());
    }

    // Required by Android, but not used here
    @Override public boolean onCreate() { return true; }
    @Override public Cursor query(Uri u, String[] p, String s, String[] a, String o) { return null; }
    @Override public String getType(Uri uri) { return null; }
    @Override public Uri insert(Uri uri, ContentValues values) { return null; }
    @Override public int delete(Uri uri, String s, String[] a) { return 0; }
    @Override public int update(Uri uri, ContentValues v, String s, String[] a) { return 0; }
}