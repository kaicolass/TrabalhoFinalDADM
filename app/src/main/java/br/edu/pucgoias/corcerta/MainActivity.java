package br.edu.pucgoias.corcerta;

import android.content.Intent;
import android.os.Bundle;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

public class MainActivity extends AppCompatActivity {

    private RecordeStore store;
    private TextView txtRecorde;
    private EditText edtApelido;
    private RadioGroup grupoDificuldade;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        Ui.aplicarMargens(findViewById(R.id.raiz));

        store = new RecordeStore(this);
        txtRecorde = findViewById(R.id.txtRecorde);
        edtApelido = findViewById(R.id.edtApelido);
        grupoDificuldade = findViewById(R.id.grupoDificuldade);
        TextView txtTitulo = findViewById(R.id.txtTitulo);
        Button btnJogar = findViewById(R.id.btnJogar);
        Button btnHistorico = findViewById(R.id.btnHistorico);

        txtTitulo.setText(tituloColorido());
        edtApelido.setText(store.getApelido());
        grupoDificuldade.check(idDaDificuldade(store.getDificuldade()));

        btnJogar.setOnClickListener(v -> iniciarPartida());
        btnHistorico.setOnClickListener(v -> startActivity(new Intent(this, HistoryActivity.class)));
    }

    @Override
    protected void onResume() {
        super.onResume();
        txtRecorde.setText(String.valueOf(store.getRecorde()));
    }

    private void iniciarPartida() {
        String apelido = edtApelido.getText().toString().trim();
        if (apelido.isEmpty()) {
            edtApelido.setError(getString(R.string.apelido));
            edtApelido.requestFocus();
            return;
        }
        int dificuldade = dificuldadeSelecionada();
        store.setApelido(apelido);
        store.setDificuldade(dificuldade);
        Intent intent = new Intent(this, GameActivity.class);
        intent.putExtra(GameActivity.EXTRA_DIFICULDADE, dificuldade);
        startActivity(intent);
    }

    private int dificuldadeSelecionada() {
        int id = grupoDificuldade.getCheckedRadioButtonId();
        if (id == R.id.rbFacil) {
            return 0;
        }
        if (id == R.id.rbDificil) {
            return 2;
        }
        return 1;
    }

    private int idDaDificuldade(int dificuldade) {
        if (dificuldade == 0) {
            return R.id.rbFacil;
        }
        if (dificuldade == 2) {
            return R.id.rbDificil;
        }
        return R.id.rbNormal;
    }

    private SpannableString tituloColorido() {
        String titulo = getString(R.string.app_name).toUpperCase();
        int[] cores = {R.color.vermelho, R.color.azul, R.color.verde, R.color.amarelo, R.color.roxo, R.color.laranja};
        SpannableString texto = new SpannableString(titulo);
        int indice = 0;
        for (int i = 0; i < titulo.length(); i++) {
            if (titulo.charAt(i) == ' ') {
                continue;
            }
            int cor = ContextCompat.getColor(this, cores[indice++ % cores.length]);
            texto.setSpan(new ForegroundColorSpan(cor), i, i + 1, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
        return texto;
    }
}
