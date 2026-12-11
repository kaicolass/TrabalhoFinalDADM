package br.edu.pucgoias.corcerta;

import org.json.JSONException;
import org.json.JSONObject;

public class Partida {

    private final String jogador;
    private final String data;
    private final int pontuacao;
    private final int duracao;
    private final boolean novoRecorde;

    public Partida(String jogador, String data, int pontuacao, int duracao, boolean novoRecorde) {
        this.jogador = jogador;
        this.data = data;
        this.pontuacao = pontuacao;
        this.duracao = duracao;
        this.novoRecorde = novoRecorde;
    }

    public String getJogador() {
        return jogador;
    }

    public String getData() {
        return data;
    }

    public int getPontuacao() {
        return pontuacao;
    }

    public int getDuracao() {
        return duracao;
    }

    public boolean isNovoRecorde() {
        return novoRecorde;
    }

    public JSONObject toJson() throws JSONException {
        JSONObject json = new JSONObject();
        json.put("jogador", jogador);
        json.put("data", data);
        json.put("pontuacao", pontuacao);
        json.put("duracao", duracao);
        json.put("novoRecorde", novoRecorde);
        return json;
    }

    public static Partida fromJson(JSONObject json) {
        return new Partida(
                json.optString("jogador", "?"),
                json.optString("data", ""),
                json.optInt("pontuacao", 0),
                json.optInt("duracao", 0),
                json.optBoolean("novoRecorde", false));
    }
}
