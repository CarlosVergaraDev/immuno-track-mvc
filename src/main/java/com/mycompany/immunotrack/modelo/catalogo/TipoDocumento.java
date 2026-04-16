package com.mycompany.immunotrack.modelo.catalogo;

/**
 * Modelo simple para representar el catálogo de tipos de documento.
 *
 * Relación con la base de datos:
 * - corresponde a la tabla cat_tipo_documento
 *
 * Responsabilidad:
 * - transportar los datos de un ítem de catálogo
 * - poblar listas desplegables en formularios
 *
 * Este tipo de clase debe mantenerse liviana:
 * - sin lógica de negocio
 * - sin validaciones complejas
 * - sin acceso a base de datos
 */
public class TipoDocumento {

    /**
     * Código o identificador del tipo de documento.
     */
    private int codigo;

    /**
     * Nombre visible del catálogo.
     * Ejemplo: cédula, pasaporte, tarjeta de identidad.
     */
    private String nombre;

    /**
     * Constructor vacío.
     */
    public TipoDocumento() {
    }

    /**
     * Constructor completo.
     *
     * @param codigo identificador del catálogo
     * @param nombre nombre visible
     */
    public TipoDocumento(int codigo, String nombre) {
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