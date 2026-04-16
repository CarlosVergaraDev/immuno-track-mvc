package com.mycompany.immunotrack.modelo.catalogo;

/**
 * Modelo simple para representar el catálogo de género.
 *
 * Relación con la base de datos:
 * - corresponde a la tabla cat_genero
 *
 * Uso principal:
 * - poblar el select del registro de paciente
 */
public class Genero {

    /**
     * Código del género en el catálogo.
     */
    private int codigo;

    /**
     * Nombre visible del género.
     */
    private String nombre;

    public Genero() {
    }

    public Genero(int codigo, String nombre) {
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