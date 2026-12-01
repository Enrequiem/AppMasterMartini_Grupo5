package com.mastermartini.msclientes.service;

import com.mastermartini.msclientes.model.Cliente;
import com.mastermartini.msclientes.repository.ClienteRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ClienteService {

    private final ClienteRepository clienteRepository;

    public ClienteService(ClienteRepository clienteRepository) {
        this.clienteRepository = clienteRepository;
    }

    public List<Cliente> listar(String tipoNegocio, String interes, Boolean soloInvitaciones) {
        if (tipoNegocio != null && !tipoNegocio.isBlank()) {
            return clienteRepository.findByTipoNegocioIgnoreCase(tipoNegocio);
        }
        if (interes != null && !interes.isBlank()) {
            return clienteRepository.findByInteresesContainingIgnoreCase(interes);
        }
        if (Boolean.TRUE.equals(soloInvitaciones)) {
            return clienteRepository.findByAceptaInvitacionesTrue();
        }
        return clienteRepository.findAll();
    }

    public Optional<Cliente> buscarPorId(Long id) {
        return clienteRepository.findById(id);
    }

    public Optional<Cliente> buscarPorCorreo(String correo) {
        return clienteRepository.findByCorreoIgnoreCase(correo.trim());
    }

    public boolean existeCorreo(String correo) {
        return clienteRepository.findByCorreoIgnoreCase(correo.trim()).isPresent();
    }

    public Cliente registrar(Cliente cliente) {
        cliente.setCorreo(cliente.getCorreo().trim().toLowerCase());
        Optional<Cliente> existente = clienteRepository.findByCorreoIgnoreCase(cliente.getCorreo());
        if (existente.isPresent()) {
            cliente.setId(existente.get().getId());
            cliente.setFechaRegistro(existente.get().getFechaRegistro());
        } else {
            cliente.setId(null);
        }
        return clienteRepository.save(cliente);
    }

    public Optional<Cliente> actualizar(Long id, Cliente datos) {
        return clienteRepository.findById(id).map(cliente -> {
            cliente.setNombreNegocio(datos.getNombreNegocio());
            cliente.setNombreContacto(datos.getNombreContacto());
            cliente.setRutEmpresa(datos.getRutEmpresa());
            cliente.setTelefono(datos.getTelefono());
            cliente.setDireccion(datos.getDireccion());
            cliente.setTipoNegocio(datos.getTipoNegocio());
            cliente.setTamanoNegocio(datos.getTamanoNegocio());
            cliente.setIntereses(datos.getIntereses());
            cliente.setAceptaInvitaciones(datos.getAceptaInvitaciones());
            cliente.setEsCuentaPro(datos.getEsCuentaPro());
            return clienteRepository.save(cliente);
        });
    }

    public boolean eliminar(Long id) {
        if (!clienteRepository.existsById(id)) {
            return false;
        }
        clienteRepository.deleteById(id);
        return true;
    }
}
