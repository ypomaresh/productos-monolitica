package com.mitocode.devops.productos.service;

import com.mitocode.devops.productos.model.Producto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class ProductoServiceTest {

    private ProductoService service;

    @BeforeEach
    void setUp() {
        service = new ProductoService();
    }

    @Test
    void debeListarProductosIniciales() {
        List<Producto> productos = service.listarTodos();
        assertEquals(2, productos.size());
    }

    @Test
    void debeCrearYBuscarProductoPorId() {
        Producto creado = service.crear(
                new Producto(null, "Monitor 4K", "Tecnología", new BigDecimal("450.00"), 5)
        );
        assertNotNull(creado.getId());

        Optional<Producto> encontrado = service.buscarPorId(creado.getId());
        assertTrue(encontrado.isPresent());
        assertEquals("Monitor 4K", encontrado.get().getNombre());
    }

    @Test
    void debeLanzarExcepcionSiNombreEsInvalido() {
        Producto invalido = new Producto(null, " ", "Otros", BigDecimal.TEN, 1);
        assertThrows(IllegalArgumentException.class, () -> service.crear(invalido));
    }

    @Test
    void debeLanzarExcepcionSiPrecioEsNegativo() {
        Producto invalido = new Producto(null, "Mouse", "Accesorios", new BigDecimal("-1.00"), 1);
        assertThrows(IllegalArgumentException.class, () -> service.crear(invalido));
    }

    @Test
    void debeEliminarProductoExistente() {
        Producto creado = service.crear(
                new Producto(null, "Webcam", "Accesorios", new BigDecimal("60.00"), 3)
        );
        assertTrue(service.eliminar(creado.getId()));
        assertFalse(service.buscarPorId(creado.getId()).isPresent());
    }
}
