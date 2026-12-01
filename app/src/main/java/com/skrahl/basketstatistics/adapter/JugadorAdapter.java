package com.skrahl.basketstatistics.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AnimationUtils;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.skrahl.basketstatistics.R;
import com.skrahl.basketstatistics.model.Jugador;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class JugadorAdapter extends RecyclerView.Adapter<JugadorAdapter.JugadorViewHolder> {

    public interface OnJugadorAccionListener {
        void onVerDetalle(Jugador jugador);
        void onEditar(Jugador jugador);
        void onEliminar(Jugador jugador);
    }

    private final List<Jugador> lista = new ArrayList<>();
    private final OnJugadorAccionListener listener;

    public JugadorAdapter(OnJugadorAccionListener listener) {
        this.listener = listener;
    }

    public void actualizarLista(List<Jugador> nuevaLista) {
        lista.clear();
        if (nuevaLista != null) {
            lista.addAll(nuevaLista);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public JugadorViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_jugador, parent, false);
        return new JugadorViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull JugadorViewHolder holder, int position) {
        Jugador jugador = lista.get(position);
        holder.tvDorsal.setText("#" + jugador.getDorsal());
        holder.tvNombre.setText(jugador.getNombre());
        holder.tvPosicion.setText("Posición: " + jugador.getPosicion());
        holder.tvPuntos.setText(String.format(Locale.US, "%.1f PPG", jugador.getPuntosPromedio()));

        holder.itemView.startAnimation(
                AnimationUtils.loadAnimation(holder.itemView.getContext(), R.anim.pop_in)
        );

        holder.itemView.setOnClickListener(v -> listener.onVerDetalle(jugador));
        holder.btnEditar.setOnClickListener(v -> listener.onEditar(jugador));
        holder.btnEliminar.setOnClickListener(v -> listener.onEliminar(jugador));
    }

    @Override
    public int getItemCount() {
        return lista.size();
    }

    static class JugadorViewHolder extends RecyclerView.ViewHolder {
        TextView tvDorsal, tvNombre, tvPosicion, tvPuntos, btnEditar, btnEliminar;

        public JugadorViewHolder(@NonNull View itemView) {
            super(itemView);
            tvDorsal = itemView.findViewById(R.id.tvDorsal);
            tvNombre = itemView.findViewById(R.id.tvNombre);
            tvPosicion = itemView.findViewById(R.id.tvPosicion);
            tvPuntos = itemView.findViewById(R.id.tvPuntos);
            btnEditar = itemView.findViewById(R.id.btnEditar);
            btnEliminar = itemView.findViewById(R.id.btnEliminar);
        }
    }
}