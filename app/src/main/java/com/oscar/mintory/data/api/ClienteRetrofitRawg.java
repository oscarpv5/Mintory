package com.oscar.mintory.data.api;

import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

// Cliente Singleton para gestionar la conexión con la API de RAWG
public class ClienteRetrofitRawg {
    // URL base requerida por Retrofit para realizar las peticiones
    private static final String URL_BASE = "https://api.rawg.io/api/";
    private static Retrofit clienteRetrofit = null;

    // Crea y devuelve una única instancia del cliente Retrofit
    public static ApiRawg obtenerApi() {
        if (clienteRetrofit == null) {
            clienteRetrofit = new Retrofit.Builder()
                    .baseUrl(URL_BASE)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
        }
        return clienteRetrofit.create(ApiRawg.class);
    }
}