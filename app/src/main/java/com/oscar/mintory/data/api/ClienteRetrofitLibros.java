package com.oscar.mintory.data.api;

import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class ClienteRetrofitLibros {
    private static final String URL_BASE = "https://www.googleapis.com/books/v1/";
    private static Retrofit clienteRetrofit = null;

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