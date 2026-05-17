package com.mycompany.immunotrack.modelo.historia;

import java.sql.Timestamp;

/**
 * Modelo que representa una alergia registrada en la historia médica.
 *
 * El campo tipoAlergia corresponde al código del catálogo cat_tipo_alergia.
 * El campo tipoAlergiaNombre se usa solo para mostrar el nombre del catálogo
 * en la interfaz cuando se consultan los registros.
 */
public class Alergia {

    private int id;
    private int historiaMedicaId;
    private int tipoAlergia;
    private String tipoAlergiaNombre;
    private String observaciones;
    private Timestamp createdAt;
    private Timestamp updatedAt;

    public Alergia() {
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


    public int getTipoAlergia() {
        return tipoAlergia;
    }

    public void setTipoAlergia(int tipoAlergia) {
        this.tipoAlergia = tipoAlergia;
    }


    public String getTipoAlergiaNombre() {
        return tipoAlergiaNombre;
    }

    public void setTipoAlergiaNombre(String tipoAlergiaNombre) {
        this.tipoAlergiaNombre = tipoAlergiaNombre;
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