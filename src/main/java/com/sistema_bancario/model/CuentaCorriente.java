package com.sistema_bancario.model;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import java.math.BigDecimal;
import java.util.Objects;

@Entity
@DiscriminatorValue("CUENTA_CORRIENTE")
public class CuentaCorriente extends Cuenta {

    // En SINGLE_TABLE estas columnas deben admitir NULL para otras subclases.
    @Column(name = "descubierto_autorizado", precision = 19, scale = 2)
    private BigDecimal descubiertoAutorizado;

    @Column(name = "comision_mantenimiento_mensual", precision = 19, scale = 2)
    private BigDecimal comisionMantenimientoMensual;

    protected CuentaCorriente() {
        // Requerido por JPA.
    }

    public CuentaCorriente(
            String cbu,
            String alias,
            BigDecimal saldoInicial,
            Cliente titularInicial,
            BigDecimal descubiertoAutorizado,
            BigDecimal comisionMantenimientoMensual) {
        super(cbu, alias, saldoInicial, titularInicial);
        this.descubiertoAutorizado = importeNoNegativo(
                descubiertoAutorizado,
                "descubiertoAutorizado");
        this.comisionMantenimientoMensual = importeNoNegativo(
                comisionMantenimientoMensual,
                "comisionMantenimientoMensual");
    }

    public BigDecimal getDescubiertoAutorizado() {
        return descubiertoAutorizado;
    }

    public BigDecimal getComisionMantenimientoMensual() {
        return comisionMantenimientoMensual;
    }

    private static BigDecimal importeNoNegativo(BigDecimal valor, String nombreCampo) {
        Objects.requireNonNull(valor, nombreCampo + " no puede ser null");
        if (valor.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException(nombreCampo + " no puede ser negativo");
        }
        return valor;
    }
}
