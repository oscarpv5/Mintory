package com.oscar.mintory.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.RatingBar;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.oscar.mintory.R;
import com.oscar.mintory.model.Articulo;
import java.util.ArrayList;
import java.util.List;

public class ArticuloAdapter extends RecyclerView.Adapter<ArticuloAdapter.ArticuloHolder> {

    private List<Articulo> listaArticulos = new ArrayList<>();
    private List<Articulo> listaCompleta = new ArrayList<>();
    private OnItemClickListener listener;

    public interface OnItemClickListener {
        void onItemClick(Articulo articulo);
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public ArticuloHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View itemView = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_articulo, parent, false);
        return new ArticuloHolder(itemView);
    }

    @Override
    public void onBindViewHolder(@NonNull ArticuloHolder holder, int position) {
        Articulo articuloActual = listaArticulos.get(position);

        holder.txtTitulo.setText(articuloActual.getTitulo());
        holder.txtAutor.setText(articuloActual.getAutorODesarrolladora());
        holder.txtEstado.setText(articuloActual.getEstado());
        holder.rbValoracion.setRating(articuloActual.getValoracion());

        String desc = articuloActual.getDescripcion();
        if (desc != null && !desc.trim().isEmpty()) {
            holder.txtDescripcionBreve.setText(desc);
        } else {
            holder.txtDescripcionBreve.setText("Sin descripción disponible.");
        }

        Glide.with(holder.itemView.getContext())
                .load(articuloActual.getCaratulaUrl())
                .placeholder(android.R.drawable.ic_menu_gallery)
                .into(holder.imgCaratula);

        holder.itemView.setOnClickListener(v -> {
            int posicionActual = holder.getAdapterPosition();
            if (listener != null && posicionActual != RecyclerView.NO_POSITION) {
                listener.onItemClick(listaArticulos.get(posicionActual));
            }
        });
    }

    @Override
    public int getItemCount() {
        return listaArticulos.size();
    }

    public Articulo getArticuloEn(int posicion) {
        return listaArticulos.get(posicion);
    }

    public void setArticulos(List<Articulo> articulos) {
        this.listaCompleta = new ArrayList<>(articulos);
        this.listaArticulos = new ArrayList<>(articulos);
        notifyDataSetChanged();
    }
    public void filtrar(String textoBusqueda, String categoria, String estado, float estrellasMinimas) {
        List<Articulo> listaFiltrada = new ArrayList<>();

        String busquedaSegura = (textoBusqueda != null) ? textoBusqueda.toLowerCase() : "";
        String categoriaSegura = (categoria != null) ? categoria : "Todos";
        String estadoSeguro = (estado != null) ? estado : "Todos";

        for (Articulo articulo : listaCompleta) {
            String tituloArticulo = (articulo.getTitulo() != null) ? articulo.getTitulo().toLowerCase() : "";
            String tipoArticulo = (articulo.getTipo() != null) ? articulo.getTipo() : "";
            String estadoArticulo = (articulo.getEstado() != null) ? articulo.getEstado() : "";

            boolean coincideTexto = tituloArticulo.contains(busquedaSegura);
            boolean coincideCategoria = categoriaSegura.equalsIgnoreCase("Todos") ||
                    tipoArticulo.trim().equalsIgnoreCase(categoriaSegura.trim());
            boolean coincideEstado = estadoSeguro.equalsIgnoreCase("Todos") ||
                    estadoArticulo.trim().equalsIgnoreCase(estadoSeguro.trim());
            boolean coincideEstrellas = articulo.getValoracion() >= estrellasMinimas;

            if (coincideTexto && coincideCategoria && coincideEstado && coincideEstrellas) {
                listaFiltrada.add(articulo);
            }
        }

        this.listaArticulos = listaFiltrada;
        notifyDataSetChanged();
    }

    class ArticuloHolder extends RecyclerView.ViewHolder {
        private TextView txtTitulo;
        private TextView txtAutor;
        private TextView txtEstado;
        private ImageView imgCaratula;
        private RatingBar rbValoracion;
        private TextView txtDescripcionBreve;

        public ArticuloHolder(View itemView) {
            super(itemView);
            txtTitulo = itemView.findViewById(R.id.txtTitulo);
            txtAutor = itemView.findViewById(R.id.txtAutor);
            txtEstado = itemView.findViewById(R.id.txtEstado);
            imgCaratula = itemView.findViewById(R.id.imgCaratula);
            rbValoracion = itemView.findViewById(R.id.rbValoracionLista);
            txtDescripcionBreve = itemView.findViewById(R.id.txtDescripcionBreve);
        }
    }
}