package com.oscar.mintory.ui;

import android.os.Bundle;
import android.widget.Button;
import android.widget.RadioButton;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.oscar.mintory.R;
import com.oscar.mintory.data.ArticuloRepository;
import com.oscar.mintory.data.api.RetrofitClient;
import com.oscar.mintory.data.api.RawgRetrofitClient;
import com.oscar.mintory.model.Articulo;
import com.oscar.mintory.model.api.BookItem;
import com.oscar.mintory.model.api.GoogleBooksResponse;
import com.oscar.mintory.model.api.GameItem;
import com.oscar.mintory.model.api.RawgResponse;
import java.util.ArrayList;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Actividad encargada de la búsqueda de artículos (libros y videojuegos)
 * mediante APIs externas y su posterior inserción en la base de datos local.
 * Ahora muestra múltiples resultados en un RecyclerView y permite navegación hacia atrás.
 */
public class AddArticuloActivity extends AppCompatActivity {

    // Componentes de la interfaz de usuario
    private TextInputEditText etBuscador;
    private Button btnBuscar, btnVolver;
    private RadioButton radioLibro;

    // Componentes para la lista de resultados
    private RecyclerView recyclerResultados;
    private ResultadoAdapter resultadoAdapter;

    // Gestión de datos y persistencia
    private ArticuloViewModel articuloViewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_articulo);

        // Activar la flecha de "Atrás" en la barra superior (Toolbar)
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        // Inicializamos el ViewModel para gestionar la comunicación con Room
        articuloViewModel = new ViewModelProvider(this).get(ArticuloViewModel.class);

        // Enlazamos los componentes de la vista con nuestras variables de Java
        etBuscador = findViewById(R.id.etBuscador);
        btnBuscar = findViewById(R.id.btnBuscar);
        btnVolver = findViewById(R.id.btnVolver);
        radioLibro = findViewById(R.id.radioLibro);

        recyclerResultados = findViewById(R.id.recyclerResultados);
        recyclerResultados.setLayoutManager(new LinearLayoutManager(this));

        resultadoAdapter = new ResultadoAdapter();
        recyclerResultados.setAdapter(resultadoAdapter);

        resultadoAdapter.setOnItemClickListener(articuloSeleccionado -> {
            articuloViewModel.insertar(articuloSeleccionado, new ArticuloRepository.InsercionCallback() {
                @Override
                public void onExito() {
                    Toast.makeText(AddArticuloActivity.this, "¡" + articuloSeleccionado.getTitulo() + " añadido!", Toast.LENGTH_SHORT).show();
                    finish(); // Solo volvemos al catálogo si se ha guardado bien
                }

                @Override
                public void onDuplicado() {
                    Toast.makeText(AddArticuloActivity.this, "Ya tienes este artículo en tu inventario", Toast.LENGTH_LONG).show();
                }
            });
        });

        // Configuramos el listener del botón de búsqueda
        btnBuscar.setOnClickListener(v -> {
            String consulta = etBuscador.getText().toString().trim();
            if (!consulta.isEmpty()) {
                if (radioLibro.isChecked()) {
                    buscarLibros(consulta);
                } else {
                    buscarVideojuegos(consulta);
                }
            } else {
                Toast.makeText(this, "Por favor, escribe un título", Toast.LENGTH_SHORT).show();
            }
        });

        // Configuramos el listener del botón de cancelar/volver
        btnVolver.setOnClickListener(v -> {
            finish();
        });
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    private void buscarLibros(String query) {
        String apiKey = "AIzaSyBoyyOvzMga634-mcMRpMWjegFyaUYD6ZQ";

        RetrofitClient.getApi().searchBooks(query, apiKey).enqueue(new Callback<GoogleBooksResponse>() {
            @Override
            public void onResponse(Call<GoogleBooksResponse> call, Response<GoogleBooksResponse> response) {
                if (response.isSuccessful() && response.body() != null && response.body().items != null) {

                    List<Articulo> listaResultados = new ArrayList<>();
                    FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
                    String userId = (currentUser != null) ? currentUser.getUid() : "";

                    for (BookItem item : response.body().items) {
                        String titulo = item.volumeInfo.title;
                        String autor = (item.volumeInfo.authors != null) ? item.volumeInfo.authors.get(0) : "Autor desconocido";
                        String fecha = (item.volumeInfo.publishedDate != null) ? item.volumeInfo.publishedDate : "N/A";
                        String imagen = (item.volumeInfo.imageLinks != null) ? item.volumeInfo.imageLinks.thumbnail.replace("http:", "https:") : "";

                        // NUEVO: Intentamos capturar la descripción de la web
                        String descripcion = (item.volumeInfo.description != null) ? item.volumeInfo.description : "Sin descripción disponible.";

                        // NUEVO: Añadimos la variable descripcion al final del constructor
                        Articulo nuevoLibro = new Articulo(titulo, autor, fecha, imagen, "Hoy", 0.0f, "Pendiente", "Libro", userId, descripcion);
                        listaResultados.add(nuevoLibro);
                    }
                    resultadoAdapter.setResultados(listaResultados);

                } else {
                    Toast.makeText(AddArticuloActivity.this, "No se encontraron libros", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<GoogleBooksResponse> call, Throwable t) {
                Toast.makeText(AddArticuloActivity.this, "Error de red: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void buscarVideojuegos(String query) {
        String apiKey = "c3741dbe6d7d4c66a82df4e756959492";

        RawgRetrofitClient.getApi().searchGames(apiKey, query).enqueue(new Callback<RawgResponse>() {
            @Override
            public void onResponse(Call<RawgResponse> call, Response<RawgResponse> response) {
                if (response.isSuccessful() && response.body() != null && response.body().results != null) {

                    List<Articulo> listaResultados = new ArrayList<>();
                    FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
                    String userId = (currentUser != null) ? currentUser.getUid() : "";

                    for (GameItem item : response.body().results) {
                        String titulo = item.name;
                        String desarrolladora = "Estudio desconocido";
                        String fecha = (item.released != null) ? item.released : "N/A";
                        String imagen = (item.background_image != null) ? item.background_image : "";

                        // NUEVO: La búsqueda rápida de RAWG no devuelve descripción, ponemos un texto por defecto
                        String descripcion = "Sin descripción disponible.";

                        // NUEVO: Añadimos la variable descripcion al final del constructor
                        Articulo nuevoJuego = new Articulo(titulo, desarrolladora, fecha, imagen, "Hoy", 0.0f, "Pendiente", "Videojuego", userId, descripcion);
                        listaResultados.add(nuevoJuego);
                    }
                    resultadoAdapter.setResultados(listaResultados);

                } else {
                    Toast.makeText(AddArticuloActivity.this, "No se encontraron videojuegos", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<RawgResponse> call, Throwable t) {
                Toast.makeText(AddArticuloActivity.this, "Error de red: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }
}