package com.example.net.ui.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.example.net.R;
import com.example.net.domain.model.Producto;

import java.util.ArrayList;
import java.util.List;

public class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.ProductViewHolder> {
    
    private List<Producto> productos;
    private List<Producto> productosFiltrados;
    private OnProductClickListener listener;
    
    public interface OnProductClickListener {
        void onEditClick(Producto producto);
        void onDeleteClick(Producto producto);
    }
    
    public ProductAdapter(OnProductClickListener listener) {
        this.productos = new ArrayList<>();
        this.productosFiltrados = new ArrayList<>();
        this.listener = listener;
    }
    
    @NonNull
    @Override
    public ProductViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_producto, parent, false);
        return new ProductViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(@NonNull ProductViewHolder holder, int position) {
        Producto producto = productosFiltrados.get(position);
        holder.bind(producto);
    }
    
    @Override
    public int getItemCount() {
        return productosFiltrados.size();
    }
    
    public void setProductos(List<Producto> productos) {
        this.productos = productos != null ? productos : new ArrayList<>();
        this.productosFiltrados = new ArrayList<>(this.productos);
        notifyDataSetChanged();
    }
    
    public void filtrar(String query) {
        productosFiltrados.clear();
        if (query == null || query.trim().isEmpty()) {
            productosFiltrados.addAll(productos);
        } else {
            String lowerQuery = query.toLowerCase();
            for (Producto producto : productos) {
                if (producto.getNombre().toLowerCase().contains(lowerQuery) ||
                    producto.getCategoria().getDisplayName().toLowerCase().contains(lowerQuery)) {
                    productosFiltrados.add(producto);
                }
            }
        }
        notifyDataSetChanged();
    }
    
    class ProductViewHolder extends RecyclerView.ViewHolder {
        private CardView cardView;
        private ImageView imageViewFoto;
        private TextView textViewNombre;
        private TextView textViewCategoria;
        private TextView textViewCantidad;
        private ImageView imageViewEdit;
        private ImageView imageViewDelete;
        
        public ProductViewHolder(@NonNull View itemView) {
            super(itemView);
            cardView = itemView.findViewById(R.id.cardView);
            imageViewFoto = itemView.findViewById(R.id.imageViewFoto);
            textViewNombre = itemView.findViewById(R.id.textViewNombre);
            textViewCategoria = itemView.findViewById(R.id.textViewCategoria);
            textViewCantidad = itemView.findViewById(R.id.textViewCantidad);
            imageViewEdit = itemView.findViewById(R.id.imageViewEdit);
            imageViewDelete = itemView.findViewById(R.id.imageViewDelete);
        }
        
        public void bind(Producto producto) {
            textViewNombre.setText(producto.getNombre());
            textViewCategoria.setText(producto.getCategoria().getDisplayName());
            textViewCantidad.setText(String.valueOf(producto.getCantidad()));
            
            imageViewFoto.setImageResource(R.drawable.ic_launcher_foreground);
            
            if (producto.estaDisponible()) {
                if (producto.necesitaReposicion()) {
                    cardView.setCardBackgroundColor(
                            itemView.getContext().getColor(android.R.color.holo_orange_light));
                } else {
                    cardView.setCardBackgroundColor(
                            itemView.getContext().getColor(android.R.color.white));
                }
            } else {
                cardView.setCardBackgroundColor(
                        itemView.getContext().getColor(android.R.color.holo_red_light));
            }
            
            imageViewEdit.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onEditClick(producto);
                }
            });
            
            imageViewDelete.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onDeleteClick(producto);
                }
            });
        }
    }
}

