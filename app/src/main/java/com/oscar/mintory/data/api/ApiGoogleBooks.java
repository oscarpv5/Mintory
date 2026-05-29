package com.oscar.mintory.data.api;

import com.oscar.mintory.model.api.RespuestaGoogleBooks;
import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

public interface ApiGoogleBooks {
    @GET("volumes")
    Call<RespuestaGoogleBooks> buscarLibros(
            @Query("q") String consulta,
            @Query("key") String claveApi
    );
}