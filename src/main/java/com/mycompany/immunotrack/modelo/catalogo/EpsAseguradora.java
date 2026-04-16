package com.mycompany.immunotrack.modelo.catalogo;

/**
 * Modelo simple para representar la EPS o aseguradora del paciente.
 *
 * Relación con base de datos:
 * - corresponde a cat_eps_aseguradora
 *
 * Uso:
 * - poblar el select de EPS/aseguradora en el registro del paciente
 */
public class EpsAseguradora {

    /**
     * Código del registro en catálogo.
     */
    private int codigo;

    /**
     * Nombre visible de la EPS o aseguradora.
     */
    private String nombre;

    public EpsAseguradora() {
    }

    public EpsAseguradora(int codigo, String nombre) {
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