package br.edu.pucgoias.corcerta;

import android.content.Context;
import android.content.SharedPreferences;

public class RecordeStore {

    private static final String ARQUIVO = "cor_certa_prefs";
    private static final String CHAVE_RECORDE = "recorde";
    private static final String CHAVE_APELIDO = "apelido";
    private static final String CHAVE_DIFICULDADE = "dificuldade";

    private final SharedPreferences prefs;

    public RecordeStore(Context context) {
        prefs = context.getSharedPreferences(ARQUIVO, Context.MODE_PRIVATE);
    }

    public int getRecorde() {
        return prefs.getInt(CHAVE_RECORDE, 0);
    }

    public boolean atualizarSeRecorde(int pontuacao) {
        if (pontuacao > getRecorde()) {
            prefs.edit().putInt(CHAVE_RECORDE, pontuacao).apply();
            return true;
        }
        return false;
    }

    public String getApelido() {
        return prefs.getString(CHAVE_APELIDO, "");
    }

    public void setApelido(String apelido) {
        prefs.edit().putString(CHAVE_APELIDO, apelido).apply();
    }

    public int getDificuldade() {
        return prefs.getInt(CHAVE_DIFICULDADE, 1);
    }

    public void setDificuldade(int dificuldade) {
        prefs.edit().putInt(CHAVE_DIFICULDADE, dificuldade).apply();
    }
}
