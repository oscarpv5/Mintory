package com.oscar.mintory.ui;

import android.app.Application;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.oscar.mintory.data.ArticuloRepository;
import com.oscar.mintory.model.Articulo;
import java.util.List;

public class ArticuloViewModel extends AndroidViewModel {

    private ArticuloRepository repository;
    private LiveData<List<Articulo>> todosLosArticulos;

    public ArticuloViewModel(Application application) {
        super(application);
        repository = new ArticuloRepository(application);

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        String userId = (user != null) ? user.getUid() : "";

        todosLosArticulos = repository.getTodosLosArticulos(userId);
    }

    public LiveData<List<Articulo>> getTodosLosArticulos() {
        return todosLosArticulos;
    }

    public void insertar(Articulo articulo, ArticuloRepository.InsercionCallback callback) {
        repository.insertar(articulo, callback);
    }

    public void insertar(Articulo articulo) {
        repository.insertar(articulo, null);
    }

    public void eliminar(Articulo articulo) {
        repository.eliminar(articulo);
    }

    public void actualizar(Articulo articulo) {
        repository.actualizar(articulo);
    }
}