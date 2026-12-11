package br.edu.pucgoias.corcerta;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButtonToggleGroup;

import java.util.List;

public class HistoryActivity extends AppCompatActivity {

    private static final String ORDEM_RECENTES = "recentes";
    private static final String ORDEM_TOP = "top";
    private static final int LIMITE = 10;

    private ApiClient api;
    private PartidaAdapter adapter;
    private RecyclerView lista;
    private ProgressBar carregando;
    private TextView txtStatus;
    private Button btnTentar;
    private String ordemAtual = ORDEM_RECENTES;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);
        Ui.aplicarMargens(findViewById(R.id.raiz));

        api = new ApiClient(this);
        lista = findViewById(R.id.lista);
        carregando = findViewById(R.id.carregando);
        txtStatus = findViewById(R.id.txtStatus);
        btnTentar = findViewById(R.id.btnTentar);
        MaterialButtonToggleGroup grupo = findViewById(R.id.grupoFiltro);

        adapter = new PartidaAdapter();
        lista.setLayoutManager(new LinearLayoutManager(this));
        lista.setAdapter(adapter);

        grupo.addOnButtonCheckedListener((g, id, marcado) -> {
            if (marcado) {
                ordemAtual = id == R.id.btnTop ? ORDEM_TOP : ORDEM_RECENTES;
                carregar();
            }
        });
        btnTentar.setOnClickListener(v -> carregar());
        findViewById(R.id.btnVoltar).setOnClickListener(v -> finish());

        carregar();
    }

    private void carregar() {
        carregando.setVisibility(View.VISIBLE);
        lista.setVisibility(View.GONE);
        txtStatus.setVisibility(View.GONE);
        btnTentar.setVisibility(View.GONE);
        api.consultarPartidas(ordemAtual, LIMITE, new ApiClient.Callback<List<Partida>>() {
            @Override
            public void onSucesso(List<Partida> partidas) {
                carregando.setVisibility(View.GONE);
                if (partidas.isEmpty()) {
                    mostrarStatus(getString(R.string.sem_registros), false);
                    return;
                }
                adapter.setPartidas(partidas, ORDEM_TOP.equals(ordemAtual));
                lista.setVisibility(View.VISIBLE);
            }

            @Override
            public void onFalha(String erro) {
                carregando.setVisibility(View.GONE);
                mostrarStatus(getString(R.string.falha_consulta), true);
            }
        });
    }

    private void mostrarStatus(String mensagem, boolean permitirTentar) {
        txtStatus.setText(mensagem);
        txtStatus.setVisibility(View.VISIBLE);
        btnTentar.setVisibility(permitirTentar ? View.VISIBLE : View.GONE);
    }
}
