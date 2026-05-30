package com.oscar.mintory.model.api;

import com.google.gson.annotations.SerializedName;
import java.util.List;

// Mapea la respuesta extendida al pedir los detalles concretos de un videojuego
public class RespuestaDetalleVideojuego {
    @SerializedName("description_raw")
    public String descripcionPura;

    @SerializedName("developers")
    public List<Desarrollador> desarrolladores;

    // Subclase para extraer únicamente el nombre de la desarrolladora
    public static class Desarrollador {
        @SerializedName("name")
        public String nombre;
    }
}