package io.github.luandevcodes.latris;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.util.Log;

// O Android chama esta classe quando o celular liga, quando o app é
// atualizado e no horário do aviso. Ela só garante que o vigia esteja ligado
public class Despertador extends BroadcastReceiver {
    @Override
    public void onReceive(Context contexto, Intent intent) {
        try {
            contexto.startForegroundService(new Intent(contexto, Vigia.class));
        } catch (IllegalStateException e) {
            // Acontece se a bateria do app não estiver como "sem restrição".
            Log.e("Vigia", "o Android nao deixou ligar o servico", e);
        }
    }
}