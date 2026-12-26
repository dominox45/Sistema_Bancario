package com.sistema_bancario;

import com.sistema_bancario.model.Cliente;
import com.sistema_bancario.model.Direccion;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;


@SpringBootTest
@Transactional
class AuditoriaJpaTest {

    @PersistenceContext
    private EntityManager entityManager;

    @Test
    void registraCreacionYModificacion()
            throws InterruptedException {

        Direccion direccion = new Direccion(
                "Belgrano",
                "123",
                null,
                null,
                "San Salvador de Jujuy",
                "Jujuy",
                "4600",
                "Argentina"
        );

        Cliente cliente = new Cliente(
                "Ana Perez",
                "27123456789",
                "ana@example.com",
                "3880000001",
                direccion
        );

        entityManager.persist(cliente);
        entityManager.flush();

        UUID id = cliente.getId();

        assertNotNull(id);
        assertNotNull(cliente.getCreadoEn());
        assertNotNull(cliente.getModificadoEn());
        assertNotNull(cliente.getVersion());

        entityManager.clear();

        Cliente guardado = entityManager.find(
                Cliente.class,
                id
        );

        assertNotNull(guardado);

        Instant creadoOriginal = guardado.getCreadoEn();
        Instant modificadoOriginal = guardado.getModificadoEn();
        Long versionOriginal = guardado.getVersion();

        Thread.sleep(1100);

        guardado.cambiarEmail("ana.nueva@example.com");

        entityManager.flush();
        entityManager.clear();

        Cliente actualizado = entityManager.find(
                Cliente.class,
                id
        );

        assertNotNull(actualizado);

        assertEquals(
                "ana.nueva@example.com",
                actualizado.getEmail()
        );

        assertEquals(
                creadoOriginal,
                actualizado.getCreadoEn()
        );

        assertTrue(
                actualizado.getModificadoEn()
                        .isAfter(modificadoOriginal)
        );

        assertTrue(
                actualizado.getVersion() > versionOriginal
        );
    }
}