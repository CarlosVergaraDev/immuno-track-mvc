package com.mycompany.immunotrack.util;

import jakarta.servlet.http.HttpServletRequest;

/**
 * Clase de apoyo para leer parámetros del HttpServletRequest
 * de forma más limpia y consistente.
 *
 * Responsabilidad:
 * - Reducir repetición de código dentro de los Servlets.
 * - Aplicar trim() de manera uniforme.
 * - Facilitar la lectura segura de parámetros simples.
 */
public class RequestUtil {

    /**
     * Constructor privado porque esta clase solo ofrece métodos utilitarios.
     */
    private RequestUtil() {
    }

    /**
     * Recupera un parámetro del request y lo retorna ya limpiado.
     *
     * Regla aplicada:
     * - si el parámetro no existe, retorna cadena vacía
     * - si existe, retorna el texto con trim()
     *
     * Esto ayuda a evitar null en Servlets y hace más estable el flujo.
     *
     * @param request request HTTP actual
     * @param nombre nombre del parámetro
     * @return valor limpio o cadena vacía
     */
    public static String param(HttpServletRequest request, String nombre) {
        String valor = request.getParameter(nombre);
        return valor == null ? "" : valor.trim();
    }

    /**
     * Recupera un parámetro y lo convierte a entero.
     *
     * Uso típico:
     * - ids
     * - valores numéricos simples enviados por request
     *
     * @param request request HTTP actual
     * @param nombre nombre del parámetro
     * @return entero parseado
     */
    public static int paramInt(HttpServletRequest request, String nombre) {
        String valor = param(request, nombre);

        try {
            return Integer.parseInt(valor);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("El parámetro " + nombre + " no es válido.");
        }
    }
}