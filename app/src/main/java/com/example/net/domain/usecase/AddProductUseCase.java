package com.example.net.domain.usecase;

import com.example.net.domain.model.Producto;
import com.example.net.domain.repository.ProductRepository;
import com.google.android.gms.tasks.Task;

public class AddProductUseCase {
    
    private final ProductRepository repository;
    
    public AddProductUseCase(ProductRepository repository) {
        this.repository = repository;
    }
    
    public Task<String> execute(Producto producto) {
        if (!producto.esValido()) {
            throw new IllegalArgumentException("El producto no es válido");
        }
        return repository.agregarProducto(producto);
    }
}

