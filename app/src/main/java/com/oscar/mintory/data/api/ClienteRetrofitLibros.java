package com.oscar.mintory.data.api;

import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

// Cliente Singleton para gestionar la conexión con la API de Google Books
public class ClienteRetrofitLibros {
    // URL base requerida por Retrofit para realizar las peticiones
    private static final String URL_BASE = "https://www.googleapis.com/books/v1/";
    private static Retrofit clienteRetrofit = null;

    // Crea y devuelve una única instancia del cliente Retrofit
    public static ApiGoogleBooks obtenerApi() {
        if (clienteRetrofit == null) {
            clienteRetrofit = new Retrofit.Builder()
                    .baseUrl(URL_BASE)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
        }
        return clienteRetrofit.create(ApiGoogleBooks.class);
    }
}