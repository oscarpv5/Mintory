package com.oscar.mintory.ui;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.RatingBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import com.bumptech.glide.Glide;
import com.oscar.mintory.R;
import com.oscar.mintory.model.Articulo;

public class DetalleArticuloActivity extends AppCompatActivity {

    private ImageView imgCaratula;
    private TextView txtTitulo, txtAutor, txtDescripcion;
    private RatingBar ratingBar;
    private Spinner spinnerEstado;
    private Button btnGuardar, btnVolver;

    private ArticuloViewModel articuloViewModel;
    private Articulo articuloActual;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detalle_articulo);

        articuloViewModel = new ViewModelProvider(this).get(ArticuloViewModel.class);

        imgCaratula = findViewById(R.id.imgDetalleCaratula);
        txtTitulo = findViewById(R.id.txtDetalleTitulo);
        txtAutor = findViewById(R.id.txtDetalleAutor);
        txtDescripcion = findViewById(R.id.txtDetalleDescripcion);
        ratingBar = findViewById(R.id.ratingBarValoracion);
        spinnerEstado = findViewById(R.id.spinnerEstado);
        btnGuardar = findViewById(R.id.btnGuardarCambios);
        btnVolver = findViewById(R.id.btnVolverSinGuardar);

        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(this,
                R.array.estados_array, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerEstado.setAdapter(adapter);

        articuloActual = (Articulo) getIntent().getSerializableExtra("articulo_extra");

        if (articuloActual != null) {
            rellenarDatos();
        }

        btnGuardar.setOnClickListener(v -> guardarCambios());
        btnVolver.setOnClickListener(v -> finish());
    }

    private void rellenarDatos() {
        txtTitulo.setText(articuloActual.getTitulo());
        txtAutor.setText(articuloActual.getAutorODesarrolladora());
        ratingBar.setRating(articuloActual.getValoracion());

        String desc = articuloActual.getDescripcion();
        txtDescripcion.setText((desc != null && !desc.isEmpty()) ? desc : "No hay descripción disponible.");

        Glide.with(this)
                .load(articuloActual.getCaratulaUrl())
                .placeholder(android.R.drawable.ic_menu_gallery)
                .into(imgCaratula);

        String estadoActual = articuloActual.getEstado();
        ArrayAdapter adapter = (ArrayAdapter) spinnerEstado.getAdapter();
        int position = adapter.getPosition(estadoActual);
        spinnerEstado.setSelection(position);
    }

    private void guardarCambios() {
        articuloActual.setValoracion(ratingBar.getRating());
        articuloActual.setEstado(spinnerEstado.getSelectedItem().toString());

        articuloViewModel.actualizar(articuloActual);

        Toast.makeText(this, "¡Cambios guardados correctamente!", Toast.LENGTH_SHORT).show();
        finish();
    }
}