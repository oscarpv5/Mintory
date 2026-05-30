package com.oscar.mintory.data;

import android.app.Application;
import androidx.lifecycle.LiveData;
import com.oscar.mintory.model.Articulo;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

// Clase que abstrae el origen de datos y proporciona una API limpia para los ViewModels
public class RepositorioArticulo {

    private ArticuloDao articuloDao;

    // Pool de hilos para ejecutar las consultas SQL en segundo plano y no bloquear la interfaz
    private static final int NUMERO_DE_HILOS = 4;
    static final ExecutorService ejecutorEscrituraBaseDatos =
            Executors.newFixedThreadPool(NUMERO_DE_HILOS);

    // Constructor que inicializa la base de datos y su DAO
    public RepositorioArticulo(Application application) {
        BaseDatosApp db = BaseDatosApp.obtenerInstancia(application);
        articuloDao = db.articuloDao();
    }

    // Devuelve todos los artículos en un objeto observable (LiveData)
    public LiveData<List<Articulo>> obtenerTodosLosArticulos(String idUsuario) {
        return articuloDao.obtenerTodos(idUsuario);
    }

    // Devuelve los artículos filtrados en un objeto observable (LiveData)
    public LiveData<List<Articulo>> obtenerArticulosPorEstado(String estado, String idUsuario) {
        return articuloDao.obtenerPorEstado(estado, idUsuario);
    }

    // Interfaz para gestionar las respuestas de la inserción desde la vista
    public interface CallbackInsercion {
        void enExito();
        void enDuplicado();
    }

    // Inserta un artículo validando previamente si ya existe en la base de datos
    public void insertar(Articulo articulo, CallbackInsercion callback) {
        ejecutorEscrituraBaseDatos.execute(() -> {
            int cantidad = articuloDao.comprobarSiExiste(articulo.getTitulo(), articulo.getIdUsuario());

            new android.os.Handler(android.os.Looper.getMainLooper()).post(() -> {
                if (cantidad > 0) {
                    if (callback != null) callback.enDuplicado(); // El artículo ya existe
                } else {
                    ejecutorEscrituraBaseDatos.execute(() -> articuloDao.insertar(articulo));
                    if (callback != null) callback.enExito(); // El artículo se inserta correctamente
                }
            });
        });
    }

    // Método de conveniencia para insertar artículos sin necesidad de escuchar la respuesta
    public void insertar(Articulo articulo) {
        insertar(articulo, null);
    }

    // Envía la orden de actualización al DAO en un hilo secundario
    public void actualizar(Articulo articulo) {
        ejecutorEscrituraBaseDatos.execute(() -> {
            articuloDao.actualizar(articulo);
        });
    }

    // Envía la orden de eliminación al DAO en un hilo secundario
    public void eliminar(Articulo articulo) {
        ejecutorEscrituraBaseDatos.execute(() -> {
            articuloDao.eliminar(articulo);
        });
    }
}