package com.mycompany.immunotrack.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * Clase utilitaria para trabajar con contraseñas.
 *
 * Responsabilidad:
 * - Convertir una contraseña en texto plano a un hash SHA-256.
 * - Comparar una contraseña ingresada contra el hash almacenado.
 *
 * Decisión de diseño:
 * - Para el proyecto académico, SHA-256 es suficiente como aproximación básica.
 * - En una aplicación real de producción sería preferible usar algoritmos
 *   especializados para contraseñas como BCrypt, SCrypt o Argon2.
 */
public class PasswordUtil {

    /**
     * Constructor privado porque esta clase solo expone utilidades estáticas.
     */
    private PasswordUtil() {
    }

    /**
     * Genera el hash SHA-256 de un texto plano.
     *
     * Flujo:
     * - Convierte el texto a bytes UTF-8
     * - Aplica SHA-256
     * - Convierte el resultado binario a hexadecimal
     *
     * @param textoPlano contraseña original escrita por el usuario
     * @return hash en formato hexadecimal
     */
    public static String hash(String textoPlano) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hashBytes = md.digest(textoPlano.getBytes(StandardCharsets.UTF_8));

            StringBuilder sb = new StringBuilder();

            for (byte b : hashBytes) {
                sb.append(String.format("%02x", b));
            }

            return sb.toString();

        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("No se pudo generar el hash de la contraseña.", e);
        }
    }

    /**
     * Compara una contraseña en texto plano contra un hash previamente guardado.
     *
     * Qué hace:
     * - Hashea el texto recibido
     * - Compara el resultado con el hash almacenado
     *
     * @param textoPlano contraseña escrita por el usuario al iniciar sesión
     * @param hashGuardado hash almacenado en base de datos
     * @return true si coinciden, false si no
     */
    public static boolean coinciden(String textoPlano, String hashGuardado) {
        return hash(textoPlano).equals(hashGuardado);
    }
}