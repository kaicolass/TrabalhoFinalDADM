package br.edu.pucgoias.corcerta;

import android.animation.ArgbEvaluator;
import android.animation.ValueAnimator;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Random;

public class GameActivity extends AppCompatActivity {

    public static final String EXTRA_DIFICULDADE = "dificuldade";

    private static final String[] NOMES = {"VERMELHO", "AZUL", "VERDE", "AMARELO", "ROXO", "LARANJA"};
    private static final int[] CORES = {R.color.vermelho, R.color.azul, R.color.verde, R.color.amarelo, R.color.roxo, R.color.laranja};
    private static final int[] TEMPOS = {45000, 30000, 30000};
    private static final int[] QTD_CORES = {4, 4, 6};
    private static final int PENALIDADE_MS = 2000;
    private static final int TICK_MS = 100;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Random random = new Random();
    private final List<Integer> ordemBotoes = new ArrayList<>();

    private View raiz;
    private TextView txtPontos;
    private TextView txtTempo;
    private TextView txtInstrucao;
    private TextView txtPalavra;
    private TextView txtCombo;
    private TextView txtFeedback;
    private ProgressBar barraTempo;
    private MaterialButton[] botoes;

    private RecordeStore store;
    private ApiClient api;
    private int dificuldade;
    private int tempoTotal;
    private int tempoRestante;
    private long tempoDecorrido;
    private long ultimoTick;
    private int pontos;
    private int acertos;
    private int erros;
    private int sequencia;
    private int melhorSequencia;
    private int indicePalavra;
    private int indiceTinta;
    private boolean perguntaCor;
    private boolean rodando;
    private boolean encerrada;
    private boolean dialogoAberto;

