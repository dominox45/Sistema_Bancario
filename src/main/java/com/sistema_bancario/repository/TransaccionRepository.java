package com.sistema_bancario.repository;

import com.sistema_bancario.model.Transaccion;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TransaccionRepository
        extends JpaRepository<Transaccion, UUID> {

    List<Transaccion> findByCuenta_IdOrderByFechaHoraDesc(
            UUID cuentaId
    );
}