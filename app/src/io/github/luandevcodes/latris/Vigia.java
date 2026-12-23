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
import android.content.SharedPreferences;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.hardware.TriggerEvent;
import android.hardware.TriggerEventListener;
import android.hardware.camera2.CameraAccessException;
import android.hardware.camera2.CameraCharacteristics;
import android.hardware.camera2.CameraManager;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.PowerManager;
import android.os.SystemClock;
import android.os.VibrationAttributes;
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

// O vigia, fica em segundo plano, percebe o gesto e aciona a lanterna
//
// Para poupar bateria, o processador dorme. O acelerômetro guarda as leituras
// sozinho, e os sensores "pegar" e "inclinar" acordam o app quando há movimento
public class Vigia extends Service implements SensorEventListener {

    static final int HORA_DO_AVISO = 9;

    // Números dos sensores que acordam o celular (o Android não dá nome público a eles)
    static final int TIPO_INCLINAR = 22, TIPO_PEGAR = 25;

    static final int LEITURAS_US = 20_000;      // uma leitura a cada 20 ms (50 por segundo)
    static final int GUARDAR_US = 50_000_000;   // o sensor pode guardar até 50 s de leituras

    static final long ATENTO_MS = 3000;        // tempo atento depois de acordar
    static final long ENTRE_LEITURAS_MS = 250;  // enquanto atento, lê 4 vezes por segundo
    static final double GESTO_VELHO_S = 4;      // gesto mais antigo que isso é ignorado

    static final long REGISTRO_MAXIMO = 200_000;   // bytes, depois disso, recomeça

    static final long VIBRACAO_MS = 50;    // menor = mais leve, é um valor bom nos meus testes
    static final int ULTIMAS = 100;        // leituras guardadas com cada gesto (2 segundos)
    // Só números (hora, x, y, z), porque montar texto 50 vezes por segundo gasta à toa
    final long[] horas = new long[ULTIMAS];
    final float[][] valores = new float[ULTIMAS][3];
    long totalLeituras = 0;

    final Handler relogio = new Handler(Looper.getMainLooper());
    final Detector detector = new Detector();

    SensorManager sensores;
    Sensor acelerometro, inclinar, pegar;
    CameraManager cameras;
    PowerManager.WakeLock acordado;
    SharedPreferences memoria;   // guarda valores mesmo se o app ou o celular reiniciar

    String idLanterna = null;    // câmera traseira que tem flash
    boolean lanternaAcesa = false;
    boolean sensoresOk = false;
    boolean telaAcesa = false;
    boolean lendo = false;
    long atentoAte = 0;
    long ligadoDesde = 0;

    // ---------- Ligar e desligar ----------

    // Roda uma vez, quando o serviço nasce
    @Override
    public void onCreate() {
        super.onCreate();
        ligadoDesde = SystemClock.elapsedRealtime();
        memoria = getSharedPreferences("memoria", MODE_PRIVATE);

        criarCanais();
        mostrarNotificacaoFixa();
        prepararLanterna();
        ligarSensores();
        anotar("LIGADO sensores=" + sensoresOk + " lanterna=" + (idLanterna != null));
    }

    // Roda a cada pedido para ligar (instalação, reinício do celular, 09:00)
    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        mostrarNotificacaoFixa();

        // Se algo falhou antes, tenta de novo
        if (!sensoresOk) registrarSensores();
        if (idLanterna == null) procurarLanterna();

