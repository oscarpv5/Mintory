package com.oscar.mintory.model.api;
import com.google.gson.annotations.SerializedName;
import java.util.List;

public class RespuestaRawg {
    @SerializedName("results")
    public List<ItemVideojuego> resultados;
}