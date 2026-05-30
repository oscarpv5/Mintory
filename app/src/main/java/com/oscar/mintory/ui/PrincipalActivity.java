package com.oscar.mintory.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ImageButton;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.auth.FirebaseAuth;
import com.oscar.mintory.R;
import com.oscar.mintory.model.Articulo;

// Pantalla principal (Home) que muestra el inventario personal del usuario
public class PrincipalActivity extends AppCompatActivity {

    private ArticuloViewModel articuloViewModel;
    private AdaptadorArticulo adaptador;
    private ImageButton btnCerrarSesion;

    // Variables de estado para recordar los filtros aplicados en la lista
    private String textoBusquedaActual = "";
    private String categoriaActual = "Todos";
    private String estadoActual = "Todos";
    private float estrellasMinimasActual = 0f;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_principal);

        btnCerrarSesion = findViewById(R.id.btnLogout);
        btnCerrarSesion.setOnClickListener(vista -> {
            FirebaseAuth.getInstance().signOut();
            Intent intento = new Intent(PrincipalActivity.this, IniciarSesionActivity.class);
            intento.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intento);
            finish();
        });

        RecyclerView recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setHasFixedSize(true);

        adaptador = new AdaptadorArticulo();
        recyclerView.setAdapter(adaptador);

        adaptador.establecerEscuchadorClic(articuloClicado -> {
            Intent intento = new Intent(PrincipalActivity.this, DetalleArticuloActivity.class);
            intento.putExtra("articulo_extra", articuloClicado);
            startActivity(intento);
        });

        // Observa la BBDD; cualquier cambio se refleja automáticamente en la lista
        articuloViewModel = new ViewModelProvider(this).get(ArticuloViewModel.class);
        articuloViewModel.obtenerTodosLosArticulos().observe(this, articulos -> {
            adaptador.establecerArticulos(articulos);
            aplicarFiltros();
        });

        SearchView barraBusqueda = findViewById(R.id.searchView);
        ChipGroup grupoChipsFiltros = findViewById(R.id.chipGroupFiltros);
        Spinner spinnerEstado = findViewById(R.id.spinnerEstado);
        Spinner spinnerEstrellas = findViewById(R.id.spinnerEstrellas);

        String[] opcionesEstado = {"Todos", "Terminado", "En curso", "Pendiente"};
        ArrayAdapter<String> adaptadorEstado = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, opcionesEstado);
        spinnerEstado.setAdapter(adaptadorEstado);

        String[] opcionesEstrellas = {"Todos", "5 Estrellas", "4 o más", "3 o más", "2 o más", "1 o más"};
        ArrayAdapter<String> adaptadorEstrellas = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, opcionesEstrellas);
        spinnerEstrellas.setAdapter(adaptadorEstrellas);

        barraBusqueda.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String consulta) { return false; }

            @Override
            public boolean onQueryTextChange(String nuevoTexto) {
                textoBusquedaActual = nuevoTexto;
                aplicarFiltros();
                return true;
            }
        });

        grupoChipsFiltros.setOnCheckedStateChangeListener((grupo, idsMarcados) -> {
            if (!idsMarcados.isEmpty()) {
                int idSeleccionado = idsMarcados.get(0);
                if (idSeleccionado == R.id.chipTodos) categoriaActual = "Todos";
                else if (idSeleccionado == R.id.chipLibros) categoriaActual = "Libro";
                else if (idSeleccionado == R.id.chipJuegos) categoriaActual = "Videojuego";
                aplicarFiltros();
            }
        });

        spinnerEstado.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> padre, View vista, int posicion, long id) {
                estadoActual = opcionesEstado[posicion];
                aplicarFiltros();
            }
            @Override
            public void onNothingSelected(AdapterView<?> padre) {}
        });

        spinnerEstrellas.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> padre, View vista, int posicion, long id) {
                switch(posicion) {
                    case 0: estrellasMinimasActual = 0f; break;
                    case 1: estrellasMinimasActual = 5f; break;
                    case 2: estrellasMinimasActual = 4f; break;
                    case 3: estrellasMinimasActual = 3f; break;
                    case 4: estrellasMinimasActual = 2f; break;
                    case 5: estrellasMinimasActual = 1f; break;
                }
                aplicarFiltros();
            }
            @Override
            public void onNothingSelected(AdapterView<?> padre) {}
        });

        configurarDeslizarParaBorrar(recyclerView);
        ExtendedFloatingActionButton fabAñadir = findViewById(R.id.fabAdd);
        fabAñadir.setOnClickListener(vista -> startActivity(new Intent(PrincipalActivity.this, AgregarArticuloActivity.class)));
    }

    private void aplicarFiltros() {
        if (adaptador != null) {
            adaptador.filtrar(textoBusquedaActual, categoriaActual, estadoActual, estrellasMinimasActual);
        }
    }

    // Configura el gesto de arrastrar (swipe) para eliminar el registro usando la BBDD
    private void configurarDeslizarParaBorrar(RecyclerView recyclerView) {
        new ItemTouchHelper(new ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT | ItemTouchHelper.RIGHT) {
            @Override
            public boolean onMove(@NonNull RecyclerView recyclerView, @NonNull RecyclerView.ViewHolder contenedorAbajo, @NonNull RecyclerView.ViewHolder contenedorDestino) {
                return false;
            }

            @Override
            public void onSwiped(@NonNull RecyclerView.ViewHolder contenedor, int direccion) {
                int posicion = contenedor.getAdapterPosition();
                Articulo articuloABorrar = adaptador.obtenerArticuloEn(posicion);
                articuloViewModel.eliminar(articuloABorrar);
                Toast.makeText(PrincipalActivity.this, "Artículo eliminado", Toast.LENGTH_SHORT).show();
            }
        }).attachToRecyclerView(recyclerView);
    }
}