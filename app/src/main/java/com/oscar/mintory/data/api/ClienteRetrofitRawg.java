package com.oscar.mintory.data.api;

import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class ClienteRetrofitRawg {
    private static final String URL_BASE = "https://api.rawg.io/api/";
    private static Retrofit clienteRetrofit = null;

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