package com.oscar.mintory.model.api;

import com.google.gson.annotations.SerializedName;

// Mapea el objeto de enlaces de imágenes devuelto por la API de Google Books
public class EnlacesImagenes {
    @SerializedName("thumbnail")
    public String miniatura;
}