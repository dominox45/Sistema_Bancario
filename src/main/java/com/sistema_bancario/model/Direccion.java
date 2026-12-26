package com.sistema_bancario.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.util.Objects;

/**
 * Objeto de valor sin identidad propia. Sus columnas se almacenan en la tabla
 * de la entidad que lo incorpora con @Embedded.
 */
@Embeddable
public class Direccion {

    @Column(name = "calle", nullable = false, length = 120)
    private String calle;

    @Column(name = "altura", nullable = false, length = 20)
    private String altura;

    @Column(name = "piso", length = 10)
    private String piso;

    @Column(name = "departamento", length = 10)
    private String departamento;

    @Column(name = "localidad", nullable = false, length = 100)
    private String localidad;

    @Column(name = "provincia", nullable = false, length = 100)
    private String provincia;

    @Column(name = "codigo_postal", nullable = false, length = 20)
    private String codigoPostal;

    @Column(name = "pais", nullable = false, length = 80)
    private String pais;

    protected Direccion() {
        // Requerido por JPA.
    }

    public Direccion(
            String calle,
            String altura,
            String piso,
            String departamento,
            String localidad,
            String provincia,
            String codigoPostal,
            String pais) {
        this.calle = textoRequerido(calle, "calle");
        this.altura = textoRequerido(altura, "altura");
        this.piso = textoOpcional(piso);
        this.departamento = textoOpcional(departamento);
        this.localidad = textoRequerido(localidad, "localidad");
        this.provincia = textoRequerido(provincia, "provincia");
        this.codigoPostal = textoRequerido(codigoPostal, "codigoPostal");
        this.pais = textoRequerido(pais, "pais");
    }

    public String getCalle() {
        return calle;
    }

    public String getAltura() {
        return altura;
    }

    public String getPiso() {
        return piso;
    }

    public String getDepartamento() {
        return departamento;
    }

    public String getLocalidad() {
        return localidad;
    }

    public String getProvincia() {
        return provincia;
    }

    public String getCodigoPostal() {
        return codigoPostal;
    }

    public String getPais() {
        return pais;
    }

    private static String textoRequerido(String valor, String nombreCampo) {
        Objects.requireNonNull(valor, nombreCampo + " no puede ser null");
        if (valor.isBlank()) {
            throw new IllegalArgumentException(nombreCampo + " no puede estar vacio");
        }
        return valor.trim();
    }

    private static String textoOpcional(String valor) {
        return valor == null || valor.isBlank() ? null : valor.trim();
    }
}
