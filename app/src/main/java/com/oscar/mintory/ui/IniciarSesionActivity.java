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

public class IniciarSesionActivity extends AppCompatActivity {

    private TextInputEditText etCorreo, etContrasena;
    private Button btnLogin;
    private TextView txtIrARegistro;

    private FirebaseAuth autenticacion;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_iniciar_sesion);

        autenticacion = FirebaseAuth.getInstance();

        autenticacion.signOut();

        etCorreo = findViewById(R.id.etLogEmail);
        etContrasena = findViewById(R.id.etLogPassword);
        btnLogin = findViewById(R.id.btnLogin);
        txtIrARegistro = findViewById(R.id.txtIrARegistro);

        txtIrARegistro.setOnClickListener(vista -> {
            startActivity(new Intent(IniciarSesionActivity.this, RegistroActivity.class));
        });

        btnLogin.setOnClickListener(vista -> {
            String correo = etCorreo.getText().toString().trim();
            String contrasena = etContrasena.getText().toString().trim();

            if (correo.isEmpty() || contrasena.isEmpty()) {
                Toast.makeText(this, "Por favor, rellena todos los campos", Toast.LENGTH_SHORT).show();
                return;
            }

            autenticacion.signInWithEmailAndPassword(correo, contrasena)
                    .addOnCompleteListener(this, tarea -> {
                        if (tarea.isSuccessful()) {
                            startActivity(new Intent(IniciarSesionActivity.this, PrincipalActivity.class));
                            finish();
                        } else {
                            Toast.makeText(this, "Correo o contraseña incorrectos", Toast.LENGTH_SHORT).show();
                        }
                    });
        });
    }
}