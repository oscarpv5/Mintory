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

// Pantalla para ver y editar los detalles de un artículo ya guardado en la colección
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

        ArrayAdapter<CharSequence> adaptador = ArrayAdapter.createFromResource(this,
                R.array.estados_array, android.R.layout.simple_spinner_item);
        adaptador.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerEstado.setAdapter(adaptador);

        // Recupera el objeto Articulo enviado a través del Intent al hacer clic en el RecyclerView
        articuloActual = (Articulo) getIntent().getSerializableExtra("articulo_extra");

        if (articuloActual != null) {
            rellenarDatos();
        }

        btnGuardar.setOnClickListener(vista -> guardarCambios());
        btnVolver.setOnClickListener(vista -> finish());
    }

    // Pinta la interfaz con la información previa que tiene el artículo
    private void rellenarDatos() {
        txtTitulo.setText(articuloActual.getTitulo());
        txtAutor.setText(articuloActual.getAutorODesarrolladora());
        ratingBar.setRating(articuloActual.getValoracion());

        String descripcion = articuloActual.getDescripcion();
        txtDescripcion.setText((descripcion != null && !descripcion.isEmpty()) ? descripcion : "No hay descripción disponible.");

        Glide.with(this)
                .load(articuloActual.getCaratulaUrl())
                .placeholder(android.R.drawable.ic_menu_gallery)
                .into(imgCaratula);

        String estadoActual = articuloActual.getEstado();
        ArrayAdapter adaptador = (ArrayAdapter) spinnerEstado.getAdapter();
        int posicion = adaptador.getPosition(estadoActual);
        spinnerEstado.setSelection(posicion);
    }

    // Aplica las modificaciones en el estado y valoración a la BBDD a través del ViewModel
    private void guardarCambios() {
        articuloActual.setValoracion(ratingBar.getRating());
        articuloActual.setEstado(spinnerEstado.getSelectedItem().toString());

        articuloViewModel.actualizar(articuloActual);

        Toast.makeText(this, "¡Cambios guardados correctamente!", Toast.LENGTH_SHORT).show();
        finish();
    }
}