        // Marca antes de avisar, para não perder o aviso se der 09:00 bem agora
        marcarProximoAviso();
        avisarSePreciso();
        return START_STICKY;   // se o Android encerrar o serviço, pede para religar
    }

    @Override
    public void onDestroy() {
        relogio.removeCallbacksAndMessages(null);
        sensores.unregisterListener(this);
        
        if (pegar != null) sensores.cancelTriggerSensor(ouvintePegar, pegar);
        unregisterReceiver(ouvinteTela);
        cameras.unregisterTorchCallback(ouvinteLanterna);
        
        if (acordado.isHeld()) acordado.release();
        anotar("DESLIGADO");
        super.onDestroy();
    }

    // ---------- Sensores ----------

    void ligarSensores() {
        sensores = getSystemService(SensorManager.class);
        PowerManager energia = getSystemService(PowerManager.class);
        acordado = energia.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "latris:vigia");
        acordado.setReferenceCounted(false);

        acelerometro = sensores.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
        inclinar = sensores.getDefaultSensor(TIPO_INCLINAR, true);   // true = versão que acorda
        pegar = sensores.getDefaultSensor(TIPO_PEGAR, true);

        registrarSensores();

        IntentFilter filtro = new IntentFilter(Intent.ACTION_SCREEN_ON);
        filtro.addAction(Intent.ACTION_SCREEN_OFF);
        registerReceiver(ouvinteTela, filtro);

        telaAcesa = energia.isInteractive();
        if (telaAcesa) comecarLeituras();
    }

    void registrarSensores() {
        
        // Limpa o que já estava ligado, porque registrar duas vezes devolve "false"
        sensores.unregisterListener(this);
        
        if (pegar != null) sensores.cancelTriggerSensor(ouvintePegar, pegar);

        boolean le = sensores.registerListener(
                this, acelerometro, LEITURAS_US, GUARDAR_US, relogio);
        boolean inclina = inclinar != null && sensores.registerListener(
                this, inclinar, SensorManager.SENSOR_DELAY_NORMAL, relogio);
        boolean pega = armarPegar();
        sensoresOk = le && (inclina || pega);
    }

    // O sensor "pegar" dispara uma vez só e desliga, é preciso armar de novo
    boolean armarPegar() {
        return pegar != null && sensores.requestTriggerSensor(ouvintePegar, pegar);
    }

    final TriggerEventListener ouvintePegar = new TriggerEventListener() {
        @Override
        public void onTrigger(TriggerEvent evento) {
            ficarAtento();
        }
    };

    // Com a tela acesa o processador já está acordado, então leio direto
    final BroadcastReceiver ouvinteTela = new BroadcastReceiver() {
        @Override
        public void onReceive(Context contexto, Intent intent) {
            telaAcesa = Intent.ACTION_SCREEN_ON.equals(intent.getAction());
            armarPegar();   // garantia, caso tenha falhado antes
            if (telaAcesa) comecarLeituras();
        }
    };

    // Houve movimento, segura o processador acordado por alguns segundos
    void ficarAtento() {
        atentoAte = SystemClock.elapsedRealtime() + ATENTO_MS;
        acordado.acquire(ATENTO_MS + 500);   // solta sozinho no fim do prazo
        armarPegar();   // se já estiver armado, não faz nada
        comecarLeituras();
    }

    void comecarLeituras() {
        if (lendo) return;
        lendo = true;
        relogio.post(lerGuardadas);
    }

    // Pede ao acelerômetro as leituras guardadas e se repete enquanto for preciso
    final Runnable lerGuardadas = new Runnable() {
        @Override
        public void run() {
            sensores.flush(Vigia.this);
            if (telaAcesa || SystemClock.elapsedRealtime() < atentoAte) {
                relogio.postDelayed(this, ENTRE_LEITURAS_MS);
            } else {
                lendo = false;
            }
        }
    };

    // Chega aqui cada leitura do acelerômetro e cada aviso de inclinação
    @Override
    public void onSensorChanged(SensorEvent evento) {
        if (evento.sensor.getType() != Sensor.TYPE_ACCELEROMETER) {
            ficarAtento();
            return;
        }

        // Guarda a leitura no lugar da mais antiga
        int lugar = (int) (totalLeituras % ULTIMAS);
        horas[lugar] = evento.timestamp / 1_000_000;
        System.arraycopy(evento.values, 0, valores[lugar], 0, 3);
        totalLeituras++;

        int resposta = detector.ler(evento.timestamp, evento.values[0]);
        if (resposta == Detector.NADA) return;

        // Há quanto tempo o movimento aconteceu
        double atraso = (SystemClock.elapsedRealtimeNanos() - evento.timestamp) / 1e9;
        String dados = String.format(Locale.ROOT,
                " lados=%d forca=%.0f atraso=%.1fs tela=%b",
                detector.ladosContados, detector.maiorForca, atraso, telaAcesa);

        if (resposta == Detector.QUASE) {
            anotar("QUASE" + dados);
        } else if (atraso > GESTO_VELHO_S) {
            anotar("VELHO (ignorado)" + dados);
            detector.recomecar();   // para não atrapalhar o próximo gesto
        } else {
            trocarLanterna();   // primeiro a lanterna, gravar o registro pode esperar
            anotar("GESTO" + dados);
        }
        escrever("leituras.txt", textoDasLeituras());
    }

    // Monta uma linha com as últimas leituras, da mais antiga para a mais nova
    String textoDasLeituras() {
        StringBuilder linha = new StringBuilder();
        for (long i = Math.max(0, totalLeituras - ULTIMAS); i < totalLeituras; i++) {
            int lugar = (int) (i % ULTIMAS);
            float[] v = valores[lugar];
            linha.append(String.format(Locale.ROOT, "%d,%.1f,%.1f,%.1f ",
                    horas[lugar], v[0], v[1], v[2]));
        }
        return linha.toString();
    }

    // ---------- Lanterna ----------

    void prepararLanterna() {
        cameras = getSystemService(CameraManager.class);
        procurarLanterna();
        cameras.registerTorchCallback(ouvinteLanterna, relogio);
    }

    void procurarLanterna() {
        try {
            for (String id : cameras.getCameraIdList()) {
                CameraCharacteristics ficha = cameras.getCameraCharacteristics(id);
                Boolean temFlash = ficha.get(CameraCharacteristics.FLASH_INFO_AVAILABLE);
                Integer lado = ficha.get(CameraCharacteristics.LENS_FACING);
                if (Boolean.TRUE.equals(temFlash) && lado != null
                        && lado == CameraCharacteristics.LENS_FACING_BACK) {
                    idLanterna = id;
                    break;
                }
            }
        } catch (CameraAccessException | IllegalArgumentException e) {
            anotar("ERRO ao procurar a lanterna: " + e.getMessage());
        }
    }

    // Avisa o estado real da lanterna, mesmo se você usar o botão do painel
    final CameraManager.TorchCallback ouvinteLanterna = new CameraManager.TorchCallback() {
        @Override
        public void onTorchModeChanged(String id, boolean acesa) {
            if (id.equals(idLanterna)) lanternaAcesa = acesa;
        }
    };

    void trocarLanterna() {
        if (idLanterna == null) return;
        try {
            cameras.setTorchMode(idLanterna, !lanternaAcesa);
            // Tipo "alarme", vibra mesmo com a vibração de toque desligada ou no silencioso
            getSystemService(Vibrator.class).vibrate(
                    VibrationEffect.createOneShot(VIBRACAO_MS, VibrationEffect.DEFAULT_AMPLITUDE),
                    VibrationAttributes.createForUsage(VibrationAttributes.USAGE_ALARM));
        } catch (CameraAccessException | IllegalArgumentException e) {
            // Acontece, por exemplo, com a câmera aberta em outro app
            anotar("ERRO na lanterna: " + e.getMessage());
        }
    }

    // ---------- Notificações ----------

    void criarCanais() {
        NotificationManager avisos = getSystemService(NotificationManager.class);
        avisos.createNotificationChannel(new NotificationChannel(
                "fixa", "Latris ligado (fixa)", NotificationManager.IMPORTANCE_LOW));
        avisos.createNotificationChannel(new NotificationChannel(
                "diario", "Aviso diário", NotificationManager.IMPORTANCE_DEFAULT));
    }

    // Todo serviço contínuo precisa de uma notificação fixa
    void mostrarNotificacaoFixa() {
        startForeground(1, new Notification.Builder(this, "fixa")
                .setSmallIcon(R.drawable.lanterna)
                .setContentTitle("Latris ligado")
                .build());
    }

    // Envia o aviso se já passou das 09:00 e o de hoje ainda não foi enviado
    void avisarSePreciso() {
        String hoje = LocalDate.now().toString();
        if (LocalDateTime.now().getHour() < HORA_DO_AVISO) return;
        if (hoje.equals(memoria.getString("ultimoAviso", ""))) return;

        boolean tudoOk = sensoresOk && idLanterna != null;
        String titulo = tudoOk ? "Latris: tudo certo" : "Latris: há um problema";
        String texto = "Ligado há " + tempoLigado()
                + (sensoresOk ? "" : ". Sensores com falha")
                + (idLanterna != null ? "" : ". Lanterna não encontrada");

        getSystemService(NotificationManager.class).notify(2,
                new Notification.Builder(this, "diario")
                        .setSmallIcon(R.drawable.lanterna)
                        .setContentTitle(titulo)
                        .setContentText(texto)
                        .build());

        memoria.edit().putString("ultimoAviso", hoje).apply();
        anotar("AVISO " + titulo + " | " + texto);
    }

    // Pede ao Android para chamar o Despertador nas próximas 09:00
    void marcarProximoAviso() {
        LocalDateTime proximo = LocalDate.now().atTime(HORA_DO_AVISO, 0);
        if (!proximo.isAfter(LocalDateTime.now())) proximo = proximo.plusDays(1);
        long hora = proximo.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();

        PendingIntent chamada = PendingIntent.getBroadcast(this, 0,
                new Intent(this, Despertador.class),
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
        getSystemService(AlarmManager.class)
                .setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, hora, chamada);
    }

    String tempoLigado() {
        long minutos = (SystemClock.elapsedRealtime() - ligadoDesde) / 60_000;
        return (minutos / 1440) + " d " + (minutos / 60 % 24) + " h " + (minutos % 60) + " min";
    }

    // ---------- Registro ----------

    void anotar(String texto) { escrever("registro.txt", texto); }

    // Escreve uma linha com data e hora no arquivo pedido
    void escrever(String nome, String texto) {
        File arquivo = new File(getFilesDir(), nome);
        boolean continuar = arquivo.length() < REGISTRO_MAXIMO;   // senão, começa de novo
        String hora = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM HH:mm:ss"));
        try (FileWriter escritor = new FileWriter(arquivo, continuar)) {
            escritor.write(hora + " " + texto + "\n");
        } catch (IOException e) {
            android.util.Log.e("Vigia", "nao consegui anotar", e);
        }
    }

    // Mostra o estado e o registro quando o 'ver-registro.sh' pede
    // Com a palavra "leituras", mostra os números do acelerômetro de cada gesto
    @Override
    protected void dump(FileDescriptor fd, PrintWriter saida, String[] args) {
        boolean leituras = args != null && args.length > 0 && args[0].equals("leituras");
        File arquivo = new File(getFilesDir(), leituras ? "leituras.txt" : "registro.txt");
        saida.println("Ligado há " + tempoLigado() + " | sensores=" + sensoresOk
                + " | lanterna acesa=" + lanternaAcesa);
        try {
            // Um caractere estragado vira "?", em vez de esconder o arquivo inteiro
            saida.println(new String(Files.readAllBytes(arquivo.toPath()), StandardCharsets.UTF_8));
        } catch (IOException e) {
            saida.println("sem registro: " + e.getMessage());
        }
    }

    // Exigidos pelo Android, mas sem uso aqui
    @Override public void onAccuracyChanged(Sensor sensor, int precisao) { }
    @Override public IBinder onBind(Intent intent) { return null; }
}