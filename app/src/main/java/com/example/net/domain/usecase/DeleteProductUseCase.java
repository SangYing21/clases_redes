package com.example.net.domain.usecase;

import com.example.net.domain.repository.ProductRepository;
import com.google.android.gms.tasks.Task;

public class DeleteProductUseCase {
    
    private final ProductRepository repository;
    
    public DeleteProductUseCase(ProductRepository repository) {
        this.repository = repository;
    }
    
    public Task<Void> execute(String productId) {
        if (productId == null || productId.trim().isEmpty()) {
            throw new IllegalArgumentException("El ID del producto no puede estar vacío");
        }
        return repository.eliminarProducto(productId);
    }
}

