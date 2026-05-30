package com.oscar.mintory.model.api;

import com.google.gson.annotations.SerializedName;

// Representa los datos básicos de un videojuego devueltos en la búsqueda de RAWG
public class ItemVideojuego {
    @SerializedName("id")
    public int id;

    @SerializedName("name")
    public String nombre;

    @SerializedName("released")
    public String fechaLanzamiento;

    @SerializedName("background_image")
    public String imagenFondo;
}