package com.skrahl.basketstatistics;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;

public class LoginActivity extends AppCompatActivity {

    private TextInputEditText etCorreoLogin;
    private TextInputEditText etClaveLogin;
    private MaterialButton btnIniciarSesion;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        mAuth = FirebaseAuth.getInstance();

        etCorreoLogin = findViewById(R.id.etCorreoLogin);
        etClaveLogin = findViewById(R.id.etClaveLogin);
        btnIniciarSesion = findViewById(R.id.btnIniciarSesion);
        TextView tvIrRegistro = findViewById(R.id.tvIrRegistro);

        btnIniciarSesion.setOnClickListener(v -> iniciarSesion());
        tvIrRegistro.setOnClickListener(v -> startActivity(new Intent(LoginActivity.this, RegisterActivity.class)));
    }

    @Override
    protected void onStart() {
        super.onStart();
        if (mAuth.getCurrentUser() != null) {
            irAlInicio();
        }
    }

    private void iniciarSesion() {
        String correo = etCorreoLogin.getText() != null ? etCorreoLogin.getText().toString().trim() : "";
        String clave = etClaveLogin.getText() != null ? etClaveLogin.getText().toString().trim() : "";

        if (correo.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(correo).matches()) {
            etCorreoLogin.setError("Ingresa un correo válido");
            etCorreoLogin.requestFocus();
            return;
        }

        if (clave.length() < 6) {
            etClaveLogin.setError("La contraseña debe tener al menos 6 caracteres");
            etClaveLogin.requestFocus();
            return;
        }

        btnIniciarSesion.setEnabled(false);

        mAuth.signInWithEmailAndPassword(correo, clave)
                .addOnSuccessListener(authResult -> {
                    Toast.makeText(this, "Sesión iniciada correctamente", Toast.LENGTH_SHORT).show();
                    irAlInicio();
                })
                .addOnFailureListener(e -> {
                    btnIniciarSesion.setEnabled(true);
                    Toast.makeText(this, "Error al iniciar sesión: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
    }

    private void irAlInicio() {
        Intent intent = new Intent(LoginActivity.this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}