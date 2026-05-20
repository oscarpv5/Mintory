package com.oscar.mintory.ui;

import android.content.Intent;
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
import com.oscar.mintory.model.api.GameDetailResponse;
import com.oscar.mintory.model.api.GoogleBooksResponse;
import com.oscar.mintory.model.api.GameItem;
import com.oscar.mintory.model.api.RawgResponse;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AddArticuloActivity extends AppCompatActivity {

    private TextInputEditText etBuscador;
    private Button btnBuscar, btnVolver;
    private RadioButton radioLibro;
    private RecyclerView recyclerResultados;
    private ResultadoAdapter resultadoAdapter;
    private ArticuloViewModel articuloViewModel;

    // NUEVO: Diccionario para guardar en memoria las IDs de RAWG temporalmente
    private Map<Articulo, Integer> mapaJuegosId = new HashMap<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_articulo);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        articuloViewModel = new ViewModelProvider(this).get(ArticuloViewModel.class);

        etBuscador = findViewById(R.id.etBuscador);
        btnBuscar = findViewById(R.id.btnBuscar);
        btnVolver = findViewById(R.id.btnVolver);
        radioLibro = findViewById(R.id.radioLibro);

        recyclerResultados = findViewById(R.id.recyclerResultados);
        recyclerResultados.setLayoutManager(new LinearLayoutManager(this));

        resultadoAdapter = new ResultadoAdapter();
        recyclerResultados.setAdapter(resultadoAdapter);

        // Gestionamos los clics delegados por el Adapter
        resultadoAdapter.setOnItemClickListener(new ResultadoAdapter.OnItemClickListener() {
            @Override
            public void onAñadirClick(Articulo articulo) {
                procesarAccion(articulo, true);
            }

            @Override
            public void onTarjetaClick(Articulo articulo) {
                procesarAccion(articulo, false);
            }
        });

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

        btnVolver.setOnClickListener(v -> finish());
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    private void procesarAccion(Articulo articulo, boolean directoAñadir) {
        if (mapaJuegosId.containsKey(articulo)) {
            int gameId = mapaJuegosId.get(articulo);
            obtenerDetallesJuego(gameId, articulo, directoAñadir);
        } else {
            ejecutarAccionFinal(articulo, directoAñadir);
        }
    }

    private void obtenerDetallesJuego(int gameId, Articulo articulo, boolean directoAñadir) {
        String apiKey = "c3741dbe6d7d4c66a82df4e756959492";

        RawgRetrofitClient.getApi().getGameDetails(gameId, apiKey).enqueue(new Callback<GameDetailResponse>() {
            @Override
            public void onResponse(Call<GameDetailResponse> call, Response<GameDetailResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    GameDetailResponse detalles = response.body();

                    if (detalles.developers != null && !detalles.developers.isEmpty()) {
                        articulo.setAutorODesarrolladora(detalles.developers.get(0).name);
                    }
                    if (detalles.description_raw != null && !detalles.description_raw.isEmpty()) {
                        articulo.setDescripcion(detalles.description_raw);
                    }
                }
                ejecutarAccionFinal(articulo, directoAñadir);
            }

            @Override
            public void onFailure(Call<GameDetailResponse> call, Throwable t) {
                ejecutarAccionFinal(articulo, directoAñadir);
            }
        });
    }

    private void ejecutarAccionFinal(Articulo articulo, boolean directoAñadir) {
        if (directoAñadir) {
            articuloViewModel.insertar(articulo, new ArticuloRepository.InsercionCallback() {
                @Override
                public void onExito() {
                    Toast.makeText(AddArticuloActivity.this, "¡" + articulo.getTitulo() + " añadido!", Toast.LENGTH_SHORT).show();
                    finish();
                }

                @Override
                public void onDuplicado() {
                    Toast.makeText(AddArticuloActivity.this, "Ya tienes este artículo en tu inventario", Toast.LENGTH_LONG).show();
                }
            });
        } else {
            Intent intent = new Intent(AddArticuloActivity.this, VistaPreviaActivity.class);
            intent.putExtra("articulo_extra", articulo);
            startActivity(intent);
        }
    }
    private void buscarLibros(String query) {
        String apiKey = "AIzaSyBoyyOvzMga634-mcMRpMWjegFyaUYD6ZQ";
        mapaJuegosId.clear();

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
                        String descripcion = (item.volumeInfo.description != null) ? item.volumeInfo.description : "Sin descripción disponible.";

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
        mapaJuegosId.clear();

        RawgRetrofitClient.getApi().searchGames(apiKey, query).enqueue(new Callback<RawgResponse>() {
            @Override
            public void onResponse(Call<RawgResponse> call, Response<RawgResponse> response) {
                if (response.isSuccessful() && response.body() != null && response.body().results != null) {
                    List<Articulo> listaResultados = new ArrayList<>();
                    FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
                    String userId = (currentUser != null) ? currentUser.getUid() : "";

                    for (GameItem item : response.body().results) {
                        String titulo = item.name;
                        String desarrolladora = "Cargando estudio...";
                        String fecha = (item.released != null) ? item.released : "N/A";
                        String imagen = (item.background_image != null) ? item.background_image : "";
                        String descripcion = "Cargando sinopsis...";

                        Articulo nuevoJuego = new Articulo(titulo, desarrolladora, fecha, imagen, "Hoy", 0.0f, "Pendiente", "Videojuego", userId, descripcion);

                        mapaJuegosId.put(nuevoJuego, item.id);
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