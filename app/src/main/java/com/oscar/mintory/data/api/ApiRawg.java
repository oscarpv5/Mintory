package com.oscar.mintory.data.api;

import com.oscar.mintory.model.api.RespuestaRawg;
import com.oscar.mintory.model.api.RespuestaDetalleVideojuego;
import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Path;
import retrofit2.http.Query;

// Interfaz de Retrofit para definir los endpoints de la API de videojuegos RAWG
public interface ApiRawg {

    // Realiza una petición GET para buscar videojuegos por nombre
    @GET("games")
    Call<RespuestaRawg> buscarVideojuegos(
            @Query("key") String claveApi,
            @Query("search") String consulta
    );

    // Realiza una petición GET para obtener los detalles de un videojuego concreto usando su ID
    @GET("games/{id}")
    Call<RespuestaDetalleVideojuego> obtenerDetallesVideojuego(
            @Path("id") int id,
            @Query("key") String claveApi
    );
}