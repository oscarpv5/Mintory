package com.oscar.mintory.data.api;

import com.oscar.mintory.model.api.RespuestaGoogleBooks;
import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

// Interfaz de Retrofit para comunicarse con la API de Google Books
public interface ApiGoogleBooks {

    // Petición GET al endpoint "volumes" para realizar la búsqueda de libros
    @GET("volumes")
    Call<RespuestaGoogleBooks> buscarLibros(
            @Query("q") String consulta, // Término de búsqueda introducido por el usuario
            @Query("key") String claveApi // Clave de autenticación para acceder al servicio
    );
}