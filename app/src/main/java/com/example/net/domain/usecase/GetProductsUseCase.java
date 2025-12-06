package com.example.net.domain.usecase;

import com.example.net.domain.model.Producto;
import com.example.net.domain.repository.ProductRepository;
import com.google.android.gms.tasks.Task;

import java.util.List;

public class GetProductsUseCase {
    
    private final ProductRepository repository;
    
    public GetProductsUseCase(ProductRepository repository) {
        this.repository = repository;
    }
    
    public Task<List<Producto>> execute() {
        return repository.obtenerTodosLosProductos();
    }
}

