package com.skrahl.basketstatistics.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AnimationUtils;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.skrahl.basketstatistics.R;
import com.skrahl.basketstatistics.model.Partido;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class PartidoAdapter extends RecyclerView.Adapter<PartidoAdapter.PartidoViewHolder> {

    public interface OnPartidoAccionListener {
        void onEditar(Partido partido);
        void onEliminar(Partido partido);
    }

    private final List<Partido> lista = new ArrayList<>();
    private final OnPartidoAccionListener listener;

    public PartidoAdapter(OnPartidoAccionListener listener) {
        this.listener = listener;
    }

    public void actualizarLista(List<Partido> nuevaLista) {
        lista.clear();
        if (nuevaLista != null) {
            lista.addAll(nuevaLista);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public PartidoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_partido, parent, false);
        return new PartidoViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PartidoViewHolder holder, int position) {
        Partido p = lista.get(position);

        holder.tvRival.setText("vs " + p.getRival());
        holder.tvMarcador.setText(String.format(Locale.US, "%d - %d  •  %s",
                p.getPuntosFavor(), p.getPuntosContra(), p.getCondicion()));

        String tipo = p.isEsOficial() ? "Oficial" : "Amistoso";
        holder.tvMeta.setText(String.format(Locale.US, "%s • %s • ★ %.1f",
                p.getFecha(), tipo, p.getCalificacion()));

        String cancha = (p.getCancha() == null || p.getCancha().trim().isEmpty())
                ? "Sin cancha registrada" : p.getCancha();
        holder.tvCancha.setText("Cancha: " + cancha);

        if (p.getPuntosFavor() > p.getPuntosContra()) {
            holder.tvBadge.setText("G");
            holder.tvBadge.setBackgroundColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.green_win));
        } else if (p.getPuntosFavor() < p.getPuntosContra()) {
            holder.tvBadge.setText("P");
            holder.tvBadge.setBackgroundColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.red_danger));
        } else {
            holder.tvBadge.setText("E");
            holder.tvBadge.setBackgroundColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.gold_mvp));
        }

        holder.itemView.startAnimation(
                AnimationUtils.loadAnimation(holder.itemView.getContext(), R.anim.pop_in)
        );

        holder.btnEditar.setOnClickListener(v -> listener.onEditar(p));
        holder.btnEliminar.setOnClickListener(v -> listener.onEliminar(p));
    }

    @Override
    public int getItemCount() {
        return lista.size();
    }

    static class PartidoViewHolder extends RecyclerView.ViewHolder {
        TextView tvBadge, tvRival, tvMarcador, tvMeta, tvCancha, btnEditar, btnEliminar;

        public PartidoViewHolder(@NonNull View itemView) {
            super(itemView);
            tvBadge = itemView.findViewById(R.id.tvBadgeResultado);
            tvRival = itemView.findViewById(R.id.tvRivalPartido);
            tvMarcador = itemView.findViewById(R.id.tvMarcadorPartido);
            tvMeta = itemView.findViewById(R.id.tvMetaPartido);
            tvCancha = itemView.findViewById(R.id.tvCanchaPartido);
            btnEditar = itemView.findViewById(R.id.btnEditarPartido);
            btnEliminar = itemView.findViewById(R.id.btnEliminarPartido);
        }
    }
}