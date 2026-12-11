package br.edu.pucgoias.corcerta;

import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class PartidaAdapter extends RecyclerView.Adapter<PartidaAdapter.ViewHolder> {

    private static final int[] CORES_PODIO = {R.color.ouro, R.color.prata, R.color.bronze};
    private static final String[] MEDALHAS = {"🥇", "🥈", "🥉"};

    private final List<Partida> partidas = new ArrayList<>();
    private final List<Integer> podio = new ArrayList<>();
    private boolean ranking;

    public void setPartidas(List<Partida> novas, boolean ranking) {
        this.ranking = ranking;
        partidas.clear();
        partidas.addAll(novas);
        calcularPodio();
        notifyDataSetChanged();
    }

    private void calcularPodio() {
        podio.clear();
        List<Integer> indices = new ArrayList<>();
        for (int i = 0; i < partidas.size(); i++) {
            indices.add(i);
        }
        Collections.sort(indices, (a, b) -> Integer.compare(partidas.get(b).getPontuacao(), partidas.get(a).getPontuacao()));
        for (int i = 0; i < Math.min(3, indices.size()); i++) {
            podio.add(indices.get(i));
        }
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_partida, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Partida partida = partidas.get(position);
        int lugar = podio.indexOf(position);
        View item = holder.itemView;

        holder.txtPosicao.setText(lugar >= 0 ? MEDALHAS[lugar] : (ranking ? (position + 1) + "º" : "•"));
        holder.txtJogador.setText(partida.getJogador());
        holder.txtData.setText(partida.getData() + "  ·  " + item.getContext().getString(R.string.duracao, partida.getDuracao()));
        holder.txtPontos.setText(String.valueOf(partida.getPontuacao()));
        holder.txtRecorde.setVisibility(partida.isNovoRecorde() ? View.VISIBLE : View.GONE);

        int corFundo = lugar >= 0 ? CORES_PODIO[lugar] : R.color.cartao;
        holder.cartao.setCardBackgroundColor(ContextCompat.getColor(item.getContext(), corFundo));
        int corTexto = ContextCompat.getColor(item.getContext(), lugar >= 0 ? R.color.fundo : R.color.texto);
        holder.txtJogador.setTextColor(corTexto);
        holder.txtPontos.setTextColor(corTexto);
        holder.txtPosicao.setTextColor(corTexto);
        holder.txtData.setTextColor(lugar >= 0 ? corTexto : ContextCompat.getColor(item.getContext(), R.color.texto_suave));
        holder.txtRecorde.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(item.getContext(), R.color.destaque)));
    }

    @Override
    public int getItemCount() {
        return partidas.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final CardView cartao;
        final TextView txtPosicao;
        final TextView txtJogador;
        final TextView txtData;
        final TextView txtPontos;
        final TextView txtRecorde;

        ViewHolder(View view) {
            super(view);
            cartao = (CardView) view;
            txtPosicao = view.findViewById(R.id.txtPosicao);
            txtJogador = view.findViewById(R.id.txtJogador);
            txtData = view.findViewById(R.id.txtData);
            txtPontos = view.findViewById(R.id.txtPontosItem);
            txtRecorde = view.findViewById(R.id.txtRecordeItem);
        }
    }
}
