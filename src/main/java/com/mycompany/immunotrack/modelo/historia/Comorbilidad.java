package com.mycompany.immunotrack.modelo.historia;

import java.sql.Timestamp;

/**
 * Modelo que representa una comorbilidad o diagnóstico secundario.
 *
 * A diferencia del diagnóstico base, una historia médica puede tener
 * múltiples comorbilidades asociadas.
 */
public class Comorbilidad {

    private int id;
    private int historiaMedicaId;
    private String nombreComorbilidad;
    private String observaciones;
    private Timestamp createdAt;
    private Timestamp updatedAt;

    public Comorbilidad() {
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


    public String getNombreComorbilidad() {
        return nombreComorbilidad;
    }

    public void setNombreComorbilidad(String nombreComorbilidad) {
        this.nombreComorbilidad = nombreComorbilidad;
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