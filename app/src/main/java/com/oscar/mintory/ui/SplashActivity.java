package com.oscar.mintory.ui;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import androidx.appcompat.app.AppCompatActivity;
import com.oscar.mintory.R;

// Primera pantalla en cargar, diseñada para mostrar la marca antes de que comience el login
public class SplashActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        // Retrasa el Intent hacia el login para que se luzca la pantalla de carga (4.5 segundos)
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            Intent intent = new Intent(SplashActivity.this, IniciarSesionActivity.class);
            startActivity(intent);
            finish();
        }, 4500);
    }
}