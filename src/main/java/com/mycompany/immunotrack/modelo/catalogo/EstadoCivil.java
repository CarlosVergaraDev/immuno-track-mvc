package com.mycompany.immunotrack.modelo.catalogo;

/**
 * Modelo simple para representar el catálogo de estado civil.
 *
 * Relación con base de datos:
 * - corresponde a cat_estado_civil
 */
public class EstadoCivil {

    /**
     * Código del estado civil.
     */
    private int codigo;

    /**
     * Nombre visible del estado civil.
     */
    private String nombre;

    public EstadoCivil() {
    }

    public EstadoCivil(int codigo, String nombre) {
        this.codigo = codigo;
        this.nombre = nombre;
    }

    public int getCodigo() {
        return codigo;
    }

    public void setCodigo(int codigo) {
        this.codigo = codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }
}