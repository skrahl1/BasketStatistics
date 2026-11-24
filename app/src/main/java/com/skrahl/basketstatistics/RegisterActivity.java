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

public class RegisterActivity extends AppCompatActivity {

    private TextInputEditText etCorreoRegistro;
    private TextInputEditText etClaveRegistro;
    private TextInputEditText etConfirmarClave;
    private MaterialButton btnRegistrar;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        mAuth = FirebaseAuth.getInstance();

        etCorreoRegistro = findViewById(R.id.etCorreoRegistro);
        etClaveRegistro = findViewById(R.id.etClaveRegistro);
        etConfirmarClave = findViewById(R.id.etConfirmarClave);
        btnRegistrar = findViewById(R.id.btnRegistrar);
        TextView tvIrLogin = findViewById(R.id.tvIrLogin);

        btnRegistrar.setOnClickListener(v -> registrarUsuario());
        tvIrLogin.setOnClickListener(v -> finish());
    }

    private void registrarUsuario() {
        String correo = etCorreoRegistro.getText() != null ? etCorreoRegistro.getText().toString().trim() : "";
        String clave = etClaveRegistro.getText() != null ? etClaveRegistro.getText().toString().trim() : "";
        String confirmar = etConfirmarClave.getText() != null ? etConfirmarClave.getText().toString().trim() : "";

        if (correo.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(correo).matches()) {
            etCorreoRegistro.setError("Ingresa un correo válido");
            etCorreoRegistro.requestFocus();
            return;
        }

        if (clave.length() < 6) {
            etClaveRegistro.setError("Mínimo 6 caracteres");
            etClaveRegistro.requestFocus();
            return;
        }

        if (!clave.equals(confirmar)) {
            etConfirmarClave.setError("Las contraseñas no coinciden");
            etConfirmarClave.requestFocus();
            return;
        }

        btnRegistrar.setEnabled(false);

        mAuth.createUserWithEmailAndPassword(correo, clave)
                .addOnSuccessListener(authResult -> {
                    Toast.makeText(this, "Usuario registrado con éxito", Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(RegisterActivity.this, MainActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                })
                .addOnFailureListener(e -> {
                    btnRegistrar.setEnabled(true);
                    Toast.makeText(this, "Error en el registro: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
    }
}