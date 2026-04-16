package com.mycompany.immunotrack.modelo.catalogo;

/**
 * Modelo para representar un departamento del catálogo.
 *
 * Relación con base de datos:
 * - corresponde a cat_departamento
 *
 * Uso:
 * - llenar el combo de departamentos del paciente
 * - servir de apoyo para la carga de ciudades
 */
public class Departamento {

    /**
     * Código del departamento.
     */
    private int codigo;

    /**
     * Nombre visible del departamento.
     */
    private String nombre;

    public Departamento() {
    }

    public Departamento(int codigo, String nombre) {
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