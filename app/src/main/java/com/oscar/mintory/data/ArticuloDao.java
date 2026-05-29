package com.oscar.mintory.data;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import com.oscar.mintory.model.Articulo;
import java.util.List;

@Dao
public interface ArticuloDao {

    @Insert
    void insertar(Articulo articulo);

    @Update
    void actualizar(Articulo articulo);

    @Delete
    void eliminar(Articulo articulo);

    @Query("SELECT * FROM articulos WHERE userId = :idUsuario ORDER BY titulo ASC")
    LiveData<List<Articulo>> obtenerTodos(String idUsuario);

    @Query("SELECT * FROM articulos WHERE estado = :estadoFiltro AND userId = :idUsuario")
    LiveData<List<Articulo>> obtenerPorEstado(String estadoFiltro, String idUsuario);

    @Query("SELECT COUNT(*) FROM articulos WHERE titulo = :titulo AND userId = :idUsuario")
    int comprobarSiExiste(String titulo, String idUsuario);
}