    private final Runnable tick = new Runnable() {
        @Override
        public void run() {
            long agora = SystemClock.elapsedRealtime();
            long passou = agora - ultimoTick;
            ultimoTick = agora;
            tempoRestante -= passou;
            tempoDecorrido += passou;
            atualizarTempo();
            if (tempoRestante <= 0) {
                encerrar();
            } else {
                handler.postDelayed(this, TICK_MS);
            }
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_game);
        raiz = findViewById(R.id.raiz);
        Ui.aplicarMargens(raiz);

        store = new RecordeStore(this);
        api = new ApiClient(this);
        dificuldade = getIntent().getIntExtra(EXTRA_DIFICULDADE, 1);

        txtPontos = findViewById(R.id.txtPontos);
        txtTempo = findViewById(R.id.txtTempo);
        txtInstrucao = findViewById(R.id.txtInstrucao);
        txtPalavra = findViewById(R.id.txtPalavra);
        txtCombo = findViewById(R.id.txtCombo);
        txtFeedback = findViewById(R.id.txtFeedback);
        barraTempo = findViewById(R.id.barraTempo);
        botoes = new MaterialButton[]{
                findViewById(R.id.btnCor1), findViewById(R.id.btnCor2), findViewById(R.id.btnCor3),
                findViewById(R.id.btnCor4), findViewById(R.id.btnCor5), findViewById(R.id.btnCor6)};

        for (int i = 0; i < botoes.length; i++) {
            final int posicao = i;
            botoes[i].setOnClickListener(v -> responder(ordemBotoes.get(posicao)));
            botoes[i].setVisibility(i < QTD_CORES[dificuldade] ? View.VISIBLE : View.GONE);
        }

        findViewById(R.id.btnDesistir).setOnClickListener(v -> confirmarDesistencia());
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                confirmarDesistencia();
            }
        });

        iniciarPartida();
    }

    @Override
    protected void onPause() {
        super.onPause();
        pausar();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (!dialogoAberto) {
            retomar();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        handler.removeCallbacksAndMessages(null);
    }

    private void iniciarPartida() {
        tempoTotal = TEMPOS[dificuldade];
        tempoRestante = tempoTotal;
        tempoDecorrido = 0;
        pontos = 0;
        acertos = 0;
        erros = 0;
        sequencia = 0;
        melhorSequencia = 0;
        encerrada = false;
        barraTempo.setMax(tempoTotal);
        atualizarPlacar();
        atualizarTempo();
        novaRodada();
        retomar();
    }

    private void pausar() {
        if (rodando) {
            rodando = false;
            handler.removeCallbacks(tick);
        }
    }

    private void retomar() {
        if (!rodando && !encerrada) {
            rodando = true;
            ultimoTick = SystemClock.elapsedRealtime();
            handler.postDelayed(tick, TICK_MS);
        }
    }

    private void novaRodada() {
        int qtd = QTD_CORES[dificuldade];
        indicePalavra = random.nextInt(qtd);
        do {
            indiceTinta = random.nextInt(qtd);
        } while (indiceTinta == indicePalavra && random.nextInt(4) != 0);
        perguntaCor = dificuldade == 0 || random.nextBoolean();

        txtInstrucao.setText(perguntaCor ? R.string.toque_cor : R.string.toque_palavra);
        txtPalavra.setText(NOMES[indicePalavra]);
        txtPalavra.setTextColor(ContextCompat.getColor(this, CORES[indiceTinta]));
        txtPalavra.setScaleX(0.6f);
        txtPalavra.setScaleY(0.6f);
        txtPalavra.animate().scaleX(1f).scaleY(1f).setDuration(180).start();

        ordemBotoes.clear();
        for (int i = 0; i < qtd; i++) {
            ordemBotoes.add(i);
        }
        if (dificuldade == 2) {
            Collections.shuffle(ordemBotoes, random);
        }
        for (int i = 0; i < qtd; i++) {
            int cor = ordemBotoes.get(i);
            botoes[i].setText(NOMES[cor]);
            botoes[i].setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(this, CORES[cor])));
            botoes[i].setTextColor(cor == 3 ? Color.BLACK : Color.WHITE);
        }
    }

    private void responder(int corEscolhida) {
        if (!rodando || encerrada) {
            return;
        }
        int correta = perguntaCor ? indiceTinta : indicePalavra;
        if (corEscolhida == correta) {
            sequencia++;
            acertos++;
            melhorSequencia = Math.max(melhorSequencia, sequencia);
            int ganho = 10 + Math.min(sequencia - 1, 5) * 2;
            pontos += ganho;
            mostrarFeedback("+" + ganho, R.color.acerto);
        } else {
            sequencia = 0;
            erros++;
            pontos = Math.max(0, pontos - 5);
            tempoRestante -= PENALIDADE_MS;
            mostrarFeedback("-5  -2s", R.color.erro);
            txtPalavra.animate().translationX(25f).setDuration(50)
                    .withEndAction(() -> txtPalavra.animate().translationX(0f).setDuration(50).start()).start();
        }
        atualizarPlacar();
        atualizarTempo();
        if (tempoRestante <= 0) {
            encerrar();
        } else {
            novaRodada();
        }
    }

    private void mostrarFeedback(String texto, int corRes) {
        int cor = ContextCompat.getColor(this, corRes);
        ValueAnimator animador = ValueAnimator.ofObject(new ArgbEvaluator(), cor, ContextCompat.getColor(this, R.color.fundo));
        animador.setDuration(350);
        animador.addUpdateListener(a -> raiz.setBackgroundColor((int) a.getAnimatedValue()));
        animador.start();

        txtFeedback.setText(texto);
        txtFeedback.setTextColor(cor == ContextCompat.getColor(this, R.color.acerto) ? Color.GREEN : Color.RED);
        txtFeedback.setAlpha(1f);
        txtFeedback.setTranslationY(0f);
        txtFeedback.animate().alpha(0f).translationY(-60f).setDuration(600).start();
    }

    private void atualizarPlacar() {
        txtPontos.setText(String.valueOf(pontos));
        if (sequencia >= 2) {
            txtCombo.setText(getString(R.string.combo, sequencia));
            txtCombo.setVisibility(View.VISIBLE);
        } else {
            txtCombo.setVisibility(View.INVISIBLE);
        }
    }

    private void atualizarTempo() {
        int restante = Math.max(0, tempoRestante);
        txtTempo.setText(String.format(Locale.getDefault(), "%.1fs", restante / 1000f));
        barraTempo.setProgress(restante);
        txtTempo.setTextColor(restante < 5000 ? Color.RED : Color.WHITE);
    }

    private void encerrar() {
        if (encerrada) {
            return;
        }
        pausar();
        encerrada = true;
        tempoRestante = 0;
        atualizarTempo();

        boolean novoRecorde = store.atualizarSeRecorde(pontos);
        int duracao = Math.round(tempoDecorrido / 1000f);
        String data = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(new Date());
        Partida partida = new Partida(store.getApelido(), data, pontos, duracao, novoRecorde);
        registrar(partida);

        dialogoAberto = true;
        new MaterialAlertDialogBuilder(this)
                .setTitle(novoRecorde ? R.string.fim_novo_recorde : R.string.fim_titulo)
                .setMessage(getString(R.string.fim_mensagem, pontos, acertos, erros, melhorSequencia))
                .setCancelable(false)
                .setPositiveButton(R.string.jogar_novamente, (d, w) -> {
                    dialogoAberto = false;
                    iniciarPartida();
                })
                .setNegativeButton(R.string.tela_inicial, (d, w) -> finish())
                .show();
    }

    private void registrar(Partida partida) {
        api.registrarPartida(partida, new ApiClient.Callback<JSONObject>() {
            @Override
            public void onSucesso(JSONObject resultado) {
                Toast.makeText(GameActivity.this, R.string.enviado, Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onFalha(String erro) {
                Toast.makeText(GameActivity.this, R.string.falha_envio, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void confirmarDesistencia() {
        if (encerrada) {
            finish();
            return;
        }
        pausar();
        dialogoAberto = true;
        AlertDialog dialogo = new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.desistir_titulo)
                .setMessage(R.string.desistir_mensagem)
                .setPositiveButton(R.string.sim, (d, w) -> finish())
                .setNegativeButton(R.string.continuar, null)
                .create();
        dialogo.setOnDismissListener(d -> {
            dialogoAberto = false;
            if (!isFinishing()) {
                retomar();
            }
        });
        dialogo.show();
    }
}
