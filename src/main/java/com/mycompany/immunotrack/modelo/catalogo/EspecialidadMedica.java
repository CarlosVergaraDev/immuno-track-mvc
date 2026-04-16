package com.mycompany.immunotrack.modelo.catalogo;

/**
 * Modelo simple para representar una especialidad médica del catálogo.
 *
 * Relación con base de datos:
 * - corresponde a la tabla cat_especialidades_medicas
 *
 * Responsabilidad:
 * - poblar listas desplegables
 * - transportar valores de catálogo entre DAO, Service y Servlet
 */
public class EspecialidadMedica {

    /**
     * Identificador de la especialidad.
     */
    private int id;

    /**
     * Nombre visible de la especialidad.
     * Ejemplo: Medicina Interna, Reumatología, Neurología.
     */
    private String nombre;

    /**
     * Constructor vacío.
     */
    public EspecialidadMedica() {
    }

    /**
     * Constructor completo.
     */
    public EspecialidadMedica(int id, String nombre) {
        this.id = id;
        this.nombre = nombre;
    }

    /**
     * Constructor sin id.
     */
    public EspecialidadMedica(String nombre) {
        this.nombre = nombre;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    } 

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }
}