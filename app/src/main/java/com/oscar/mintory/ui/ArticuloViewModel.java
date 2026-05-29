package com.oscar.mintory.ui;

import android.app.Application;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.oscar.mintory.data.RepositorioArticulo;
import com.oscar.mintory.model.Articulo;
import java.util.List;

public class ArticuloViewModel extends AndroidViewModel {

    private RepositorioArticulo repositorio;
    private LiveData<List<Articulo>> todosLosArticulos;

    public ArticuloViewModel(Application aplicacion) {
        super(aplicacion);
        repositorio = new RepositorioArticulo(aplicacion);

        FirebaseUser usuarioActual = FirebaseAuth.getInstance().getCurrentUser();
        String idUsuario = (usuarioActual != null) ? usuarioActual.getUid() : "";

        todosLosArticulos = repositorio.obtenerTodosLosArticulos(idUsuario);
    }

    public LiveData<List<Articulo>> obtenerTodosLosArticulos() {
        return todosLosArticulos;
    }

    public void insertar(Articulo articulo, RepositorioArticulo.CallbackInsercion callback) {
        repositorio.insertar(articulo, callback);
    }

    public void insertar(Articulo articulo) {
        repositorio.insertar(articulo, null);
    }

    public void eliminar(Articulo articulo) {
        repositorio.eliminar(articulo);
    }

    public void actualizar(Articulo articulo) {
        repositorio.actualizar(articulo);
    }
}