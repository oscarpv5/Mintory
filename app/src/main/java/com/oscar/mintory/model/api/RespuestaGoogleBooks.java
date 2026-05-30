package com.oscar.mintory.model.api;

import com.google.gson.annotations.SerializedName;
import java.util.List;

// Clase raíz que envuelve el JSON principal devuelto por Google Books
public class RespuestaGoogleBooks {
    @SerializedName("items")
    public List<ItemLibro> items;
}