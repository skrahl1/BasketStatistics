package com.skrahl.basketstatistics;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.media.AudioManager;
import android.media.ToneGenerator;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.MotionEvent;
import android.view.animation.AnimationUtils;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;

import org.osmdroid.config.Configuration;
import org.osmdroid.tileprovider.tilesource.TileSourceFactory;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.Marker;

import java.util.Locale;
import java.util.Random;

public class CanchaEntrenamientoActivity extends AppCompatActivity implements SensorEventListener {

    // Reloj 24s (Thread + Handler + Audio)
    private TextView tvReloj24;
    private ProgressBar pbReloj24;
    private final Handler uiHandler = new Handler(Looper.getMainLooper());
    private volatile boolean relojCorriendo = false;
    private int decimasRestantes = 240; // 24.0 segundos
    private ToneGenerator toneGenerator;

    // Sensor Acelerómetro
    private SensorManager sensorManager;
    private Sensor acelerometro;
    private TextView tvEstadoSensor;
    private TextView tvDesafioMvp;
    private long ultimoShakeMs = 0;
    private final Random random = new Random();
    private final String[] desafios = {
            "10 tiros libres seguidos sin fallar",
            "5 triples desde esquina izquierda + 5 derecha",
            "30 segundos de manejo de balón mano débil",
            "5 bandejas en velocidad desde media cancha",
            "Defensa deslizamiento lateral 4 tramos completos",
            "10 tiros tras bote (pull-up jumper) en zona media"
    };

    // GPS y Mapa osmdroid
    private FusedLocationProviderClient fusedLocationClient;
    private MapView mapView;
    private TextView tvCoordenadas;
    private double latActual = -33.437200;
    private double lonActual = -70.650600;

