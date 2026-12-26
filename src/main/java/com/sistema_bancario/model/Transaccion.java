package com.sistema_bancario.model;

import com.sistema_bancario.enums.EstadoTransaccion;
import com.sistema_bancario.enums.TipoTransaccion;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;

@Entity
@Table(name = "transacciones")
public class Transaccion extends BaseAuditable {

    @Column(name = "fecha_hora", nullable = false)
    private Instant fechaHora;

    @Column(name = "monto", nullable = false, precision = 19, scale = 2)
    private BigDecimal monto;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo", nullable = false, length = 32)
    private TipoTransaccion tipo;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado", nullable = false, length = 20)
    private EstadoTransaccion estado;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cuenta_id", nullable = false)
    private Cuenta cuenta;

    protected Transaccion() {
        // Requerido por JPA.
    }

    public Transaccion(
            Cuenta cuenta,
            BigDecimal monto,
            TipoTransaccion tipo,
            EstadoTransaccion estado,
            Instant fechaHora) {
        this.cuenta = Objects.requireNonNull(cuenta, "cuenta no puede ser null");
        this.monto = Objects.requireNonNull(monto, "monto no puede ser null");
        if (monto.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("El monto debe ser mayor a cero");
        }
        this.tipo = Objects.requireNonNull(tipo, "tipo no puede ser null");
        this.estado = Objects.requireNonNull(estado, "estado no puede ser null");
        this.fechaHora = Objects.requireNonNull(fechaHora, "fechaHora no puede ser null");
        cuenta.registrarTransaccion(this);
    }

    public Instant getFechaHora() {
        return fechaHora;
    }

    public BigDecimal getMonto() {
        return monto;
    }

    public TipoTransaccion getTipo() {
        return tipo;
    }

    public EstadoTransaccion getEstado() {
        return estado;
    }

    public Cuenta getCuenta() {
        return cuenta;
    }
}
