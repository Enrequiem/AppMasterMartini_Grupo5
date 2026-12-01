package com.mastermartini.msproductos.service;

import com.mastermartini.msproductos.model.Producto;
import com.mastermartini.msproductos.repository.ProductoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ProductoServiceTest {

    private ProductoRepository repository;
    private ProductoService service;

    @BeforeEach
    void setUp() {
        repository = mock(ProductoRepository.class);
        service = new ProductoService(repository);
    }

    @Test
    void listarTodos_devuelveLosProductosDelRepositorio() {
        Producto p1 = new Producto(1L, "Cobertura", "Chocolatería", "desc", "5 kg", 1000, 5);
        Producto p2 = new Producto(2L, "Margarina", "Bollería y Masas", "desc", "10 kg", 2000, 3);
        when(repository.findAll()).thenReturn(List.of(p1, p2));

        List<Producto> resultado = service.listarTodos();

        assertEquals(2, resultado.size());
        assertEquals("Cobertura", resultado.get(0).getNombre());
    }

    @Test
    void actualizar_cuandoNoExiste_devuelveVacio() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        Optional<Producto> resultado = service.actualizar(99L, new Producto());

        assertTrue(resultado.isEmpty());
    }

    @Test
    void eliminar_cuandoNoExiste_noBorraNada() {
        when(repository.existsById(99L)).thenReturn(false);

        boolean eliminado = service.eliminar(99L);

        assertFalse(eliminado);
        verify(repository, never()).deleteById(99L);
    }
}
