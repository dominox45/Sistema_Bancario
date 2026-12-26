package com.sistema_bancario.model;

import com.sistema_bancario.enums.EstadoCuenta;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorColumn;
import jakarta.persistence.DiscriminatorType;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

@Entity
@Table(
        name = "cuentas",
        uniqueConstraints = {
            @UniqueConstraint(name = "uk_cuentas_cbu", columnNames = "cbu"),
            @UniqueConstraint(name = "uk_cuentas_alias", columnNames = "alias")
        })
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "tipo_cuenta", discriminatorType = DiscriminatorType.STRING, length = 32)
public abstract class Cuenta extends BaseAuditable {

    @Column(name = "cbu", nullable = false, length = 22)
    private String cbu;

    @Column(name = "alias", nullable = false, length = 50)
    private String alias;

    @Column(name = "saldo", nullable = false, precision = 19, scale = 2)
    private BigDecimal saldo;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado", nullable = false, length = 20)
    private EstadoCuenta estado;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "cuenta_titular",
            joinColumns = @JoinColumn(name = "cuenta_id", nullable = false),
            inverseJoinColumns = @JoinColumn(name = "cliente_id", nullable = false),
            uniqueConstraints = @UniqueConstraint(
                    name = "uk_cuenta_titular",
                    columnNames = {"cuenta_id", "cliente_id"}))
    private Set<Cliente> titulares = new LinkedHashSet<>();

    @OneToMany(mappedBy = "cuenta", fetch = FetchType.LAZY)
    private List<Transaccion> transacciones = new ArrayList<>();

    protected Cuenta() {
        // Requerido por JPA.
    }

    protected Cuenta(
            String cbu,
            String alias,
            BigDecimal saldo,
            Cliente titularInicial) {
        this.cbu = textoRequerido(cbu, "cbu");
        this.alias = textoRequerido(alias, "alias");
        this.saldo = Objects.requireNonNull(saldo, "saldo no puede ser null");
        if (saldo.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("El saldo inicial no puede ser negativo");
        }
        this.estado = EstadoCuenta.ACTIVA;
        agregarTitular(titularInicial);
    }

    public String getCbu() {
        return cbu;
    }

    public String getAlias() {
        return alias;
    }

    public BigDecimal getSaldo() {
        return saldo;
    }

    public EstadoCuenta getEstado() {
        return estado;
    }

    public Set<Cliente> getTitulares() {
        return Collections.unmodifiableSet(titulares);
    }

    public List<Transaccion> getTransacciones() {
        return Collections.unmodifiableList(transacciones);
    }

    public final void agregarTitular(Cliente cliente) {
        Objects.requireNonNull(cliente, "cliente no puede ser null");
        if (titulares.add(cliente)) {
            cliente.agregarCuentaDesdeTitularidad(this);
        }
    }

    public final void removerTitular(Cliente cliente) {
        Objects.requireNonNull(cliente, "cliente no puede ser null");
        if (titulares.contains(cliente) && titulares.size() == 1) {
            throw new IllegalStateException("Una cuenta debe conservar al menos un titular");
        }
        if (titulares.remove(cliente)) {
            cliente.quitarCuentaDesdeTitularidad(this);
        }
    }

    void registrarTransaccion(Transaccion transaccion) {
        transacciones.add(Objects.requireNonNull(transaccion, "transaccion no puede ser null"));
    }

    private static String textoRequerido(String valor, String nombreCampo) {
        Objects.requireNonNull(valor, nombreCampo + " no puede ser null");
        if (valor.isBlank()) {
            throw new IllegalArgumentException(nombreCampo + " no puede estar vacio");
        }
        return valor.trim();
    }
}
