package com.example.net.domain.repository;

import com.example.net.domain.model.Producto;
import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.ListenerRegistration;

import java.util.List;

public interface ProductRepository {
    
    Task<String> agregarProducto(Producto producto);
    
    Task<List<Producto>> obtenerTodosLosProductos();
    
    Task<Producto> obtenerProductoPorId(String id);
    
    Task<Void> actualizarProducto(Producto producto);
    
    Task<Void> eliminarProducto(String id);
    
    Task<List<Producto>> buscarProductosPorNombre(String nombre);
    
    Task<List<Producto>> buscarProductosPorCategoria(Producto.Categoria categoria);
    

    interface OnProductsChangeListener {
        void onProductsChanged(List<Producto> productos);
        void onError(Exception e);
    }
}

