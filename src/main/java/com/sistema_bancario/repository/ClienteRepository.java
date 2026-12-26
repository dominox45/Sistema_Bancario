package com.sistema_bancario.repository;

import com.sistema_bancario.model.Cliente;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ClienteRepository
        extends JpaRepository<Cliente, UUID> {

    Optional<Cliente> findByCuil(String cuil);
}