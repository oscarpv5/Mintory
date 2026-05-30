package com.oscar.mintory.model.api;

import com.google.gson.annotations.SerializedName;
import java.util.List;

// Contiene los metadatos principales de un libro devueltos por la API
public class InfoVolumen {
    @SerializedName("title")
    public String titulo;

    @SerializedName("authors")
    public List<String> autores;

    @SerializedName("publishedDate")
    public String fechaPublicacion;

    @SerializedName("imageLinks")
    public EnlacesImagenes enlacesImagenes;

    @SerializedName("description")
    public String descripcion;
}