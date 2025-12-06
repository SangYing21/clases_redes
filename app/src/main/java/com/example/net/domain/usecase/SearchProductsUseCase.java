package com.example.net.domain.usecase;

import com.example.net.domain.model.Producto;
import com.example.net.domain.repository.ProductRepository;
import com.google.android.gms.tasks.Task;

import java.util.List;

public class SearchProductsUseCase {
    
    private final ProductRepository repository;
    
    public SearchProductsUseCase(ProductRepository repository) {
        this.repository = repository;
    }
    
    public Task<List<Producto>> execute(String query) {
        if (query == null || query.trim().isEmpty()) {
            return repository.obtenerTodosLosProductos();
        }
        return repository.buscarProductosPorNombre(query.trim());
    }
}

