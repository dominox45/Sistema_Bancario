package com.sistema_bancario.model;

import jakarta.persistence.AttributeOverride;
import jakarta.persistence.AttributeOverrides;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;

@Entity
@Table(
        name = "clientes",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_clientes_cuil",
                columnNames = "cuil"))
public class Cliente extends BaseAuditable {

    @Column(name = "nombre_razon_social", nullable = false, length = 150)
    private String nombreRazonSocial;

    @Column(name = "cuil", nullable = false, length = 20)
    private String cuil;

    @Column(name = "email", nullable = false, length = 254)
    private String email;

    @Column(name = "telefono", nullable = false, length = 30)
    private String telefono;

    @Embedded
    @AttributeOverrides({
        @AttributeOverride(name = "calle", column = @Column(name = "direccion_calle", nullable = false, length = 120)),
        @AttributeOverride(name = "altura", column = @Column(name = "direccion_altura", nullable = false, length = 20)),
        @AttributeOverride(name = "piso", column = @Column(name = "direccion_piso", length = 10)),
        @AttributeOverride(name = "departamento", column = @Column(name = "direccion_departamento", length = 10)),
        @AttributeOverride(name = "localidad", column = @Column(name = "direccion_localidad", nullable = false, length = 100)),
        @AttributeOverride(name = "provincia", column = @Column(name = "direccion_provincia", nullable = false, length = 100)),
        @AttributeOverride(name = "codigoPostal", column = @Column(name = "direccion_codigo_postal", nullable = false, length = 20)),
        @AttributeOverride(name = "pais", column = @Column(name = "direccion_pais", nullable = false, length = 80))
    })
    private Direccion domicilio;

    @ManyToMany(mappedBy = "titulares", fetch = FetchType.LAZY)
    private Set<Cuenta> cuentas = new LinkedHashSet<>();

    protected Cliente() {
    }

    public Cliente(
            String nombreRazonSocial,
            String cuil,
            String email,
            String telefono,
            Direccion domicilio) {
        this.nombreRazonSocial = textoRequerido(nombreRazonSocial, "nombreRazonSocial");
        this.cuil = textoRequerido(cuil, "cuil");
        this.email = textoRequerido(email, "email");
        this.telefono = textoRequerido(telefono, "telefono");
        this.domicilio = Objects.requireNonNull(domicilio, "domicilio no puede ser null");
    }

    public String getNombreRazonSocial() {
        return nombreRazonSocial;
    }

    public String getCuil() {
        return cuil;
    }

    public String getEmail() {
        return email;
    }

    public String getTelefono() {
        return telefono;
    }

    public Direccion getDomicilio() {
        return domicilio;
    }

    public Set<Cuenta> getCuentas() {
        return Collections.unmodifiableSet(cuentas);
    }

    void agregarCuentaDesdeTitularidad(Cuenta cuenta) {
        cuentas.add(cuenta);
    }

    void quitarCuentaDesdeTitularidad(Cuenta cuenta) {
        cuentas.remove(cuenta);
    }

    private static String textoRequerido(String valor, String nombreCampo) {
        Objects.requireNonNull(valor, nombreCampo + " no puede ser null");
        if (valor.isBlank()) {
            throw new IllegalArgumentException(nombreCampo + " no puede estar vacio");
        }
        return valor.trim();
    }

    public void cambiarEmail(String nuevoEmail) {
        this.email = textoRequerido(nuevoEmail, "email");
    }
}
