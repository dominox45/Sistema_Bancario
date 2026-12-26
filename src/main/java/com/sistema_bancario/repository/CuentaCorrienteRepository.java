package com.sistema_bancario.repository;

import com.sistema_bancario.model.CuentaCorriente;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CuentaCorrienteRepository
        extends JpaRepository<CuentaCorriente, UUID> {
}