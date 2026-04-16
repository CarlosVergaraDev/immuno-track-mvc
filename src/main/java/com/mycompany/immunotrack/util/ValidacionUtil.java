package com.mycompany.immunotrack.util;

/**
 * Clase de apoyo para validaciones genéricas reutilizables.
 *
 * Responsabilidad:
 * - Centralizar validaciones simples y repetitivas.
 * - Evitar que cada Service reescriba la misma lógica una y otra vez.
 *
 * Importante:
 * - Aquí solo deben vivir validaciones genéricas.
 * - Las reglas de negocio específicas del sistema deben quedarse en los Service.
 */
public class ValidacionUtil {

    /**
     * Constructor privado porque esta clase no debe instanciarse.
     */
    private ValidacionUtil() {
    }

    /**
     * Valida que un texto obligatorio exista y no venga vacío.
     *
     * Qué hace:
     * - Rechaza null
     * - Rechaza cadenas vacías
     * - Rechaza textos con solo espacios
     * - Retorna el valor limpio con trim()
     *
     * Ejemplo de uso:
     * validarTextoObligatorio(nombre, "El nombre");
     *
     * @param valor valor recibido desde formulario o capa superior
     * @param nombreCampo nombre legible del campo para construir el mensaje
     * @return texto limpio
     */
    public static String textoObligatorio(String valor, String nombreCampo) {
        if (valor == null || valor.trim().isEmpty()) {
            throw new IllegalArgumentException(nombreCampo + " es obligatorio.");
        }
        return valor.trim();
    }

    /**
     * Valida que el correo no esté vacío y que cumpla una estructura básica.
     *
     * Nota:
     * - No intenta validar todos los casos posibles del estándar RFC.
     * - Para este proyecto académico basta una validación razonable y clara.
     *
     * @param correo correo recibido
     * @return correo limpio y válido
     */
    public static String validarCorreo(String correo) {
        String correoLimpio = textoObligatorio(correo, "El correo");

        if (!correoLimpio.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {
            throw new IllegalArgumentException("El correo no tiene un formato válido.");
        }

        return correoLimpio;
    }

    /**
     * Valida que un texto esté dentro de un rango mínimo y máximo de longitud.
     *
     * Se usa, por ejemplo, para:
     * - contraseñas
     * - magic_word
     * - nombres cortos controlados
     *
     * @param valor texto a validar
     * @param nombreCampo nombre del campo para el mensaje
     * @param min longitud mínima permitida
     * @param max longitud máxima permitida
     * @return texto limpio si cumple
     */
    public static String validarLongitud(String valor, String nombreCampo, int min, int max) {
        String limpio = textoObligatorio(valor, nombreCampo);

        if (limpio.length() < min || limpio.length() > max) {
            throw new IllegalArgumentException(
                    nombreCampo + " debe tener entre " + min + " y " + max + " caracteres."
            );
        }

        return limpio;
    }

    /**
     * Convierte un texto a entero positivo.
     *
     * Se usa mucho para:
     * - ids de catálogo
     * - parámetros numéricos de request
     *
     * @param valor texto recibido
     * @param nombreCampo nombre del campo para el mensaje
     * @return entero positivo
     */
    public static int enteroPositivo(String valor, String nombreCampo) {
        try {
            int numero = Integer.parseInt(textoObligatorio(valor, nombreCampo));

            if (numero <= 0) {
                throw new IllegalArgumentException(nombreCampo + " debe ser un número mayor que cero.");
            }

            return numero;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(nombreCampo + " debe ser numérico.");
        }
    }
}