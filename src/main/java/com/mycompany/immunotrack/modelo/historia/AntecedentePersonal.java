package com.mycompany.immunotrack.modelo.historia;

import java.sql.Timestamp;

/**
 * Modelo que representa un antecedente personal del paciente.
 *
 * El tipo de antecedente se almacena como código de catálogo.
 * El nombre del catálogo se conserva como campo auxiliar para visualización.
 */
public class AntecedentePersonal {

    private int id;
    private int historiaMedicaId;
    private int tipoAntecedente;
    private String tipoAntecedenteNombre;
    private String observaciones;
    private Timestamp createdAt;
    private Timestamp updatedAt;

    public AntecedentePersonal() {
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }


    public int getHistoriaMedicaId() {
        return historiaMedicaId;
    }

    public void setHistoriaMedicaId(int historiaMedicaId) {
        this.historiaMedicaId = historiaMedicaId;
    }


    public int getTipoAntecedente() {
        return tipoAntecedente;
    }

    public void setTipoAntecedente(int tipoAntecedente) {
        this.tipoAntecedente = tipoAntecedente;
    }


    public String getTipoAntecedenteNombre() {
        return tipoAntecedenteNombre;
    }

    public void setTipoAntecedenteNombre(String tipoAntecedenteNombre) {
        this.tipoAntecedenteNombre = tipoAntecedenteNombre;
    }


    public String getObservaciones() {
        return observaciones;
    }

    public void setObservaciones(String observaciones) {
        this.observaciones = observaciones;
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
}