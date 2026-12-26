package com.sistema_bancario.repository;

import com.sistema_bancario.model.Cuenta;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CuentaRepository
        extends JpaRepository<Cuenta, UUID> {

    Optional<Cuenta> findByCbu(String cbu);

    Optional<Cuenta> findByAlias(String alias);

    List<Cuenta> findDistinctByTitulares_Cuil(String cuil);
}