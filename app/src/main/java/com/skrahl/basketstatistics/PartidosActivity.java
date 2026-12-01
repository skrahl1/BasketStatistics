package com.skrahl.basketstatistics;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RatingBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.skrahl.basketstatistics.adapter.PartidoAdapter;
import com.skrahl.basketstatistics.db.PartidoDbHelper;
import com.skrahl.basketstatistics.model.Partido;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class PartidosActivity extends AppCompatActivity {

    private PartidoDbHelper dbHelper;
    private PartidoAdapter adapter;

    private TextView tvPJ, tvPG, tvPP, tvPorcentaje, tvVacio;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_partidos);

        dbHelper = new PartidoDbHelper(this);

        tvPJ = findViewById(R.id.tvPJ);
        tvPG = findViewById(R.id.tvPG);
        tvPP = findViewById(R.id.tvPP);
        tvPorcentaje = findViewById(R.id.tvPorcentajeVic);
        tvVacio = findViewById(R.id.tvVacioPartidos);
        RecyclerView rvPartidos = findViewById(R.id.rvPartidos);

        adapter = new PartidoAdapter(new PartidoAdapter.OnPartidoAccionListener() {
            @Override
            public void onEditar(Partido partido) {
                mostrarDialogoPartido(partido);
            }

            @Override
            public void onEliminar(Partido partido) {
                confirmarEliminacion(partido);
            }
        });

        rvPartidos.setLayoutManager(new LinearLayoutManager(this));
        rvPartidos.setAdapter(adapter);

        findViewById(R.id.btnVolverPartidos).setOnClickListener(v -> finish());
        findViewById(R.id.fabAgregarPartido).setOnClickListener(v -> mostrarDialogoPartido(null));

        cargarPartidos();
    }

    private void cargarPartidos() {
        List<Partido> lista = dbHelper.obtenerTodos();
        adapter.actualizarLista(lista);
        tvVacio.setVisibility(lista.isEmpty() ? View.VISIBLE : View.GONE);

        int pj = lista.size();
        int pg = 0;
        int pp = 0;
        for (Partido p : lista) {
            if (p.getPuntosFavor() > p.getPuntosContra()) {
                pg++;
            } else if (p.getPuntosFavor() < p.getPuntosContra()) {
                pp++;
            }
        }
        int porcentaje = pj > 0 ? Math.round((pg * 100f) / pj) : 0;

        tvPJ.setText(String.valueOf(pj));
        tvPG.setText(String.valueOf(pg));
        tvPP.setText(String.valueOf(pp));
        tvPorcentaje.setText(porcentaje + "%");
    }

    private void mostrarDialogoPartido(Partido partidoEditar) {
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_partido, null);

        EditText etRival = view.findViewById(R.id.etRival);
        EditText etFecha = view.findViewById(R.id.etFecha);
        EditText etPtsFavor = view.findViewById(R.id.etPtsFavor);
        EditText etPtsContra = view.findViewById(R.id.etPtsContra);
        EditText etCancha = view.findViewById(R.id.etCancha);
        RadioButton rbLocal = view.findViewById(R.id.rbLocal);
        RadioButton rbVisita = view.findViewById(R.id.rbVisita);
        CheckBox cbOficial = view.findViewById(R.id.cbOficial);
        RatingBar rbDesempeno = view.findViewById(R.id.rbDesempeno);

        boolean esEdicion = partidoEditar != null;

        if (esEdicion) {
            etRival.setText(partidoEditar.getRival());
            etFecha.setText(partidoEditar.getFecha());
            etPtsFavor.setText(String.valueOf(partidoEditar.getPuntosFavor()));
            etPtsContra.setText(String.valueOf(partidoEditar.getPuntosContra()));
            etCancha.setText(partidoEditar.getCancha());
            if ("Visita".equals(partidoEditar.getCondicion())) {
                rbVisita.setChecked(true);
            } else {
                rbLocal.setChecked(true);
            }
            cbOficial.setChecked(partidoEditar.isEsOficial());
            rbDesempeno.setRating(partidoEditar.getCalificacion());
        } else {
            String hoy = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(new Date());
            etFecha.setText(hoy);
        }

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(esEdicion ? "Editar partido (SQLite)" : "Nuevo partido (SQLite)")
                .setView(view)
                .setPositiveButton(esEdicion ? "Actualizar" : "Guardar", null)
                .setNegativeButton("Cancelar", (d, w) -> d.dismiss())
                .create();

        dialog.setOnShowListener(di -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String rival = etRival.getText().toString().trim();
            String fecha = etFecha.getText().toString().trim();
            String favorStr = etPtsFavor.getText().toString().trim();
            String contraStr = etPtsContra.getText().toString().trim();
            String cancha = etCancha.getText().toString().trim();

            if (rival.isEmpty()) {
                etRival.setError("Ingresa el equipo rival");
                etRival.requestFocus();
                return;
            }
            if (fecha.isEmpty()) {
                etFecha.setError("Ingresa la fecha");
                etFecha.requestFocus();
                return;
            }

            int ptsFavor, ptsContra;
            try {
                ptsFavor = Integer.parseInt(favorStr);
                if (ptsFavor < 0 || ptsFavor > 250) {
                    etPtsFavor.setError("Valor entre 0 y 250");
                    return;
                }
            } catch (NumberFormatException e) {
                etPtsFavor.setError("Número inválido");
                return;
            }

            try {
                ptsContra = Integer.parseInt(contraStr);
                if (ptsContra < 0 || ptsContra > 250) {
                    etPtsContra.setError("Valor entre 0 y 250");
                    return;
                }
            } catch (NumberFormatException e) {
                etPtsContra.setError("Número inválido");
                return;
            }

            String condicion = rbVisita.isChecked() ? "Visita" : "Local";
            boolean esOficial = cbOficial.isChecked();
            float calificacion = rbDesempeno.getRating();

            if (esEdicion) {
                partidoEditar.setRival(rival);
                partidoEditar.setFecha(fecha);
                partidoEditar.setPuntosFavor(ptsFavor);
                partidoEditar.setPuntosContra(ptsContra);
                partidoEditar.setCondicion(condicion);
                partidoEditar.setEsOficial(esOficial);
                partidoEditar.setCalificacion(calificacion);
                partidoEditar.setCancha(cancha);
                dbHelper.actualizarPartido(partidoEditar);
                Toast.makeText(this, "Partido actualizado localmente", Toast.LENGTH_SHORT).show();
            } else {
                Partido nuevo = new Partido(0, rival, fecha, ptsFavor, ptsContra,
                        condicion, esOficial, calificacion, cancha);
                dbHelper.insertarPartido(nuevo);
                Toast.makeText(this, "Partido guardado en SQLite", Toast.LENGTH_SHORT).show();
            }

            dialog.dismiss();
            cargarPartidos();
        }));

        dialog.show();
    }

    private void confirmarEliminacion(Partido partido) {
        new AlertDialog.Builder(this)
                .setTitle("Eliminar partido")
                .setMessage("¿Eliminar el partido vs " + partido.getRival() + "?")
                .setPositiveButton("Eliminar", (d, w) -> {
                    dbHelper.eliminarPartido(partido.getId());
                    Toast.makeText(this, "Partido eliminado", Toast.LENGTH_SHORT).show();
                    cargarPartidos();
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }
}