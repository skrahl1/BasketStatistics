package com.skrahl.basketstatistics;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

public class DetalleJugadorActivity extends AppCompatActivity {

    public static final String EXTRA_NOMBRE = "extra_nombre";
    public static final String EXTRA_DORSAL = "extra_dorsal";
    public static final String EXTRA_POSICION = "extra_posicion";
    public static final String EXTRA_PUNTOS = "extra_puntos";

    private ImageView ivFotoJugador;
    private String nombre;
    private int dorsal;
    private String posicion;
    private double puntos;

    // Intent implícito #1: Seleccionar foto desde galería (Multimedia: Imagen)
    private final ActivityResultLauncher<Intent> selectorFotoLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    Uri imagenUri = result.getData().getData();
                    if (imagenUri != null) {
                        ivFotoJugador.setPadding(0, 0, 0, 0);
                        ivFotoJugador.setImageURI(imagenUri);
                        ivFotoJugador.startAnimation(AnimationUtils.loadAnimation(this, R.anim.pop_in));
                        Toast.makeText(this, "Foto del jugador actualizada", Toast.LENGTH_SHORT).show();
                    }
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detalle_jugador);

        // Recibir datos del Intent explícito
        nombre = getIntent().getStringExtra(EXTRA_NOMBRE);
        dorsal = getIntent().getIntExtra(EXTRA_DORSAL, 0);
        posicion = getIntent().getStringExtra(EXTRA_POSICION);
        puntos = getIntent().getDoubleExtra(EXTRA_PUNTOS, 0.0);

        if (nombre == null) nombre = "Jugador";
        if (posicion == null) posicion = "Base";

        ivFotoJugador = findViewById(R.id.ivFotoJugador);
        TextView tvNombre = findViewById(R.id.tvDetalleNombre);
        TextView tvSubtitulo = findViewById(R.id.tvDetalleSubtitulo);
        TextView tvCategoria = findViewById(R.id.tvCategoriaOfensiva);
        TextView tvProyeccion10 = findViewById(R.id.tvProyeccion10);
        TextView tvPromedioCuarto = findViewById(R.id.tvPromedioCuarto);

        tvNombre.setText(nombre);
        tvSubtitulo.setText(String.format(Locale.US, "#%d • %s • %.1f PPG", dorsal, posicion, puntos));

        String categoria;
        if (puntos >= 20.0) {
            categoria = "Estrella / MVP";
        } else if (puntos >= 12.0) {
            categoria = "Titular clave";
        } else {
            categoria = "Jugador de rotación";
        }
        tvCategoria.setText(categoria);
        tvProyeccion10.setText(String.format(Locale.US, "%.0f pts", puntos * 10));
        tvPromedioCuarto.setText(String.format(Locale.US, "%.1f pts / cuarto", puntos / 4.0));

        // Multimedia: Animación de entrada
        findViewById(R.id.cardFotoJugador).startAnimation(AnimationUtils.loadAnimation(this, R.anim.pop_in));
        findViewById(R.id.cardTablaStats).startAnimation(AnimationUtils.loadAnimation(this, R.anim.pop_in));

        findViewById(R.id.btnVolverDetalle).setOnClickListener(v -> finish());

        // 1. Intent implícito: Galería de imágenes
        findViewById(R.id.btnCambiarFoto).setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
            intent.setType("image/*");
            selectorFotoLauncher.launch(Intent.createChooser(intent, "Selecciona foto del jugador"));
        });

        // 2. Intent implícito: Compartir texto (WhatsApp, redes, etc.)
        findViewById(R.id.btnCompartirFicha).setOnClickListener(v -> {
            String resumen = String.format(Locale.US,
                    "Ficha BasketStatistics\nJugador: %s (#%d)\nPosición: %s\nPromedio: %.1f PPG\nNivel: %s",
                    nombre, dorsal, posicion, puntos, categoria);
            Intent intent = new Intent(Intent.ACTION_SEND);
            intent.setType("text/plain");
            intent.putExtra(Intent.EXTRA_SUBJECT, "Scouting: " + nombre);
            intent.putExtra(Intent.EXTRA_TEXT, resumen);
            startActivity(Intent.createChooser(intent, "Compartir ficha con..."));
        });

        // 3. Intent implícito: Enviar correo al cuerpo técnico
        findViewById(R.id.btnEnviarCorreo).setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_SENDTO);
            intent.setData(Uri.parse("mailto:cuerpotecnico@basketstatistics.cl"));
            intent.putExtra(Intent.EXTRA_SUBJECT, "Reporte de jugador: " + nombre + " (#" + dorsal + ")");
            intent.putExtra(Intent.EXTRA_TEXT, "Resumen de estadísticas:\n- Posición: " + posicion + "\n- Promedio: " + puntos + " PPG");
            lanzarIntentSeguro(intent, "No hay aplicación de correo instalada");
        });

        // 4. Intent implícito: Marcar al delegado del equipo
        findViewById(R.id.btnLlamarDelegado).setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_DIAL);
            intent.setData(Uri.parse("tel:+56912345678"));
            lanzarIntentSeguro(intent, "No se pudo abrir el marcador telefónico");
        });

        // 5. Intent implícito: Abrir reglamento oficial FIBA en el navegador
        findViewById(R.id.btnReglasFiba).setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://www.fiba.basketball/rules"));
            lanzarIntentSeguro(intent, "No se encontró un navegador disponible");
        });
    }

    private void lanzarIntentSeguro(Intent intent, String mensajeError) {
        try {
            startActivity(intent);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, mensajeError, Toast.LENGTH_SHORT).show();
        }
    }
}