    private final ActivityResultLauncher<String[]> permisosUbicacionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestMultiplePermissions(), result -> {
                Boolean fine = result.getOrDefault(Manifest.permission.ACCESS_FINE_LOCATION, false);
                Boolean coarse = result.getOrDefault(Manifest.permission.ACCESS_COARSE_LOCATION, false);
                if (Boolean.TRUE.equals(fine) || Boolean.TRUE.equals(coarse)) {
                    obtenerUbicacionReal();
                } else {
                    Toast.makeText(this, "Permiso de ubicación denegado. Se mantiene mapa de referencia.", Toast.LENGTH_LONG).show();
                }
            });

    @SuppressLint("ClickableViewAccessibility")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Obligatorio antes de inflar MapView para que OpenStreetMap cargue los mapas
        Configuration.getInstance().setUserAgentValue(getPackageName());

        setContentView(R.layout.activity_cancha_entrenamiento);

        // Inicializar audio nativo (Multimedia: Audio)
        try {
            toneGenerator = new ToneGenerator(AudioManager.STREAM_MUSIC, 95);
        } catch (RuntimeException e) {
            toneGenerator = null;
        }

        // Referencias UI
        tvReloj24 = findViewById(R.id.tvReloj24);
        pbReloj24 = findViewById(R.id.pbReloj24);
        tvEstadoSensor = findViewById(R.id.tvEstadoSensor);
        tvDesafioMvp = findViewById(R.id.tvDesafioMvp);
        tvCoordenadas = findViewById(R.id.tvCoordenadas);
        mapView = findViewById(R.id.mapViewCancha);

        findViewById(R.id.btnVolverCancha).setOnClickListener(v -> finish());

        // Controles Reloj 24s (Thread)
        findViewById(R.id.btnIniciar24).setOnClickListener(v -> iniciarReloj(240));
        findViewById(R.id.btnReset14).setOnClickListener(v -> iniciarReloj(140));
        findViewById(R.id.btnDetenerReloj).setOnClickListener(v -> detenerReloj());
        findViewById(R.id.btnSilbato).setOnClickListener(v -> {
            reproducirSilbato();
            Toast.makeText(this, "Silbato de árbitro", Toast.LENGTH_SHORT).show();
        });

        // Sensor Acelerómetro
        sensorManager = (SensorManager) getSystemService(Context.SENSOR_SERVICE);
        if (sensorManager != null) {
            acelerometro = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
        }
        if (acelerometro == null) {
            tvEstadoSensor.setText("Acelerómetro no detectado (usa el botón manual)");
        }
        findViewById(R.id.btnSimularShake).setOnClickListener(v -> sortearDesafioEntrenamiento());

        // GPS y Mapa osmdroid
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);
        configurarMapa(latActual, lonActual, "Referencia Santiago");

        // Evita que el ScrollView bloquee el arrastre dentro del mapa
        mapView.setOnTouchListener((v, event) -> {
            if (event.getAction() == MotionEvent.ACTION_DOWN || event.getAction() == MotionEvent.ACTION_MOVE) {
                v.getParent().requestDisallowInterceptTouchEvent(true);
            }
            return false;
        });

        findViewById(R.id.btnObtenerGps).setOnClickListener(v -> solicitarYObtenerUbicacion());

        // Intent implícito #6: Abrir coordenadas en Google Maps externo
        findViewById(R.id.btnAbrirEnMaps).setOnClickListener(v -> {
            String uri = String.format(Locale.US, "geo:%.6f,%.6f?q=%.6f,%.6f(Cancha+BasketStatistics)",
                    latActual, lonActual, latActual, lonActual);
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(uri));
            try {
                startActivity(intent);
            } catch (ActivityNotFoundException e) {
                Toast.makeText(this, "No hay aplicación de mapas instalada", Toast.LENGTH_SHORT).show();
            }
        });
    }

    // ==================== THREAD RELOJ 24 SEGUNDOS ====================

    private void iniciarReloj(int decimasIniciales) {
        detenerReloj();
        decimasRestantes = decimasIniciales;
        pbReloj24.setMax(decimasIniciales);
        pbReloj24.setProgress(decimasIniciales);
        actualizarTextoReloj(decimasIniciales);
        reproducirSilbato();

        relojCorriendo = true;
        Thread hiloReloj = new Thread(() -> {
            while (relojCorriendo && decimasRestantes > 0) {
                try {
                    Thread.sleep(100);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
                if (!relojCorriendo) break;

                decimasRestantes--;
                final int actual = decimasRestantes;

                uiHandler.post(() -> {
                    actualizarTextoReloj(actual);
                    pbReloj24.setProgress(actual);
                    if (actual == 0) {
                        relojCorriendo = false;
                        reproducirChicharra();
                        tvReloj24.startAnimation(AnimationUtils.loadAnimation(
                                CanchaEntrenamientoActivity.this, R.anim.pop_in));
                        Toast.makeText(CanchaEntrenamientoActivity.this,
                                "¡Chicharra! Fin de posesión", Toast.LENGTH_SHORT).show();
                    }
                });
            }
        });
        hiloReloj.start();
    }

    private void detenerReloj() {
        relojCorriendo = false;
    }

    private void actualizarTextoReloj(int decimas) {
        double segundos = decimas / 10.0;
        tvReloj24.setText(String.format(Locale.US, "%.1f s", segundos));
    }

    private void reproducirSilbato() {
        if (toneGenerator != null) {
            toneGenerator.startTone(ToneGenerator.TONE_PROP_BEEP2, 220);
        }
    }

    private void reproducirChicharra() {
        if (toneGenerator != null) {
            toneGenerator.startTone(ToneGenerator.TONE_CDMA_ABBR_ALERT, 750);
        }
    }

    // ==================== SENSOR ACELERÓMETRO ====================

    @Override
    public void onSensorChanged(SensorEvent event) {
        if (event.sensor.getType() != Sensor.TYPE_ACCELEROMETER) return;

        float x = event.values[0];
        float y = event.values[1];
        float z = event.values[2];

        double fuerzaG = Math.sqrt(x * x + y * y + z * z) / SensorManager.GRAVITY_EARTH;
        long ahora = System.currentTimeMillis();

        if (fuerzaG > 2.3 && (ahora - ultimoShakeMs) > 1200) {
            ultimoShakeMs = ahora;
            sortearDesafioEntrenamiento();
        }
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
        // Sin acción requerida
    }

    private void sortearDesafioEntrenamiento() {
        String elegido = desafios[random.nextInt(desafios.length)];
        tvDesafioMvp.setText("Desafío MVP:\n" + elegido);
        tvDesafioMvp.startAnimation(AnimationUtils.loadAnimation(this, R.anim.pop_in));
        reproducirSilbato();
    }

    // ==================== GPS Y MAPA OSMDROID ====================

    private void configurarMapa(double lat, double lon, String tituloMarcador) {
        mapView.setTileSource(TileSourceFactory.MAPNIK);
        mapView.setMultiTouchControls(true);

        GeoPoint punto = new GeoPoint(lat, lon);
        mapView.getController().setZoom(16.0);
        mapView.getController().setCenter(punto);

        mapView.getOverlays().clear();
        Marker marcador = new Marker(mapView);
        marcador.setPosition(punto);
        marcador.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM);
        marcador.setTitle(tituloMarcador);
        mapView.getOverlays().add(marcador);
        mapView.invalidate();
    }

    private void solicitarYObtenerUbicacion() {
        boolean fineOk = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED;
        boolean coarseOk = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION)
                == PackageManager.PERMISSION_GRANTED;

        if (fineOk || coarseOk) {
            obtenerUbicacionReal();
        } else {
            permisosUbicacionLauncher.launch(new String[]{
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
            });
        }
    }

    @SuppressLint("MissingPermission")
    private void obtenerUbicacionReal() {
        Toast.makeText(this, "Obteniendo coordenadas GPS...", Toast.LENGTH_SHORT).show();
        fusedLocationClient.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null)
                .addOnSuccessListener(this, location -> {
                    if (location != null) {
                        actualizarMapaConUbicacion(location.getLatitude(), location.getLongitude());
                    } else {
                        // Respaldo con última ubicación conocida
                        fusedLocationClient.getLastLocation().addOnSuccessListener(this, ultima -> {
                            if (ultima != null) {
                                actualizarMapaConUbicacion(ultima.getLatitude(), ultima.getLongitude());
                            } else {
                                Toast.makeText(this, "Activa el GPS del dispositivo e intenta de nuevo", Toast.LENGTH_LONG).show();
                            }
                        });
                    }
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Error GPS: " + e.getMessage(), Toast.LENGTH_LONG).show()
                );
    }

    private void actualizarMapaConUbicacion(double lat, double lon) {
        latActual = lat;
        lonActual = lon;
        tvCoordenadas.setText(String.format(Locale.US, "Lat: %.6f  |  Lon: %.6f (GPS Activo)", lat, lon));
        configurarMapa(lat, lon, "Mi Cancha Actual");
        Toast.makeText(this, "Ubicación de cancha actualizada", Toast.LENGTH_SHORT).show();
    }

    // ==================== CICLO DE VIDA ====================

    @Override
    protected void onResume() {
        super.onResume();
        if (mapView != null) {
            mapView.onResume();
        }
        if (sensorManager != null && acelerometro != null) {
            sensorManager.registerListener(this, acelerometro, SensorManager.SENSOR_DELAY_UI);
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (mapView != null) {
            mapView.onPause();
        }
        if (sensorManager != null) {
            sensorManager.unregisterListener(this);
        }
        detenerReloj();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        detenerReloj();
        if (toneGenerator != null) {
            toneGenerator.release();
            toneGenerator = null;
        }
    }
}