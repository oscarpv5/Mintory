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

// Adaptador principal para mostrar la colección de artículos guardados en la base de datos
public class AdaptadorArticulo extends RecyclerView.Adapter<AdaptadorArticulo.ArticuloViewHolder> {

    private List<Articulo> listaArticulos = new ArrayList<>();
    private List<Articulo> listaCompleta = new ArrayList<>();
    private EscuchadorClicArticulo escuchador;

    // Interfaz para manejar los clics en los elementos de la lista
    public interface EscuchadorClicArticulo {
        void alHacerClic(Articulo articulo);
    }

    public void establecerEscuchadorClic(EscuchadorClicArticulo escuchador) {
        this.escuchador = escuchador;
    }

    @NonNull
    @Override
    public ArticuloViewHolder onCreateViewHolder(@NonNull ViewGroup padre, int tipoVista) {
        // Infla el diseño XML de cada elemento de la lista
        View vistaItem = LayoutInflater.from(padre.getContext())
                .inflate(R.layout.item_articulo, padre, false);
        return new ArticuloViewHolder(vistaItem);
    }

    @Override
    public void onBindViewHolder(@NonNull ArticuloViewHolder contenedor, int posicion) {
        Articulo articuloActual = listaArticulos.get(posicion);

        // Rellena las vistas con los datos correspondientes al artículo
        contenedor.txtTitulo.setText(articuloActual.getTitulo());
        contenedor.txtAutor.setText(articuloActual.getAutorODesarrolladora());
        contenedor.txtEstado.setText(articuloActual.getEstado());
        contenedor.rbValoracion.setRating(articuloActual.getValoracion());

        String descripcion = articuloActual.getDescripcion();
        if (descripcion != null && !descripcion.trim().isEmpty()) {
            contenedor.txtDescripcionBreve.setText(descripcion);
        } else {
            contenedor.txtDescripcionBreve.setText("Sin descripción disponible.");
        }

        // Carga la carátula desde la URL usando la librería Glide
        Glide.with(contenedor.itemView.getContext())
                .load(articuloActual.getCaratulaUrl())
                .placeholder(android.R.drawable.ic_menu_gallery)
                .into(contenedor.imgCaratula);

        contenedor.itemView.setOnClickListener(vista -> {
            int posicionActual = contenedor.getAdapterPosition();
            if (escuchador != null && posicionActual != RecyclerView.NO_POSITION) {
                escuchador.alHacerClic(listaArticulos.get(posicionActual));
            }
        });
    }

    @Override
    public int getItemCount() {
        return listaArticulos.size();
    }

    public Articulo obtenerArticuloEn(int posicion) {
        return listaArticulos.get(posicion);
    }

    // Actualiza la lista completa de artículos al recibir nuevos datos del ViewModel
    public void establecerArticulos(List<Articulo> articulos) {
        this.listaCompleta = new ArrayList<>(articulos);
        this.listaArticulos = new ArrayList<>(articulos);
        notifyDataSetChanged();
    }

    // Filtra la lista en base a la búsqueda, categoría, estado y valoración mínima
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

    // Clase que enlaza las vistas del layout para reutilizarlas y optimizar memoria
    class ArticuloViewHolder extends RecyclerView.ViewHolder {
        private TextView txtTitulo;
        private TextView txtAutor;
        private TextView txtEstado;
        private ImageView imgCaratula;
        private RatingBar rbValoracion;
        private TextView txtDescripcionBreve;

        public ArticuloViewHolder(View vistaItem) {
            super(vistaItem);
            txtTitulo = vistaItem.findViewById(R.id.txtTitulo);
            txtAutor = vistaItem.findViewById(R.id.txtAutor);
            txtEstado = vistaItem.findViewById(R.id.txtEstado);
            imgCaratula = vistaItem.findViewById(R.id.imgCaratula);
            rbValoracion = vistaItem.findViewById(R.id.rbValoracionLista);
            txtDescripcionBreve = vistaItem.findViewById(R.id.txtDescripcionBreve);
        }
    }
}