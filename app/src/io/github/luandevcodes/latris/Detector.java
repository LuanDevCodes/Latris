package io.github.luandevcodes.latris;

// Decide se um movimento é o gesto de "duas chacoalhadas"
// Não usa nada do Android, então dá para testar no PC com leituras gravadas
//
// Ideia (a mesma do projeto aberto Chop Torch), no gesto da Motorola, o celular
// vai e volta de lado, no eixo X (o lado curto da tela). Cada chacoalhada empurra
// o X com força para um lado e depois para o outro. Duas chacoalhadas = 4 lados
// Caminhar mexe mais os eixos Y e Z, e um círculo não alterna o X tão depressa
class Detector {

    static final int NADA = 0, GESTO = 1, QUASE = 2;

    // ===== Ajustes de sensibilidade =====
    static final float LIMITE_X = 28f;        // força mínima de cada lado, em m/s² (cerca de 3 g)
    static final int LADOS_MINIMOS = 4;       // esquerda, direita, esquerda, direita
    static final long PAUSA_MAXIMA = 350_000_000L;     // 0,35 s sem força encerra o gesto
    static final long TEMPO_MAXIMO = 650_000_000L;     // do 1º ao 4º lado, no máximo 0,65 s
    static final long DESCANSO = 750_000_000L;         // tempo mínimo entre dois acionamentos

    private int ladoAtual = 0;                // +1 direita, -1 esquerda, 0 nenhum
    private int lados = 0;
    private boolean jaDisparou = false;
    private long ultimoForte = 0;
    private long ultimoGesto = -DESCANSO;

    // Hora em que cada um dos últimos lados começou
    private final long[] inicios = new long[LADOS_MINIMOS];

    // Dados do último movimento, para o registro
    int ladosContados = 0;
    float maiorForca = 0;

    // Esquece o movimento atual, para o próximo gesto começar do zero
    void recomecar() {
        lados = 0;
        ladoAtual = 0;
        jaDisparou = false;
        ultimoGesto = -DESCANSO;
    }

    // Recebe uma leitura (hora em nanossegundos) e responde NADA, GESTO ou QUASE
    int ler(long hora, float x) {
        int resposta = NADA;

        // Ficou calmo, encerra o movimento anterior
        if (lados > 0 && hora - ultimoForte > PAUSA_MAXIMA) {
            ladosContados = lados;
            if (!jaDisparou && lados >= LADOS_MINIMOS - 1) resposta = QUASE;
            lados = 0;
            ladoAtual = 0;
            jaDisparou = false;
        }

        float forca = Math.abs(x);
        if (forca < LIMITE_X) return resposta;

        if (lados == 0) maiorForca = 0;
        maiorForca = Math.max(maiorForca, forca);
        ultimoForte = hora;

        int lado = x > 0 ? 1 : -1;
        if (lado == ladoAtual) return resposta;   // ainda é o mesmo lado

        // Mudou de lado, anota a hora, reaproveitando as posições da lista
        ladoAtual = lado;
        inicios[lados % LADOS_MINIMOS] = hora;
        lados++;

        if (jaDisparou || lados < LADOS_MINIMOS || hora - ultimoGesto < DESCANSO) return resposta;

        // Os últimos 4 lados precisam ter sido rápidos
        long primeiro = inicios[lados % LADOS_MINIMOS];
        if (hora - primeiro > TEMPO_MAXIMO) return resposta;

        jaDisparou = true;   // continuar chacoalhando não aciona de novo
        ultimoGesto = hora;
        ladosContados = lados;
        return GESTO;
    }
}