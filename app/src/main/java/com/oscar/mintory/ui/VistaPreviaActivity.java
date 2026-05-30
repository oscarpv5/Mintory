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
import com.oscar.mintory.data.RepositorioArticulo;

// Pantalla para revisar la información de un producto API antes de confirmar su almacenamiento local
public class VistaPreviaActivity extends AppCompatActivity {

    private ArticuloViewModel articuloViewModel;
    private Articulo articulo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_vista_previa);

        articuloViewModel = new ViewModelProvider(this).get(ArticuloViewModel.class);

        // Recibe los datos pasados desde los resultados de búsqueda del AgregarArticuloActivity
        articulo = (Articulo) getIntent().getSerializableExtra("articulo_extra");

        ImageView imagenCaratula = findViewById(R.id.imgPreviaCaratula);
        TextView txtTitulo = findViewById(R.id.txtPreviaTitulo);
        TextView txtAutor = findViewById(R.id.txtPreviaAutor);
        TextView txtDescripcion = findViewById(R.id.txtPreviaDescripcion);
        Button btnAñadir = findViewById(R.id.btnAnadirColeccion);
        Button btnVolver = findViewById(R.id.btnVolverLista);

        if (articulo != null) {
            txtTitulo.setText(articulo.getTitulo());
            txtAutor.setText(articulo.getAutorODesarrolladora());
            txtDescripcion.setText(articulo.getDescripcion());
            Glide.with(this)
                    .load(articulo.getCaratulaUrl())
                    .placeholder(android.R.drawable.ic_menu_gallery)
                    .into(imagenCaratula);
        }

        // Inserta definitivamente el artículo en la base de datos de Room
        btnAñadir.setOnClickListener(vista -> {
            articuloViewModel.insertar(articulo, new RepositorioArticulo.CallbackInsercion() {
                @Override
                public void enExito() {
                    Toast.makeText(VistaPreviaActivity.this, "Añadido a la colección", Toast.LENGTH_SHORT).show();
                    finish();
                }

                @Override
                public void enDuplicado() {
                    Toast.makeText(VistaPreviaActivity.this, "Ya lo tienes guardado", Toast.LENGTH_SHORT).show();
                }
            });
        });

        btnVolver.setOnClickListener(vista -> finish());
    }
}