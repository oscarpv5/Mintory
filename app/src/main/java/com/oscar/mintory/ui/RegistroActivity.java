package com.oscar.mintory.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.oscar.mintory.R;

// Actividad para registrar a nuevos usuarios en la plataforma de Firebase
public class RegistroActivity extends AppCompatActivity {

    private TextInputEditText etCorreo, etContrasena, etConfirmarContrasena;
    private Button btnRegistrar;
    private TextView txtIrALogin;

    private FirebaseAuth autenticacion;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_registro);

        autenticacion = FirebaseAuth.getInstance();

        etCorreo = findViewById(R.id.etRegEmail);
        etContrasena = findViewById(R.id.etRegPassword);
        etConfirmarContrasena = findViewById(R.id.etRegConfirmPassword);
        btnRegistrar = findViewById(R.id.btnRegistrar);
        txtIrALogin = findViewById(R.id.txtIrALogin);

        txtIrALogin.setOnClickListener(vista -> finish());

        // Valida que el formato sea correcto y crea el perfil en la BBDD de Auth
        btnRegistrar.setOnClickListener(vista -> {
            String correo = etCorreo.getText().toString().trim();
            String contrasena = etContrasena.getText().toString().trim();
            String confirmarContrasena = etConfirmarContrasena.getText().toString().trim();

            if (correo.isEmpty() || contrasena.isEmpty() || confirmarContrasena.isEmpty()) {
                Toast.makeText(this, "Por favor, rellena todos los campos", Toast.LENGTH_SHORT).show();
                return;
            }

            if (!contrasena.equals(confirmarContrasena)) {
                Toast.makeText(this, "Las contraseñas no coinciden", Toast.LENGTH_SHORT).show();
                return;
            }

            if (contrasena.length() < 6) {
                Toast.makeText(this, "La contraseña debe tener al menos 6 caracteres", Toast.LENGTH_SHORT).show();
                return;
            }

            autenticacion.createUserWithEmailAndPassword(correo, contrasena)
                    .addOnCompleteListener(this, tarea -> {
                        if (tarea.isSuccessful()) {
                            Toast.makeText(this, "¡Cuenta creada con éxito!", Toast.LENGTH_SHORT).show();
                            startActivity(new Intent(RegistroActivity.this, PrincipalActivity.class));
                            finish();
                        } else {
                            Toast.makeText(this, "Error al registrar: " + tarea.getException().getMessage(), Toast.LENGTH_LONG).show();
                        }
                    });
        });
    }
}