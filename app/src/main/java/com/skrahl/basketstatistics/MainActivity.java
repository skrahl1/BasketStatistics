package com.skrahl.basketstatistics;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.skrahl.basketstatistics.adapter.JugadorAdapter;
import com.skrahl.basketstatistics.model.Jugador;
import com.skrahl.basketstatistics.repository.JugadorRepositorio;

import java.util.List;

public class MainActivity extends AppCompatActivity {

    private FirebaseAuth mAuth;
    private FirebaseUser usuarioActual;
    private JugadorRepositorio repositorio;
    private JugadorAdapter adapter;

    private TextView tvContador;
    private TextView tvVacio;

    private final String[] posiciones = {"Base", "Escolta", "Alero", "Ala-Pívot", "Pívot"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        mAuth = FirebaseAuth.getInstance();
        usuarioActual = mAuth.getCurrentUser();

        if (usuarioActual == null) {
            volverALogin();
            return;
        }

        repositorio = new JugadorRepositorio();

        TextView tvUsuarioCorreo = findViewById(R.id.tvUsuarioCorreo);
        MaterialButton btnCerrarSesion = findViewById(R.id.btnCerrarSesion);
        tvContador = findViewById(R.id.tvContador);
        tvVacio = findViewById(R.id.tvVacio);
        RecyclerView rvJugadores = findViewById(R.id.rvJugadores);
        FloatingActionButton fabAgregar = findViewById(R.id.fabAgregar);

        tvUsuarioCorreo.setText("Conectado: " + usuarioActual.getEmail());

        adapter = new JugadorAdapter(new JugadorAdapter.OnJugadorAccionListener() {
            @Override
            public void onEditar(Jugador jugador) {
                mostrarDialogoJugador(jugador);
            }

            @Override
            public void onEliminar(Jugador jugador) {
                confirmarEliminacion(jugador);
            }
        });

        rvJugadores.setLayoutManager(new LinearLayoutManager(this));
        rvJugadores.setAdapter(adapter);

        fabAgregar.setOnClickListener(v -> mostrarDialogoJugador(null));

        btnCerrarSesion.setOnClickListener(v -> {
            mAuth.signOut();
            Toast.makeText(this, "Sesión cerrada", Toast.LENGTH_SHORT).show();
            volverALogin();
        });

        cargarJugadores();
    }

    private void cargarJugadores() {
        repositorio.obtenerPorUsuario(usuarioActual.getUid(), new JugadorRepositorio.ListaCallback() {
            @Override
            public void onExito(List<Jugador> jugadores) {
                adapter.actualizarLista(jugadores);
                tvContador.setText("Jugadores registrados: " + jugadores.size());
                tvVacio.setVisibility(jugadores.isEmpty() ? View.VISIBLE : View.GONE);
            }

            @Override
            public void onError(String mensaje) {
                Toast.makeText(MainActivity.this, "Error al cargar datos: " + mensaje, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void mostrarDialogoJugador(Jugador jugadorEditar) {
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_jugador, null);
        TextInputEditText etNombre = dialogView.findViewById(R.id.etNombreJugador);
        TextInputEditText etDorsal = dialogView.findViewById(R.id.etDorsalJugador);
        Spinner spPosicion = dialogView.findViewById(R.id.spPosicionJugador);
        TextInputEditText etPuntos = dialogView.findViewById(R.id.etPuntosJugador);

        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_dropdown_item,
                posiciones
        );
        spPosicion.setAdapter(spinnerAdapter);

        boolean esEdicion = jugadorEditar != null;

        if (esEdicion) {
            etNombre.setText(jugadorEditar.getNombre());
            etDorsal.setText(String.valueOf(jugadorEditar.getDorsal()));
            etPuntos.setText(String.valueOf(jugadorEditar.getPuntosPromedio()));
            for (int i = 0; i < posiciones.length; i++) {
                if (posiciones[i].equals(jugadorEditar.getPosicion())) {
                    spPosicion.setSelection(i);
                    break;
                }
            }
        }

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(esEdicion ? "Editar jugador" : "Nuevo jugador")
                .setView(dialogView)
                .setPositiveButton(esEdicion ? "Actualizar" : "Guardar", null)
                .setNegativeButton("Cancelar", (d, which) -> d.dismiss())
                .create();

        dialog.setOnShowListener(dialogInterface -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String nombre = etNombre.getText() != null ? etNombre.getText().toString().trim() : "";
            String dorsalStr = etDorsal.getText() != null ? etDorsal.getText().toString().trim() : "";
            String puntosStr = etPuntos.getText() != null ? etPuntos.getText().toString().trim() : "";
            String posicion = spPosicion.getSelectedItem().toString();

            if (nombre.isEmpty()) {
                etNombre.setError("Campo obligatorio");
                etNombre.requestFocus();
                return;
            }

            int dorsal;
            try {
                dorsal = Integer.parseInt(dorsalStr);
                if (dorsal < 0 || dorsal > 99) {
                    etDorsal.setError("Debe estar entre 0 y 99");
                    etDorsal.requestFocus();
                    return;
                }
            } catch (NumberFormatException e) {
                etDorsal.setError("Ingresa un número válido");
                etDorsal.requestFocus();
                return;
            }

            double puntos;
            try {
                puntos = Double.parseDouble(puntosStr);
                if (puntos < 0) {
                    etPuntos.setError("No puede ser negativo");
                    etPuntos.requestFocus();
                    return;
                }
            } catch (NumberFormatException e) {
                etPuntos.setError("Ingresa un valor numérico");
                etPuntos.requestFocus();
                return;
            }

            String id = esEdicion ? jugadorEditar.getId() : null;
            Jugador jugador = new Jugador(id, usuarioActual.getUid(), nombre, dorsal, posicion, puntos);

            repositorio.guardar(jugador, new JugadorRepositorio.OperacionCallback() {
                @Override
                public void onExito() {
                    dialog.dismiss();
                    Toast.makeText(MainActivity.this, esEdicion ? "Jugador actualizado" : "Jugador guardado", Toast.LENGTH_SHORT).show();
                    cargarJugadores();
                }

                @Override
                public void onError(String mensaje) {
                    Toast.makeText(MainActivity.this, "Error al guardar: " + mensaje, Toast.LENGTH_LONG).show();
                }
            });
        }));

        dialog.show();
    }

    private void confirmarEliminacion(Jugador jugador) {
        new AlertDialog.Builder(this)
                .setTitle("Eliminar jugador")
                .setMessage("¿Seguro que deseas eliminar a " + jugador.getNombre() + "?")
                .setPositiveButton("Eliminar", (dialog, which) -> repositorio.eliminar(jugador.getId(), new JugadorRepositorio.OperacionCallback() {
                    @Override
                    public void onExito() {
                        Toast.makeText(MainActivity.this, "Jugador eliminado", Toast.LENGTH_SHORT).show();
                        cargarJugadores();
                    }

                    @Override
                    public void onError(String mensaje) {
                        Toast.makeText(MainActivity.this, "Error al eliminar: " + mensaje, Toast.LENGTH_LONG).show();
                    }
                }))
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void volverALogin() {
        Intent intent = new Intent(MainActivity.this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}