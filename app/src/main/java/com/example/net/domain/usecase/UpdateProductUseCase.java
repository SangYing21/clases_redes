package com.example.net.domain.usecase;

import com.example.net.domain.model.Producto;
import com.example.net.domain.repository.ProductRepository;
import com.google.android.gms.tasks.Task;

public class UpdateProductUseCase {
    
    private final ProductRepository repository;
    
    public UpdateProductUseCase(ProductRepository repository) {
        this.repository = repository;
    }
    
    public Task<Void> execute(Producto producto) {
        if (producto.getId() == null) {
            throw new IllegalArgumentException("El producto debe tener un ID para actualizar");
        }
        if (!producto.esValido()) {
            throw new IllegalArgumentException("El producto no es válido");
        }
        return repository.actualizarProducto(producto);
    }
}

