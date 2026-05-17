package com.mycompany.immunotrack.modelo.historia;

import java.sql.Timestamp;

/**
 * Modelo que representa la historia médica principal de un paciente.
 *
 * En la base de datos existe una única historia médica por paciente.
 * Esta clase funciona como punto de unión para diagnóstico base,
 * comorbilidades, alergias, antecedentes y hábitos.
 */
public class HistoriaMedica {

    private int id;
    private int pacienteId;
    private Timestamp createdAt;
    private Timestamp updatedAt;

    public HistoriaMedica() {
    }

    public HistoriaMedica(int id, int pacienteId) {
        this.id = id;
        this.pacienteId = pacienteId;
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