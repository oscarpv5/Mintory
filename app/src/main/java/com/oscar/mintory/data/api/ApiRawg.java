package com.oscar.mintory.data.api;

import com.oscar.mintory.model.api.RespuestaRawg;
import com.oscar.mintory.model.api.RespuestaDetalleVideojuego;
import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface ApiRawg {
    @GET("games")
    Call<RespuestaRawg> buscarVideojuegos(
            @Query("key") String claveApi,
            @Query("search") String consulta
    );

    @GET("games/{id}")
    Call<RespuestaDetalleVideojuego> obtenerDetallesVideojuego(
            @Path("id") int id,
            @Query("key") String claveApi
    );
}