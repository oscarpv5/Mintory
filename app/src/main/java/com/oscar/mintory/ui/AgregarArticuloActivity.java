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
import com.oscar.mintory.data.RepositorioArticulo;
import com.oscar.mintory.data.api.ClienteRetrofitLibros;
import com.oscar.mintory.data.api.ClienteRetrofitRawg;
import com.oscar.mintory.model.Articulo;
import com.oscar.mintory.model.api.ItemLibro;
import com.oscar.mintory.model.api.RespuestaDetalleVideojuego;
import com.oscar.mintory.model.api.RespuestaGoogleBooks;
import com.oscar.mintory.model.api.ItemVideojuego;
import com.oscar.mintory.model.api.RespuestaRawg;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

// Pantalla para buscar y añadir nuevos artículos desde las APIs (Google Books o RAWG)
public class AgregarArticuloActivity extends AppCompatActivity {

    private TextInputEditText etBuscador;
    private Button btnBuscar, btnVolver;
    private RadioButton radioLibro;
    private RecyclerView recyclerResultados;
    private AdaptadorResultado adaptadorResultados;
    private ArticuloViewModel articuloViewModel;

    // Almacena temporalmente los IDs de RAWG para pedir detalles extra si el usuario hace clic
    private Map<Articulo, Integer> mapaIdsJuegos = new HashMap<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_agregar_articulo);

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

        adaptadorResultados = new AdaptadorResultado();
        recyclerResultados.setAdapter(adaptadorResultados);

        adaptadorResultados.establecerEscuchadorClic(new AdaptadorResultado.EscuchadorClicItem() {
            @Override
            public void alHacerClicAñadir(Articulo articulo) {
                procesarAccion(articulo, true);
            }

            @Override
            public void alHacerClicTarjeta(Articulo articulo) {
                procesarAccion(articulo, false);
            }
        });

        // Lanza la búsqueda según el tipo seleccionado (Libro o Videojuego)
        btnBuscar.setOnClickListener(vista -> {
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

        btnVolver.setOnClickListener(vista -> finish());
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    // Dirige el flujo evaluando si es necesario hacer una segunda petición para traer más datos del juego
    private void procesarAccion(Articulo articulo, boolean directoAñadir) {
        if (mapaIdsJuegos.containsKey(articulo)) {
            int idJuego = mapaIdsJuegos.get(articulo);
            obtenerDetallesJuego(idJuego, articulo, directoAñadir);
        } else {
            ejecutarAccionFinal(articulo, directoAñadir);
        }
    }

    // Pide detalles extra (como desarrolladora y sinopsis) a la API de RAWG antes de proceder
    private void obtenerDetallesJuego(int idJuego, Articulo articulo, boolean directoAñadir) {
        String claveApi = "c3741dbe6d7d4c66a82df4e756959492";

        ClienteRetrofitRawg.obtenerApi().obtenerDetallesVideojuego(idJuego, claveApi).enqueue(new Callback<RespuestaDetalleVideojuego>() {
            @Override
            public void onResponse(Call<RespuestaDetalleVideojuego> llamada, Response<RespuestaDetalleVideojuego> respuesta) {
                if (respuesta.isSuccessful() && respuesta.body() != null) {
                    RespuestaDetalleVideojuego detalles = respuesta.body();

                    if (detalles.desarrolladores != null && !detalles.desarrolladores.isEmpty()) {
                        articulo.setAutorODesarrolladora(detalles.desarrolladores.get(0).nombre);
                    }
                    if (detalles.descripcionPura != null && !detalles.descripcionPura.isEmpty()) {
                        articulo.setDescripcion(detalles.descripcionPura);
                    }
                }
                ejecutarAccionFinal(articulo, directoAñadir);
            }

            @Override
            public void onFailure(Call<RespuestaDetalleVideojuego> llamada, Throwable error) {
                ejecutarAccionFinal(articulo, directoAñadir);
            }
        });
    }

    // Inserta directamente en la BBDD o navega a la Vista Previa
    private void ejecutarAccionFinal(Articulo articulo, boolean directoAñadir) {
        if (directoAñadir) {
            articuloViewModel.insertar(articulo, new RepositorioArticulo.CallbackInsercion() {
                @Override
                public void enExito() {
                    Toast.makeText(AgregarArticuloActivity.this, "¡" + articulo.getTitulo() + " añadido!", Toast.LENGTH_SHORT).show();
                    finish();
                }

                @Override
                public void enDuplicado() {
                    Toast.makeText(AgregarArticuloActivity.this, "Ya tienes este artículo en tu inventario", Toast.LENGTH_LONG).show();
                }
            });
        } else {
            Intent intento = new Intent(AgregarArticuloActivity.this, VistaPreviaActivity.class);
            intento.putExtra("articulo_extra", articulo);
            startActivity(intento);
        }
    }

    // Ejecuta la petición GET a Google Books
    private void buscarLibros(String consulta) {
        String claveApi = "AIzaSyBoyyOvzMga634-mcMRpMWjegFyaUYD6ZQ";
        mapaIdsJuegos.clear();

        ClienteRetrofitLibros.obtenerApi().buscarLibros(consulta, claveApi).enqueue(new Callback<RespuestaGoogleBooks>() {
            @Override
            public void onResponse(Call<RespuestaGoogleBooks> llamada, Response<RespuestaGoogleBooks> respuesta) {
                if (respuesta.isSuccessful() && respuesta.body() != null && respuesta.body().items != null) {
                    List<Articulo> listaResultados = new ArrayList<>();
                    FirebaseUser usuarioActual = FirebaseAuth.getInstance().getCurrentUser();
                    String idUsuario = (usuarioActual != null) ? usuarioActual.getUid() : "";

                    for (ItemLibro item : respuesta.body().items) {
                        String titulo = item.infoVolumen.titulo;
                        String autor = (item.infoVolumen.autores != null) ? item.infoVolumen.autores.get(0) : "Autor desconocido";
                        String fecha = (item.infoVolumen.fechaPublicacion != null) ? item.infoVolumen.fechaPublicacion : "N/A";
                        String imagen = (item.infoVolumen.enlacesImagenes != null) ? item.infoVolumen.enlacesImagenes.miniatura.replace("http:", "https:") : "";
                        String descripcion = (item.infoVolumen.descripcion != null) ? item.infoVolumen.descripcion : "Sin descripción disponible.";

                        Articulo nuevoLibro = new Articulo(titulo, autor, fecha, imagen, "Hoy", 0.0f, "Pendiente", "Libro", idUsuario, descripcion);
                        listaResultados.add(nuevoLibro);
                    }
                    adaptadorResultados.establecerResultados(listaResultados);
                } else {
                    Toast.makeText(AgregarArticuloActivity.this, "No se encontraron libros", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<RespuestaGoogleBooks> llamada, Throwable error) {
                Toast.makeText(AgregarArticuloActivity.this, "Error de red: " + error.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    // Ejecuta la petición GET a RAWG
    private void buscarVideojuegos(String consulta) {
        String claveApi = "c3741dbe6d7d4c66a82df4e756959492";
        mapaIdsJuegos.clear();

        ClienteRetrofitRawg.obtenerApi().buscarVideojuegos(claveApi, consulta).enqueue(new Callback<RespuestaRawg>() {
            @Override
            public void onResponse(Call<RespuestaRawg> llamada, Response<RespuestaRawg> respuesta) {
                if (respuesta.isSuccessful() && respuesta.body() != null && respuesta.body().resultados != null) {
                    List<Articulo> listaResultados = new ArrayList<>();
                    FirebaseUser usuarioActual = FirebaseAuth.getInstance().getCurrentUser();
                    String idUsuario = (usuarioActual != null) ? usuarioActual.getUid() : "";

                    for (ItemVideojuego item : respuesta.body().resultados) {
                        String titulo = item.nombre;
                        String desarrolladora = "Cargando estudio...";
                        String fecha = (item.fechaLanzamiento != null) ? item.fechaLanzamiento : "N/A";
                        String imagen = (item.imagenFondo != null) ? item.imagenFondo : "";
                        String descripcion = "Cargando sinopsis...";

                        Articulo nuevoJuego = new Articulo(titulo, desarrolladora, fecha, imagen, "Hoy", 0.0f, "Pendiente", "Videojuego", idUsuario, descripcion);

                        mapaIdsJuegos.put(nuevoJuego, item.id);
                        listaResultados.add(nuevoJuego);
                    }
                    adaptadorResultados.establecerResultados(listaResultados);
                } else {
                    Toast.makeText(AgregarArticuloActivity.this, "No se encontraron videojuegos", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<RespuestaRawg> llamada, Throwable error) {
                Toast.makeText(AgregarArticuloActivity.this, "Error de red: " + error.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }
}