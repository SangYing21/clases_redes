package com.example.net.domain.model;

import java.util.Objects;

public class Producto {
    
    private String id;
    private String nombre;
    private Categoria categoria;
    private int cantidad;

    public enum Categoria {
        ROUTER("Router"),
        SWITCH("Switch"),
        SERVIDOR("Servidor");


        private final String displayName;

        Categoria(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }

        public static Categoria fromString(String value) {
            for (Categoria cat : Categoria.values()) {
                if (cat.name().equalsIgnoreCase(value) || cat.displayName.equalsIgnoreCase(value)) {
                    return cat;
                }
            }
            return ROUTER;
        }
    }

    public Producto(String nombre, Categoria categoria, int cantidad) {
        this.setNombre(nombre);
        this.setCategoria(categoria);
        this.setCantidad(cantidad);
    }

    public Producto(String id, String nombre, Categoria categoria, int cantidad) {
        this.id = id;
        this.setNombre(nombre);
        this.setCategoria(categoria);
        this.setCantidad(cantidad);
    }

    public String getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public Categoria getCategoria() {
        return categoria;
    }

    public int getCantidad() {
        return cantidad;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre no puede estar vacío");
        }
        this.nombre = nombre.trim();
    }

    public void setCategoria(Categoria categoria) {
        if (categoria == null) {
            throw new IllegalArgumentException("La categoría no puede ser nula");
        }
        this.categoria = categoria;
    }

    public void setCantidad(int cantidad) {
        if (cantidad < 0) {
            throw new IllegalArgumentException("La cantidad no puede ser negativa");
        }
        this.cantidad = cantidad;
    }

    public void setId(String id) {
        this.id = id;
    }

    public boolean estaDisponible() {
        return cantidad > 0;
    }

    public boolean necesitaReposicion() {
        return cantidad < 5;
    }

    public void incrementarCantidad(int cantidad) {
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad a incrementar debe ser positiva");
        }
        this.cantidad += cantidad;
    }

    public void decrementarCantidad(int cantidad) {
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad a decrementar debe ser positiva");
        }
        if (this.cantidad - cantidad < 0) {
            throw new IllegalStateException("No se puede decrementar más de la cantidad disponible");
        }
        this.cantidad -= cantidad;
    }

    public boolean esValido() {
        return nombre != null && !nombre.trim().isEmpty() &&
               categoria != null &&
               cantidad >= 0;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Producto producto = (Producto) o;
        return Objects.equals(id, producto.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Producto{" +
                "id='" + id + '\'' +
                ", nombre='" + nombre + '\'' +
                ", categoria=" + categoria +
                ", cantidad=" + cantidad +
                '}';
    }
}
