package com.example.net.data.repository;

import com.example.net.domain.model.Producto;
import com.example.net.domain.repository.ProductRepository;
import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ProductRepositoryImpl implements ProductRepository {
    
    private static final String COLLECTION_NAME = "productos";
    private final CollectionReference productosCollection;
    private ListenerRegistration listenerRegistration;
    
    public ProductRepositoryImpl() {
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        this.productosCollection = db.collection(COLLECTION_NAME);
    }
    
    @Override
    public Task<String> agregarProducto(Producto producto) {
        Map<String, Object> productoMap = productoToMap(producto);
        return productosCollection.add(productoMap)
                .continueWith(task -> {
                    if (task.isSuccessful()) {
                        return task.getResult().getId();
                    } else {
                        throw task.getException();
                    }
                });
    }
    
    @Override
    public Task<List<Producto>> obtenerTodosLosProductos() {
        return productosCollection.get()
                .continueWith(task -> {
                    if (task.isSuccessful()) {
                        List<Producto> productos = new ArrayList<>();
                        QuerySnapshot snapshot = task.getResult();
                        for (QueryDocumentSnapshot doc : snapshot) {
                            Producto producto = mapToProducto(doc.getId(), doc.getData());
                            productos.add(producto);
                        }
                        return productos;
                    } else {
                        throw task.getException();
                    }
                });
    }
    
    @Override
    public Task<Producto> obtenerProductoPorId(String id) {
        return productosCollection.document(id).get()
                .continueWith(task -> {
                    if (task.isSuccessful() && task.getResult().exists()) {
                        return mapToProducto(id, task.getResult().getData());
                    }
                    return null;
                });
    }
    
    @Override
    public Task<Void> actualizarProducto(Producto producto) {
        if (producto.getId() == null) {
            throw new IllegalArgumentException("El producto debe tener un ID para actualizar");
        }
        Map<String, Object> productoMap = productoToMap(producto);
        return productosCollection.document(producto.getId()).set(productoMap);
    }
    
    @Override
    public Task<Void> eliminarProducto(String id) {
        return productosCollection.document(id).delete();
    }
    
    @Override
    public Task<List<Producto>> buscarProductosPorNombre(String nombre) {
        return productosCollection
                .whereGreaterThanOrEqualTo("nombre", nombre)
                .whereLessThanOrEqualTo("nombre", nombre + "\uf8ff")
                .get()
                .continueWith(task -> {
                    if (task.isSuccessful()) {
                        List<Producto> productos = new ArrayList<>();
                        QuerySnapshot snapshot = task.getResult();
                        for (QueryDocumentSnapshot doc : snapshot) {
                            Producto producto = mapToProducto(doc.getId(), doc.getData());
                            if (producto.getNombre().toLowerCase().contains(nombre.toLowerCase())) {
                                productos.add(producto);
                            }
                        }
                        return productos;
                    } else {
                        throw task.getException();
                    }
                });
    }
    
    @Override
    public Task<List<Producto>> buscarProductosPorCategoria(Producto.Categoria categoria) {
        return productosCollection
                .whereEqualTo("categoria", categoria.name())
                .get()
                .continueWith(task -> {
                    if (task.isSuccessful()) {
                        List<Producto> productos = new ArrayList<>();
                        QuerySnapshot snapshot = task.getResult();
                        for (QueryDocumentSnapshot doc : snapshot) {
                            Producto producto = mapToProducto(doc.getId(), doc.getData());
                            productos.add(producto);
                        }
                        return productos;
                    } else {
                        throw task.getException();
                    }
                });
    }
    

    public void detenerEscucha() {
        if (listenerRegistration != null) {
            listenerRegistration.remove();
            listenerRegistration = null;
        }
    }
    
    private Map<String, Object> productoToMap(Producto producto) {
        Map<String, Object> map = new HashMap<>();
        map.put("nombre", producto.getNombre());
        map.put("categoria", producto.getCategoria().name());
        map.put("cantidad", producto.getCantidad());
        return map;
    }
    
    private Producto mapToProducto(String id, Map<String, Object> map) {
        String nombre = (String) map.get("nombre");
        String categoriaStr = (String) map.get("categoria");
        Long cantidadLong = (Long) map.get("cantidad");
        
        Producto.Categoria categoria = Producto.Categoria.fromString(categoriaStr);
        int cantidad = cantidadLong != null ? cantidadLong.intValue() : 0;
        
        return new Producto(id, nombre, categoria, cantidad);
    }
}

