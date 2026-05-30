package com.oscar.mintory.data;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import com.oscar.mintory.model.Articulo;
import java.util.List;

// Interfaz DAO para mapear los métodos Java con sentencias SQL de la base de datos
@Dao
public interface ArticuloDao {

    // Inserta un nuevo registro en la tabla de artículos
    @Insert
    void insertar(Articulo articulo);

    // Actualiza los datos de un artículo que ya existe en la base de datos
    @Update
    void actualizar(Articulo articulo);

    // Elimina un registro de la tabla de artículos
    @Delete
    void eliminar(Articulo articulo);

    // Devuelve todos los artículos de un usuario ordenados alfabéticamente
    @Query("SELECT * FROM articulos WHERE userId = :idUsuario ORDER BY titulo ASC")
    LiveData<List<Articulo>> obtenerTodos(String idUsuario);

    // Devuelve los artículos de un usuario filtrados por su estado de progreso
    @Query("SELECT * FROM articulos WHERE estado = :estadoFiltro AND userId = :idUsuario")
    LiveData<List<Articulo>> obtenerPorEstado(String estadoFiltro, String idUsuario);

    // Comprueba cuántos artículos existen con un título determinado para validar duplicados
    @Query("SELECT COUNT(*) FROM articulos WHERE titulo = :titulo AND userId = :idUsuario")
    int comprobarSiExiste(String titulo, String idUsuario);
}