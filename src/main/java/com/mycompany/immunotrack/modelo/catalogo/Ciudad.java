package com.mycompany.immunotrack.modelo.catalogo;

/**
 * Modelo para representar una ciudad del catálogo.
 *
 * Relación con base de datos:
 * - corresponde a cat_ciudad
 *
 * Nota de diseño:
 * - además del código y nombre, dejamos el código del departamento
 *   porque suele ser útil para filtrar ciudades por departamento
 * - si tu consulta SQL real usa otro nombre de columna,
 *   solo se ajustará en el DAO, no en la arquitectura general
 */
public class Ciudad {

    /**
     * Código de la ciudad.
     */
    private int codigo;

    /**
     * Nombre visible de la ciudad.
     */
    private String nombre;

    /**
     * Código del departamento al que pertenece la ciudad.
     * Este campo permite relacionar ciudad con departamento en la UI y en la lógica.
     */
    private int departamentoCodigo;

    public Ciudad() {
    }

    public Ciudad(int codigo, String nombre, int departamentoCodigo) {
        this.codigo = codigo;
        this.nombre = nombre;
        this.departamentoCodigo = departamentoCodigo;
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

    public int getDepartamentoCodigo() {
        return departamentoCodigo;
    }

    public void setDepartamentoCodigo(int departamentoCodigo) {
        this.departamentoCodigo = departamentoCodigo;
    }
}