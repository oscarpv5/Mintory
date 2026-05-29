package com.oscar.mintory.model.api;
import com.google.gson.annotations.SerializedName;
import java.util.List;

public class RespuestaGoogleBooks {
    @SerializedName("items")
    public List<ItemLibro> items;
}