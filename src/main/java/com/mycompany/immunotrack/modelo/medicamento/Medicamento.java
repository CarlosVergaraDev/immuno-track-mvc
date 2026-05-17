package com.mycompany.immunotrack.modelo.medicamento;

import java.math.BigDecimal;
import java.sql.Timestamp;

/**
 * Modelo que representa un medicamento asociado a un paciente.
 *
 * Esta clase transporta la información del medicamento entre:
 * - JSP;
 * - Servlet;
 * - Service;
 * - DAO;
 * - Base de datos.
 *
 * El medicamento pertenece directamente a un paciente y permite registrar
 * presentación, concentración, frecuencia, cantidad principal, observaciones
 * y estado del tratamiento.
 */
public class Medicamento {

    private int id;
    private int pacienteId;

    private String nombreMedicamento;

    private int presentacion;
    private String presentacionNombre;

    private BigDecimal concentracionValor;

    private int concentracionUnidad;
    private String concentracionUnidadNombre;

    private BigDecimal cantidadPrincipal;

    private int frecuenciaValor;

    private int frecuenciaUnidad;
    private String frecuenciaUnidadNombre;

    private String observaciones;
    private String estado;

    private Timestamp createdAt;
    private Timestamp updatedAt;

    public Medicamento() {
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }


    public int getPacienteId() {
        return pacienteId;
    }

    public void setPacienteId(int pacienteId) {
        this.pacienteId = pacienteId;
    }


    public String getNombreMedicamento() {
        return nombreMedicamento;
    }

    public void setNombreMedicamento(String nombreMedicamento) {
        this.nombreMedicamento = nombreMedicamento;
    }


    public int getPresentacion() {
        return presentacion;
    }

    public void setPresentacion(int presentacion) {
        this.presentacion = presentacion;
    }


    public String getPresentacionNombre() {
        return presentacionNombre;
    }

    public void setPresentacionNombre(String presentacionNombre) {
        this.presentacionNombre = presentacionNombre;
    }


    public BigDecimal getConcentracionValor() {
        return concentracionValor;
    }

    public void setConcentracionValor(BigDecimal concentracionValor) {
        this.concentracionValor = concentracionValor;
    }


    public int getConcentracionUnidad() {
        return concentracionUnidad;
    }

    public void setConcentracionUnidad(int concentracionUnidad) {
        this.concentracionUnidad = concentracionUnidad;
    }


    public String getConcentracionUnidadNombre() {
        return concentracionUnidadNombre;
    }

    public void setConcentracionUnidadNombre(String concentracionUnidadNombre) {
        this.concentracionUnidadNombre = concentracionUnidadNombre;
    }


    public BigDecimal getCantidadPrincipal() {
        return cantidadPrincipal;
    }

    public void setCantidadPrincipal(BigDecimal cantidadPrincipal) {
        this.cantidadPrincipal = cantidadPrincipal;
    }


    public int getFrecuenciaValor() {
        return frecuenciaValor;
    }

    public void setFrecuenciaValor(int frecuenciaValor) {
        this.frecuenciaValor = frecuenciaValor;
    }


    public int getFrecuenciaUnidad() {
        return frecuenciaUnidad;
    }

    public void setFrecuenciaUnidad(int frecuenciaUnidad) {
        this.frecuenciaUnidad = frecuenciaUnidad;
    }


    public String getFrecuenciaUnidadNombre() {
        return frecuenciaUnidadNombre;
    }

    public void setFrecuenciaUnidadNombre(String frecuenciaUnidadNombre) {
        this.frecuenciaUnidadNombre = frecuenciaUnidadNombre;
    }


    public String getObservaciones() {
        return observaciones;
    }

    public void setObservaciones(String observaciones) {
        this.observaciones = observaciones;
    }


    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }


    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }


    public Timestamp getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Timestamp updatedAt) {
        this.updatedAt = updatedAt;
    }

    /**
     * Construye una descripción corta de la concentración.
     *
     * Ejemplo:
     * 500 mg
     *
     * @return texto de concentración para mostrar en la interfaz.
     */
    public String getConcentracionTexto() {
        if (concentracionValor == null) {
            return "";
        }

        return concentracionValor.stripTrailingZeros().toPlainString()
                + " "
                + (concentracionUnidadNombre != null ? concentracionUnidadNombre : "");
    }

    /**
     * Construye una descripción corta de la frecuencia.
     *
     * Ejemplo:
     * 1 cada 8 horas
     *
     * La palabra "cada" no pertenece al catálogo. Se arma desde la interfaz
     * y desde esta función para mantener el catálogo limpio.
     *
     * @return texto de frecuencia para mostrar en la interfaz.
     */
    public String getFrecuenciaTexto() {
        if (cantidadPrincipal == null || frecuenciaValor <= 0) {
            return "";
        }

        return cantidadPrincipal.stripTrailingZeros().toPlainString()
                + " cada "
                + frecuenciaValor
                + " "
                + (frecuenciaUnidadNombre != null ? frecuenciaUnidadNombre : "");
    }
}