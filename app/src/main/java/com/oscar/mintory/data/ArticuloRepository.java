package com.oscar.mintory.data;

import android.app.Application;
import androidx.lifecycle.LiveData;
import com.oscar.mintory.model.Articulo;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ArticuloRepository {

    private ArticuloDao articuloDao;

    // Usamos un ExecutorService para correr las operaciones de base de datos en segundo plano
    private static final int NUMBER_OF_THREADS = 4;
    static final ExecutorService databaseWriteExecutor =
            Executors.newFixedThreadPool(NUMBER_OF_THREADS);

    // Constructor
    public ArticuloRepository(Application application) {
        AppDatabase db = AppDatabase.getDatabase(application);
        articuloDao = db.articuloDao();
    }

    public LiveData<List<Articulo>> getTodosLosArticulos(String userId) {
        return articuloDao.obtenerTodos(userId);
    }

    public LiveData<List<Articulo>> getArticulosPorEstado(String estado, String userId) {
        return articuloDao.obtenerPorEstado(estado, userId);
    }

    public interface InsercionCallback {
        void onExito();
        void onDuplicado();
    }

    public void insertar(Articulo articulo, InsercionCallback callback) {
        databaseWriteExecutor.execute(() -> {
            int cantidad = articuloDao.comprobarSiExiste(articulo.getTitulo(), articulo.getUserId());

            new android.os.Handler(android.os.Looper.getMainLooper()).post(() -> {
                if (cantidad > 0) {
                    if (callback != null) callback.onDuplicado();
                } else {
                    databaseWriteExecutor.execute(() -> articuloDao.insertar(articulo));
                    if (callback != null) callback.onExito();
                }
            });
        });
    }

    public void insertar(Articulo articulo) {
        insertar(articulo, null);
    }

    public void actualizar(Articulo articulo) {
        databaseWriteExecutor.execute(() -> {
            articuloDao.actualizar(articulo);
        });
    }

    public void eliminar(Articulo articulo) {
        databaseWriteExecutor.execute(() -> {
            articuloDao.eliminar(articulo);
        });
    }
}