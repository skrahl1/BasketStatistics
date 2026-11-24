package com.skrahl.basketstatistics.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.skrahl.basketstatistics.R;
import com.skrahl.basketstatistics.model.Jugador;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class JugadorAdapter extends RecyclerView.Adapter<JugadorAdapter.JugadorViewHolder> {

    public interface OnJugadorAccionListener {
        void onEditar(Jugador jugador);
        void onEliminar(Jugador jugador);
    }

    private List<Jugador> jugadores = new ArrayList<>();
    private final OnJugadorAccionListener listener;

    public JugadorAdapter(OnJugadorAccionListener listener) {
        this.listener = listener;
    }

    public void actualizarLista(List<Jugador> nuevaLista) {
        this.jugadores = nuevaLista;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public JugadorViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_jugador, parent, false);
        return new JugadorViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull JugadorViewHolder holder, int position) {
        Jugador jugador = jugadores.get(position);
        holder.tvDorsal.setText("#" + jugador.getDorsal());
        holder.tvNombre.setText(jugador.getNombre());
        holder.tvPosicion.setText("Posición: " + jugador.getPosicion());
        holder.tvPuntos.setText(String.format(Locale.US, "%.1f PPG", jugador.getPuntosPromedio()));

        holder.btnEditar.setOnClickListener(v -> listener.onEditar(jugador));
        holder.btnEliminar.setOnClickListener(v -> listener.onEliminar(jugador));
    }

    @Override
    public int getItemCount() {
        return jugadores.size();
    }

    static class JugadorViewHolder extends RecyclerView.ViewHolder {
        TextView tvDorsal;
        TextView tvNombre;
        TextView tvPosicion;
        TextView tvPuntos;
        MaterialButton btnEditar;
        MaterialButton btnEliminar;

        JugadorViewHolder(@NonNull View itemView) {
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