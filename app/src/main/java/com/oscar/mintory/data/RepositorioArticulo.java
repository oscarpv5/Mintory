package com.oscar.mintory.data;

import android.app.Application;
import androidx.lifecycle.LiveData;
import com.oscar.mintory.model.Articulo;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class RepositorioArticulo {

    private ArticuloDao articuloDao;

    private static final int NUMERO_DE_HILOS = 4;
    static final ExecutorService ejecutorEscrituraBaseDatos =
            Executors.newFixedThreadPool(NUMERO_DE_HILOS);

    public RepositorioArticulo(Application application) {
        BaseDatosApp db = BaseDatosApp.obtenerInstancia(application);
        articuloDao = db.articuloDao();
    }

    public LiveData<List<Articulo>> obtenerTodosLosArticulos(String idUsuario) {
        return articuloDao.obtenerTodos(idUsuario);
    }

    public LiveData<List<Articulo>> obtenerArticulosPorEstado(String estado, String idUsuario) {
        return articuloDao.obtenerPorEstado(estado, idUsuario);
    }

    public interface CallbackInsercion {
        void enExito();
        void enDuplicado();
    }

    public void insertar(Articulo articulo, CallbackInsercion callback) {
        ejecutorEscrituraBaseDatos.execute(() -> {
            int cantidad = articuloDao.comprobarSiExiste(articulo.getTitulo(), articulo.getIdUsuario());

            new android.os.Handler(android.os.Looper.getMainLooper()).post(() -> {
                if (cantidad > 0) {
                    if (callback != null) callback.enDuplicado();
                } else {
                    ejecutorEscrituraBaseDatos.execute(() -> articuloDao.insertar(articulo));
                    if (callback != null) callback.enExito();
                }
            });
        });
    }

    public void insertar(Articulo articulo) {
        insertar(articulo, null);
    }

    public void actualizar(Articulo articulo) {
        ejecutorEscrituraBaseDatos.execute(() -> {
            articuloDao.actualizar(articulo);
        });
    }

    public void eliminar(Articulo articulo) {
        ejecutorEscrituraBaseDatos.execute(() -> {
            articuloDao.eliminar(articulo);
        });
    }
}