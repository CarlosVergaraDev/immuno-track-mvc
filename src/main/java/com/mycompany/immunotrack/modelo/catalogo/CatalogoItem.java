package com.mycompany.immunotrack.modelo.catalogo;

/**
 * Modelo genérico para representar registros simples de catálogo.
 *
 * Se utiliza en módulos donde varios catálogos comparten la misma estructura:
 * - código;
 * - nombre.
 *
 * Ejemplos:
 * - presentación de medicamento;
 * - unidad de concentración;
 * - unidad de frecuencia;
 * - tipo de orden.
 */
public class CatalogoItem {

    private int codigo;
    private String nombre;

    public CatalogoItem() {
    }

    public CatalogoItem(int codigo, String nombre) {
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