package com.mycompany.immunotrack.modelo.historia;

import java.sql.Timestamp;

/**
 * Modelo que representa un antecedente familiar del paciente.
 *
 * Este registro guarda el vínculo consanguíneo y una descripción clínica
 * relacionada con ese antecedente.
 */
public class AntecedenteFamiliar {

    private int id;
    private int historiaMedicaId;
    private String vinculoConsanguineo;
    private String observaciones;
    private Timestamp createdAt;
    private Timestamp updatedAt;

    public AntecedenteFamiliar() {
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


    public String getVinculoConsanguineo() {
        return vinculoConsanguineo;
    }

    public void setVinculoConsanguineo(String vinculoConsanguineo) {
        this.vinculoConsanguineo = vinculoConsanguineo;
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