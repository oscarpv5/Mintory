package com.oscar.mintory.model.api;
import com.google.gson.annotations.SerializedName;
import java.util.List;

public class RespuestaDetalleVideojuego {
    @SerializedName("description_raw")
    public String descripcionPura;

    @SerializedName("developers")
    public List<Desarrollador> desarrolladores;

    public static class Desarrollador {
        @SerializedName("name")
        public String nombre;
    }
}