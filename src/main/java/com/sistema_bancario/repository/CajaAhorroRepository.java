package com.sistema_bancario.repository;

import com.sistema_bancario.model.CajaAhorro;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CajaAhorroRepository
        extends JpaRepository<CajaAhorro, UUID> {
}