package com.oscar.mintory.model.api;

import com.google.gson.annotations.SerializedName;
import java.util.List;

// Clase raíz que envuelve el JSON principal devuelto por RAWG
public class RespuestaRawg {
    @SerializedName("results")
    public List<ItemVideojuego> resultados;
}