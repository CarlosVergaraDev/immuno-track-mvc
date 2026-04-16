package com.mycompany.immunotrack.modelo.auth;

/**
 * Modelo que representa la tabla usuario_cuenta.
 *
 * Responsabilidad:
 * - transportar los datos de acceso del usuario dentro de la aplicación
 * - servir como objeto de intercambio entre DAO, Service y Servlet
 *
 * Importante:
 * - esta clase representa credenciales y estado de la cuenta
 * - NO representa el perfil profesional del doctor
 * - el perfil profesional vive en la clase Doctor
 */
public class UsuarioCuenta {

    /**
     * Identificador único de la cuenta.
     * Corresponde a la clave primaria de la tabla usuario_cuenta.
     */
    private int id;

    /**
     * Correo de acceso del usuario.
     * Se utiliza para login y para recuperación de contraseña.
     */
    private String email;

    /**
     * Hash de la contraseña.
     * Nunca se debe almacenar la contraseña en texto plano.
     */
    private String passwordHash;

    /**
     * Palabra o frase de recuperación definida por el usuario.
     * En este proyecto es obligatoria para el flujo de recuperación.
     */
    private String magicWord;

    /**
     * Estado lógico de la cuenta.
     * Ejemplo esperado: ACTIVA.
     */
    private String estadoCuenta;

    /**
     * Constructor vacío.
     * Útil para reconstrucción progresiva desde DAO o formularios.
     */
    public UsuarioCuenta() {
    }

    /**
     * Constructor completo.
     */
    public UsuarioCuenta(int id, String email, String passwordHash, String magicWord, String estadoCuenta) {
        this.id = id;
        this.email = email;
        this.passwordHash = passwordHash;
        this.magicWord = magicWord;
        this.estadoCuenta = estadoCuenta;
    }

    /**
     * Constructor útil cuando el registro aún no ha sido insertado en base de datos.
     */
    public UsuarioCuenta(String email, String passwordHash, String magicWord, String estadoCuenta) {
        this.email = email;
        this.passwordHash = passwordHash;
        this.magicWord = magicWord;
        this.estadoCuenta = estadoCuenta;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    } 

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public String getMagicWord() {
        return magicWord;
    }

    public void setMagicWord(String magicWord) {
        this.magicWord = magicWord;
    }

    public String getEstadoCuenta() {
        return estadoCuenta;
    }

    public void setEstadoCuenta(String estadoCuenta) {
        this.estadoCuenta = estadoCuenta;
    }

    /**
     * Método de apoyo para validar rápidamente si la cuenta está habilitada.
     *
     * @return true si la cuenta está en estado ACTIVA
     */
    public boolean isActiva() {
        return "ACTIVA".equalsIgnoreCase(estadoCuenta);
    }
}