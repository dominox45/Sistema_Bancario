package com.sistema_bancario;

import com.sistema_bancario.enums.EstadoTransaccion;
import com.sistema_bancario.enums.TipoTransaccion;

import com.sistema_bancario.model.CajaAhorro;
import com.sistema_bancario.model.Cliente;
import com.sistema_bancario.model.CuentaCorriente;
import com.sistema_bancario.model.Direccion;
import com.sistema_bancario.model.Transaccion;

import com.sistema_bancario.repository.CajaAhorroRepository;
import com.sistema_bancario.repository.ClienteRepository;
import com.sistema_bancario.repository.CuentaCorrienteRepository;
import com.sistema_bancario.repository.CuentaRepository;
import com.sistema_bancario.repository.TransaccionRepository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest
@Transactional
class RepositorioJpaTest {

    @Autowired
    private ClienteRepository clientes;

    @Autowired
    private CuentaRepository cuentas;

    @Autowired
    private CajaAhorroRepository cajas;

    @Autowired
    private CuentaCorrienteRepository corrientes;

    @Autowired
    private TransaccionRepository transacciones;

    @PersistenceContext
    private EntityManager em;

    private Cliente crearCliente(String nombre, String cuil) {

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

        return new Cliente(
                nombre,
                cuil,
                "prueba@example.com",
                "3880000001",
                direccion
        );
    }


    @Test
    void buscaClientePorCuil() {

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

        clientes.saveAndFlush(cliente);

        em.clear();

        Cliente encontrado = clientes
                .findByCuil("27123456789")
                .orElseThrow();

        assertEquals(
                "Ana Perez",
                encontrado.getNombreRazonSocial()
        );

        assertNotNull(encontrado.getId());
        assertNotNull(encontrado.getCreadoEn());
    }

    @Test
    void guardaCajaDeAhorroConCotitulares() {

        Cliente titular = crearCliente(
                "Ana Perez",
                "20987654321"
        );

        Cliente cotitular = crearCliente(
                "Juan Gomez",
                "30987654320"
        );

        clientes.save(titular);
        clientes.save(cotitular);

        CajaAhorro caja = new CajaAhorro(
                "0000000000000000000001",
                "test.caja.ahorro",
                new BigDecimal("1000.00"),
                titular,
                new BigDecimal("0.05"),
                4
        );

        caja.agregarTitular(cotitular);

        cajas.saveAndFlush(caja);

        var idCuenta = caja.getId();

        em.clear();

        var recuperada = cajas
                .findById(idCuenta)
                .orElseThrow();

        Set<Cliente> titulares = recuperada.getTitulares();

        assertEquals(2, titulares.size());

        assertEquals(
                Set.of("20987654321", "30987654320"),
                titulares.stream()
                        .map(Cliente::getCuil)
                        .collect(java.util.stream.Collectors.toSet())
        );

        assertEquals(
                "0000000000000000000001",
                recuperada.getCbu()
        );

        assertNotNull(recuperada.getCreadoEn());

        var porCbu = cuentas
                .findByCbu("0000000000000000000001")
                .orElseThrow();

        assertEquals(
                idCuenta,
                porCbu.getId()
        );

        var porAlias = cuentas
                .findByAlias("test.caja.ahorro")
                .orElseThrow();

        assertEquals(
                idCuenta,
                porAlias.getId()
        );

        var cuentasDeJuan = cuentas
                .findDistinctByTitulares_Cuil("30987654320");

        assertEquals(
                1,
                cuentasDeJuan.size()
        );

        assertEquals(
                idCuenta,
                cuentasDeJuan.get(0).getId()
        );
    }

    @Test
    void guardaCuentaCorriente() {

        Cliente titular = crearCliente(
                "Maria Lopez",
                "20987654322"
        );

        clientes.save(titular);

        CuentaCorriente cuenta = new CuentaCorriente(
                "0000000000000000000002",
                "test.cuenta.corriente",
                new BigDecimal("5000.00"),
                titular,
                new BigDecimal("1500.00"),
                new BigDecimal("100.00")
        );

        corrientes.saveAndFlush(cuenta);

        var idCuenta = cuenta.getId();

        em.clear();

        var recuperada = corrientes
                .findById(idCuenta)
                .orElseThrow();

        assertEquals(
                new BigDecimal("1500.00"),
                recuperada.getDescubiertoAutorizado()
        );

        assertEquals(
                new BigDecimal("100.00"),
                recuperada.getComisionMantenimientoMensual()
        );

        assertEquals(
                1,
                recuperada.getTitulares().size()
        );

        var desdeRepositorioGeneral = cuentas
                .findById(idCuenta)
                .orElseThrow();

        assertInstanceOf(
                CuentaCorriente.class,
                desdeRepositorioGeneral
        );
    }

    @Test
    void buscaMovimientosPorCuentaEnOrdenDescendente() {

        Cliente titular = crearCliente(
                "Lucas Gomez",
                "20987654323"
        );

        clientes.save(titular);

        CajaAhorro caja = new CajaAhorro(
                "0000000000000000000003",
                "test.movimientos",
                new BigDecimal("1000.00"),
                titular,
                new BigDecimal("0.05"),
                4
        );

        cajas.saveAndFlush(caja);

        Instant fechaAnterior = Instant.parse(
                "2026-12-20T10:00:00Z"
        );

        Instant fechaPosterior = Instant.parse(
                "2026-12-20T11:00:00Z"
        );

        Transaccion deposito = new Transaccion(
                caja,
                new BigDecimal("200.00"),
                TipoTransaccion.DEPOSITO,
                EstadoTransaccion.COMPLETADA,
                fechaAnterior
        );

        Transaccion extraccion = new Transaccion(
                caja,
                new BigDecimal("50.00"),
                TipoTransaccion.EXTRACCION,
                EstadoTransaccion.COMPLETADA,
                fechaPosterior
        );

        transacciones.save(deposito);
        transacciones.save(extraccion);

        em.flush();

        var idCuenta = caja.getId();

        em.clear();

        List<Transaccion> movimientos = transacciones
                .findByCuenta_IdOrderByFechaHoraDesc(idCuenta);

        assertEquals(
                2,
                movimientos.size()
        );

        assertEquals(
                TipoTransaccion.EXTRACCION,
                movimientos.get(0).getTipo()
        );

        assertEquals(
                TipoTransaccion.DEPOSITO,
                movimientos.get(1).getTipo()
        );

        assertEquals(
                fechaPosterior,
                movimientos.get(0).getFechaHora()
        );

        assertEquals(
                fechaAnterior,
                movimientos.get(1).getFechaHora()
        );
    }}