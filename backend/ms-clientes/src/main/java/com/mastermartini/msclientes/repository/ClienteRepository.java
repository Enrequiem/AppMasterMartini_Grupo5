package com.mastermartini.msclientes.repository;

import com.mastermartini.msclientes.model.Cliente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ClienteRepository extends JpaRepository<Cliente, Long> {

    Optional<Cliente> findByCorreoIgnoreCase(String correo);

    List<Cliente> findByTipoNegocioIgnoreCase(String tipoNegocio);

    List<Cliente> findByInteresesContainingIgnoreCase(String interes);

    List<Cliente> findByAceptaInvitacionesTrue();
}
