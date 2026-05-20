package com.oscar.mintory.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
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
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.auth.FirebaseAuth;
import com.oscar.mintory.R;
import com.oscar.mintory.model.Articulo;

public class MainActivity extends AppCompatActivity {

    private ArticuloViewModel articuloViewModel;
    private ArticuloAdapter adapter;
    private Button btnLogout;

    private String textoBusquedaActual = "";
    private String categoriaActual = "Todos";
    private String estadoActual = "Todos";
    private float estrellasMinimasActual = 0f;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        btnLogout = findViewById(R.id.btnLogout);
        btnLogout.setOnClickListener(v -> {
            FirebaseAuth.getInstance().signOut();
            Intent intent = new Intent(MainActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });

        RecyclerView recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setHasFixedSize(true);

        adapter = new ArticuloAdapter();
        recyclerView.setAdapter(adapter);

        adapter.setOnItemClickListener(articuloClicado -> {
            Intent intent = new Intent(MainActivity.this, DetalleArticuloActivity.class);
            intent.putExtra("articulo_extra", articuloClicado);
            startActivity(intent);
        });

        articuloViewModel = new ViewModelProvider(this).get(ArticuloViewModel.class);
        articuloViewModel.getTodosLosArticulos().observe(this, articulos -> {
            adapter.setArticulos(articulos);
            aplicarFiltros();
        });

        SearchView searchView = findViewById(R.id.searchView);
        ChipGroup chipGroup = findViewById(R.id.chipGroupFiltros);
        Spinner spinnerEstado = findViewById(R.id.spinnerEstado);
        Spinner spinnerEstrellas = findViewById(R.id.spinnerEstrellas);

        String[] opcionesEstado = {"Todos", "Terminado", "En curso", "Pendiente"};
        ArrayAdapter<String> adapterEstado = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, opcionesEstado);
        spinnerEstado.setAdapter(adapterEstado);

        String[] opcionesEstrellas = {"Todos", "5 Estrellas", "4 o más", "3 o más", "2 o más", "1 o más"};
        ArrayAdapter<String> adapterEstrellas = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, opcionesEstrellas);
        spinnerEstrellas.setAdapter(adapterEstrellas);

        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) { return false; }

            @Override
            public boolean onQueryTextChange(String newText) {
                textoBusquedaActual = newText;
                aplicarFiltros();
                return true;
            }
        });

        // Chips
        chipGroup.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (!checkedIds.isEmpty()) {
                int idSeleccionado = checkedIds.get(0);
                if (idSeleccionado == R.id.chipTodos) categoriaActual = "Todos";
                else if (idSeleccionado == R.id.chipLibros) categoriaActual = "Libro";
                else if (idSeleccionado == R.id.chipJuegos) categoriaActual = "Videojuego";
                aplicarFiltros();
            }
        });

        spinnerEstado.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                estadoActual = opcionesEstado[position];
                aplicarFiltros();
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        spinnerEstrellas.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                switch(position) {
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
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        configurarSwipeToDelete(recyclerView);
        FloatingActionButton fabAdd = findViewById(R.id.fabAdd);
        fabAdd.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, AddArticuloActivity.class)));
    }

    private void aplicarFiltros() {
        if (adapter != null) {
            adapter.filtrar(textoBusquedaActual, categoriaActual, estadoActual, estrellasMinimasActual);
        }
    }
    private void configurarSwipeToDelete(RecyclerView recyclerView) {
        new ItemTouchHelper(new ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT | ItemTouchHelper.RIGHT) {
            @Override
            public boolean onMove(@NonNull RecyclerView recyclerView, @NonNull RecyclerView.ViewHolder viewHolder, @NonNull RecyclerView.ViewHolder target) {
                return false;
            }

            @Override
            public void onSwiped(@NonNull RecyclerView.ViewHolder viewHolder, int direction) {
                int posicion = viewHolder.getAdapterPosition();
                Articulo articuloABorrar = adapter.getArticuloEn(posicion);
                articuloViewModel.eliminar(articuloABorrar);
                Toast.makeText(MainActivity.this, "Artículo eliminado", Toast.LENGTH_SHORT).show();
            }
        }).attachToRecyclerView(recyclerView);
    }
}