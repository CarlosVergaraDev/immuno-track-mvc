package com.mycompany.immunotrack.modelo.historia;

import java.sql.Timestamp;

/**
 * Modelo que representa un hábito o elemento de estilo de vida.
 *
 * El tipo de hábito se almacena mediante catálogo, permitiendo mantener
 * valores consistentes como tabaquismo, alcohol, actividad física,
 * alimentación, estrés u otros.
 */
public class HabitoEstiloVida {

    private int id;
    private int historiaMedicaId;
    private int tipoHabito;
    private String tipoHabitoNombre;
    private String observaciones;
    private Timestamp createdAt;
    private Timestamp updatedAt;

    public HabitoEstiloVida() {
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


    public int getTipoHabito() {
        return tipoHabito;
    }

    public void setTipoHabito(int tipoHabito) {
        this.tipoHabito = tipoHabito;
    }


    public String getTipoHabitoNombre() {
        return tipoHabitoNombre;
    }

    public void setTipoHabitoNombre(String tipoHabitoNombre) {
        this.tipoHabitoNombre = tipoHabitoNombre;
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