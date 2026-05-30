package com.oscar.mintory.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.oscar.mintory.R;
import com.oscar.mintory.model.Articulo;
import java.util.ArrayList;
import java.util.List;

// Adaptador para mostrar los resultados devueltos por las búsquedas en las APIs externas
public class AdaptadorResultado extends RecyclerView.Adapter<AdaptadorResultado.ResultadoViewHolder> {

    private List<Articulo> resultados = new ArrayList<>();
    private EscuchadorClicItem escuchador;

    // Define los dos posibles flujos: añadir directamente o abrir la vista previa
    public interface EscuchadorClicItem {
        void alHacerClicAñadir(Articulo articulo);
        void alHacerClicTarjeta(Articulo articulo);
    }

    public void establecerEscuchadorClic(EscuchadorClicItem escuchador) {
        this.escuchador = escuchador;
    }

    public void establecerResultados(List<Articulo> resultados) {
        this.resultados = resultados;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ResultadoViewHolder onCreateViewHolder(@NonNull ViewGroup padre, int tipoVista) {
        View vista = LayoutInflater.from(padre.getContext())
                .inflate(R.layout.item_resultado, padre, false);
        return new ResultadoViewHolder(vista);
    }

    @Override
    public void onBindViewHolder(@NonNull ResultadoViewHolder contenedor, int posicion) {
        Articulo articulo = resultados.get(posicion);

        contenedor.txtTitulo.setText(articulo.getTitulo());
        contenedor.txtAutor.setText(articulo.getAutorODesarrolladora());

        if (articulo.getCaratulaUrl() != null && !articulo.getCaratulaUrl().isEmpty()) {
            Glide.with(contenedor.itemView.getContext())
                    .load(articulo.getCaratulaUrl())
                    .into(contenedor.imgCaratula);
        } else {
            contenedor.imgCaratula.setImageResource(android.R.drawable.ic_menu_gallery);
        }

        // Evento para el botón rápido de "Añadir"
        contenedor.btnAñadir.setOnClickListener(vista -> {
            if (escuchador != null) escuchador.alHacerClicAñadir(articulo);
        });

        // Evento para tocar en cualquier otra parte de la tarjeta y ver la vista previa
        contenedor.itemView.setOnClickListener(vista -> {
            if (escuchador != null) escuchador.alHacerClicTarjeta(articulo);
        });
    }

    @Override
    public int getItemCount() {
        return resultados.size();
    }

    static class ResultadoViewHolder extends RecyclerView.ViewHolder {
        ImageView imgCaratula;
        TextView txtTitulo, txtAutor;
        Button btnAñadir;

        public ResultadoViewHolder(@NonNull View vistaItem) {
            super(vistaItem);
            imgCaratula = vistaItem.findViewById(R.id.imgResCaratula);
            txtTitulo = vistaItem.findViewById(R.id.txtResTitulo);
            txtAutor = vistaItem.findViewById(R.id.txtResAutor);
            btnAñadir = vistaItem.findViewById(R.id.btnResAñadir);
        }
    }
}