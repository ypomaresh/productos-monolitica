package com.mitocode.devops.productos.service;

import com.mitocode.devops.productos.model.Producto;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

public class ProductoService {

    private final Map<Long, Producto> storage = new ConcurrentHashMap<>();
    private final AtomicLong sequence = new AtomicLong(0);

    public ProductoService() {
        crear(new Producto(null, "Laptop Pro", "Tecnología", new BigDecimal("1250.00"), 10));
        crear(new Producto(null, "Teclado Mecánico", "Accesorios", new BigDecimal("89.90"), 25));
    }

    public List<Producto> listarTodos() {
        return new ArrayList<>(storage.values());
    }

    public Optional<Producto> buscarPorId(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(storage.get(id));
    }

    public Producto crear(Producto producto) {
        if (producto == null || producto.getNombre() == null || producto.getNombre().isBlank()) {
            throw new IllegalArgumentException("El nombre del producto es obligatorio");
        }
        if (producto.getPrecio() == null || producto.getPrecio().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("El precio no puede ser negativo");
        }
        if (producto.getStock() < 0) {
            throw new IllegalArgumentException("El stock no puede ser negativo");
        }
        long id = sequence.incrementAndGet();
        producto.setId(id);
        storage.put(id, producto);
        return producto;
    }

    public boolean eliminar(Long id) {
        if (id == null) {
            return false;
        }
        return storage.remove(id) != null;
    }
}
