package com.oscar.mintory.model.api;

import com.google.gson.annotations.SerializedName;

// Representa un único resultado de libro dentro de la lista de Google Books
public class ItemLibro {
    @SerializedName("volumeInfo")
    public InfoVolumen infoVolumen;
}