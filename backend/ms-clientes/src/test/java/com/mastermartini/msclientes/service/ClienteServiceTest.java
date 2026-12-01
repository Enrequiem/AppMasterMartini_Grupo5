package com.mastermartini.msclientes.service;

import com.mastermartini.msclientes.model.Cliente;
import com.mastermartini.msclientes.repository.ClienteRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ClienteServiceTest {

    private ClienteRepository repository;
    private ClienteService service;

    @BeforeEach
    void setUp() {
        repository = mock(ClienteRepository.class);
        service = new ClienteService(repository);
    }

    private Cliente clienteDePrueba(String correo) {
        return new Cliente(null, "Pastelería Las Rosas", "Ana Pérez", "76123456-0", correo,
                "+56911112222", "Av. Siempre Viva 123, Santiago", "Pastelería", "1 a 5 trabajadores",
                "Chocolatería,Heladería", true, false, null);
    }

    @Test
    void registrar_clienteNuevo_guardaElCorreoEnMinusculas() {
        when(repository.findByCorreoIgnoreCase("ana@pasteleria.cl")).thenReturn(Optional.empty());
        when(repository.save(any(Cliente.class))).thenAnswer(inv -> inv.getArgument(0));

        Cliente guardado = service.registrar(clienteDePrueba("  Ana@Pasteleria.CL "));

        assertEquals("ana@pasteleria.cl", guardado.getCorreo());
        assertNull(guardado.getId());
    }

    @Test
    void registrar_correoExistente_actualizaElMismoRegistro() {
        Cliente existente = clienteDePrueba("ana@pasteleria.cl");
        existente.setId(7L);
        existente.setFechaRegistro("2026-01-10");
        when(repository.findByCorreoIgnoreCase("ana@pasteleria.cl")).thenReturn(Optional.of(existente));
        when(repository.save(any(Cliente.class))).thenAnswer(inv -> inv.getArgument(0));

        Cliente guardado = service.registrar(clienteDePrueba("ana@pasteleria.cl"));

        assertEquals(7L, guardado.getId());
        assertEquals("2026-01-10", guardado.getFechaRegistro());
    }

    @Test
    void listar_porInteres_usaLaConsultaDeIntereses() {
        when(repository.findByInteresesContainingIgnoreCase("Heladería"))
                .thenReturn(List.of(clienteDePrueba("ana@pasteleria.cl")));

        List<Cliente> resultado = service.listar(null, "Heladería", null);

        assertEquals(1, resultado.size());
        verify(repository, never()).findAll();
    }

    @Test
    void eliminar_clienteQueNoExiste_devuelveFalse() {
        when(repository.existsById(99L)).thenReturn(false);

        assertFalse(service.eliminar(99L));
        verify(repository, never()).deleteById(99L);
    }

    @Test
    void antesDeGuardar_completaFechaYValoresPorDefecto() {
        Cliente cliente = clienteDePrueba("ana@pasteleria.cl");
        cliente.setAceptaInvitaciones(null);
        cliente.setEsCuentaPro(null);

        cliente.antesDeGuardar();

        assertTrue(cliente.getFechaRegistro() != null);
        assertFalse(cliente.getAceptaInvitaciones());
        assertFalse(cliente.getEsCuentaPro());
    }
}
