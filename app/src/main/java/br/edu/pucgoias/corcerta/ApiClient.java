package br.edu.pucgoias.corcerta;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ApiClient {

    public interface Callback<T> {
        void onSucesso(T resultado);

        void onFalha(String erro);
    }

    private static final String TAG = "WebService";
    private static final int TIMEOUT = 5000;
    private static final ExecutorService executor = Executors.newSingleThreadExecutor();
    private static final Handler principal = new Handler(Looper.getMainLooper());

    private final String baseUrl;

    public ApiClient(Context context) {
        baseUrl = context.getString(R.string.api_base_url);
    }

    public void registrarPartida(Partida partida, Callback<JSONObject> callback) {
        executor.execute(() -> {
            try {
                String corpo = partida.toJson().toString();
                String resposta = requisitar("POST", baseUrl + "/partidas", corpo);
                JSONObject json = new JSONObject(resposta);
                principal.post(() -> callback.onSucesso(json));
            } catch (Exception e) {
                Log.e(TAG, "Falha no POST", e);
                principal.post(() -> callback.onFalha(e.getMessage()));
            }
        });
    }

    public void consultarPartidas(String ordem, int limite, Callback<List<Partida>> callback) {
        executor.execute(() -> {
            try {
                String url = baseUrl + "/partidas?ordem=" + ordem + "&limite=" + limite;
                JSONArray array = new JSONArray(requisitar("GET", url, null));
                List<Partida> partidas = new ArrayList<>();
                for (int i = 0; i < array.length(); i++) {
                    partidas.add(Partida.fromJson(array.getJSONObject(i)));
                }
                principal.post(() -> callback.onSucesso(partidas));
            } catch (Exception e) {
                Log.e(TAG, "Falha no GET", e);
                principal.post(() -> callback.onFalha(e.getMessage()));
            }
        });
    }

    private String requisitar(String metodo, String endereco, String corpo) throws Exception {
        Log.d(TAG, metodo + " " + endereco + (corpo != null ? " JSON enviado: " + corpo : ""));
        HttpURLConnection conexao = (HttpURLConnection) new URL(endereco).openConnection();
        try {
            conexao.setRequestMethod(metodo);
            conexao.setConnectTimeout(TIMEOUT);
            conexao.setReadTimeout(TIMEOUT);
            conexao.setRequestProperty("Accept", "application/json");
            if (corpo != null) {
                conexao.setDoOutput(true);
                conexao.setRequestProperty("Content-Type", "application/json; charset=utf-8");
                try (OutputStream saida = conexao.getOutputStream()) {
                    saida.write(corpo.getBytes(StandardCharsets.UTF_8));
                }
            }
            int status = conexao.getResponseCode();
            InputStream entrada = status < 400 ? conexao.getInputStream() : conexao.getErrorStream();
            String resposta = ler(entrada);
            Log.d(TAG, "HTTP " + status + " JSON recebido: " + resposta);
            if (status >= 400) {
                throw new Exception("HTTP " + status);
            }
            return resposta;
        } finally {
            conexao.disconnect();
        }
    }

    private String ler(InputStream entrada) throws Exception {
        if (entrada == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        try (BufferedReader leitor = new BufferedReader(new InputStreamReader(entrada, StandardCharsets.UTF_8))) {
            String linha;
            while ((linha = leitor.readLine()) != null) {
                sb.append(linha);
            }
        }
        return sb.toString();
    }
}
