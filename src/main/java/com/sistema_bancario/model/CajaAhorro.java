package com.sistema_bancario.model;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import java.math.BigDecimal;
import java.util.Objects;

@Entity
@DiscriminatorValue("CAJA_AHORRO")
public class CajaAhorro extends Cuenta {

    // En SINGLE_TABLE estas columnas deben admitir NULL para otras subclases.
    @Column(name = "tasa_interes_anual", precision = 9, scale = 6)
    private BigDecimal tasaInteresAnual;

    @Column(name = "cupo_extracciones_sin_costo")
    private Integer cupoExtraccionesSinCosto;

    protected CajaAhorro() {
        // Requerido por JPA.
    }

    public CajaAhorro(
            String cbu,
            String alias,
            BigDecimal saldoInicial,
            Cliente titularInicial,
            BigDecimal tasaInteresAnual,
            int cupoExtraccionesSinCosto) {
        super(cbu, alias, saldoInicial, titularInicial);
        this.tasaInteresAnual = Objects.requireNonNull(
                tasaInteresAnual,
                "tasaInteresAnual no puede ser null");
        if (tasaInteresAnual.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("La tasa anual no puede ser negativa");
        }
        if (cupoExtraccionesSinCosto < 0) {
            throw new IllegalArgumentException("El cupo mensual no puede ser negativo");
        }
        this.cupoExtraccionesSinCosto = cupoExtraccionesSinCosto;
    }

    public BigDecimal getTasaInteresAnual() {
        return tasaInteresAnual;
    }

    public Integer getCupoExtraccionesSinCosto() {
        return cupoExtraccionesSinCosto;
    }

    /**
     * Estima el interés de un año como saldo actual por tasa anual decimal.
     * No aplica capitalización ni redondeo, porque la consigna no los define.
     */
    public BigDecimal calcularInteresAnual() {
        return getSaldo().multiply(tasaInteresAnual);
    }
}
