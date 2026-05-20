package com.oscar.mintory.ui;

import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import com.bumptech.glide.Glide;
import com.oscar.mintory.R;
import com.oscar.mintory.model.Articulo;
import com.oscar.mintory.data.ArticuloRepository;

public class VistaPreviaActivity extends AppCompatActivity {

    private ArticuloViewModel articuloViewModel;
    private Articulo articulo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_vista_previa);

        articuloViewModel = new ViewModelProvider(this).get(ArticuloViewModel.class);

        articulo = (Articulo) getIntent().getSerializableExtra("articulo_extra");

        ImageView img = findViewById(R.id.imgPreviaCaratula);
        TextView txtTitulo = findViewById(R.id.txtPreviaTitulo);
        TextView txtAutor = findViewById(R.id.txtPreviaAutor);
        TextView txtDesc = findViewById(R.id.txtPreviaDescripcion);
        Button btnAnadir = findViewById(R.id.btnAnadirColeccion);
        Button btnVolver = findViewById(R.id.btnVolverLista);

        if (articulo != null) {
            txtTitulo.setText(articulo.getTitulo());
            txtAutor.setText(articulo.getAutorODesarrolladora());
            txtDesc.setText(articulo.getDescripcion());
            Glide.with(this)
                    .load(articulo.getCaratulaUrl())
                    .placeholder(android.R.drawable.ic_menu_gallery)
                    .into(img);
        }

        btnAnadir.setOnClickListener(v -> {
            articuloViewModel.insertar(articulo, new ArticuloRepository.InsercionCallback() {
                @Override
                public void onExito() {
                    Toast.makeText(VistaPreviaActivity.this, "Añadido a la colección", Toast.LENGTH_SHORT).show();
                    finish();
                }

                @Override
                public void onDuplicado() {
                    Toast.makeText(VistaPreviaActivity.this, "Ya lo tienes guardado", Toast.LENGTH_SHORT).show();
                }
            });
        });

        btnVolver.setOnClickListener(v -> finish());
    }
}