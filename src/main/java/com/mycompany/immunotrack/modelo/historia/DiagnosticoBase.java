package com.mycompany.immunotrack.modelo.historia;

import java.sql.Timestamp;

/**
 * Modelo que representa el diagnóstico base del paciente.
 *
 * Según el modelo de datos, cada historia médica puede tener un único
 * diagnóstico base. Por eso esta entidad se maneja como registro único
 * asociado a historia_medica_id.
 */
public class DiagnosticoBase {

    private int id;
    private int historiaMedicaId;
    private String nombreDiagnostico;
    private String observaciones;
    private Timestamp createdAt;
    private Timestamp updatedAt;

    public DiagnosticoBase() {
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


    public String getNombreDiagnostico() {
        return nombreDiagnostico;
    }

    public void setNombreDiagnostico(String nombreDiagnostico) {
        this.nombreDiagnostico = nombreDiagnostico;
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