package com.mycompany.immunotrack.modelo.auth;

/**
 * Modelo que representa la tabla doctor.
 *
 * Responsabilidad:
 * - almacenar el perfil profesional del usuario del sistema
 * - separar claramente los datos clínico-profesionales
 *   de los datos de acceso de UsuarioCuenta
 *
 * Esta clase NO guarda contraseña ni lógica de autenticación.
 */
public class Doctor {

    /**
     * Identificador único del doctor.
     */
    private int id;

    /**
     * Llave foránea que conecta este perfil con usuario_cuenta.
     */
    private int usuarioCuentaId;

    /**
     * Primer nombre del doctor.
     */
    private String primerNombre;

    /**
     * Segundo nombre del doctor.
     * Puede venir nulo o vacío.
     */
    private String segundoNombre;

    /**
     * Primer apellido del doctor.
     */
    private String primerApellido;

    /**
     * Segundo apellido del doctor.
     * Puede venir nulo o vacío.
     */
    private String segundoApellido;

    /**
     * Documento de identidad del doctor.
     */
    private String cedula;

    /**
     * Número de tarjeta profesional.
     */
    private String tarjetaProfesional;

    /**
     * Código de especialidad seleccionado desde el catálogo.
     * En la BD real esta columna se llama "especialidad".
     */
    private int especialidad;

    /**
     * Teléfono principal de contacto.
     */
    private String telefono;

    /**
     * URL de la foto o imagen del doctor.
     * Es opcional.
     */
    private String fotoUrl;

    /**
     * Constructor vacío.
     */
    public Doctor() {
    }

    /**
     * Constructor completo.
     */
    public Doctor(int id, int usuarioCuentaId, String primerNombre, String segundoNombre,
                  String primerApellido, String segundoApellido, String cedula,
                  String tarjetaProfesional, int especialidad, String telefono, String fotoUrl) {
        this.id = id;
        this.usuarioCuentaId = usuarioCuentaId;
        this.primerNombre = primerNombre;
        this.segundoNombre = segundoNombre;
        this.primerApellido = primerApellido;
        this.segundoApellido = segundoApellido;
        this.cedula = cedula;
        this.tarjetaProfesional = tarjetaProfesional;
        this.especialidad = especialidad;
        this.telefono = telefono;
        this.fotoUrl = fotoUrl;
    }

    /**
     * Constructor útil para nuevas inserciones.
     */
    public Doctor(int usuarioCuentaId, String primerNombre, String segundoNombre,
                  String primerApellido, String segundoApellido, String cedula,
                  String tarjetaProfesional, int especialidad, String telefono, String fotoUrl) {
        this.usuarioCuentaId = usuarioCuentaId;
        this.primerNombre = primerNombre;
        this.segundoNombre = segundoNombre;
        this.primerApellido = primerApellido;
        this.segundoApellido = segundoApellido;
        this.cedula = cedula;
        this.tarjetaProfesional = tarjetaProfesional;
        this.especialidad = especialidad;
        this.telefono = telefono;
        this.fotoUrl = fotoUrl;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    } 

    public int getUsuarioCuentaId() {
        return usuarioCuentaId;
    }

    public void setUsuarioCuentaId(int usuarioCuentaId) {
        this.usuarioCuentaId = usuarioCuentaId;
    }

    public String getPrimerNombre() {
        return primerNombre;
    }

    public void setPrimerNombre(String primerNombre) {
        this.primerNombre = primerNombre;
    }

    public String getSegundoNombre() {
        return segundoNombre;
    }

    public void setSegundoNombre(String segundoNombre) {
        this.segundoNombre = segundoNombre;
    }

    public String getPrimerApellido() {
        return primerApellido;
    }

    public void setPrimerApellido(String primerApellido) {
        this.primerApellido = primerApellido;
    }

    public String getSegundoApellido() {
        return segundoApellido;
    }

    public void setSegundoApellido(String segundoApellido) {
        this.segundoApellido = segundoApellido;
    }

    public String getCedula() {
        return cedula;
    }

    public void setCedula(String cedula) {
        this.cedula = cedula;
    }

    public String getTarjetaProfesional() {
        return tarjetaProfesional;
    }

    public void setTarjetaProfesional(String tarjetaProfesional) {
        this.tarjetaProfesional = tarjetaProfesional;
    }

    public int getEspecialidad() {
        return especialidad;
    }

    public void setEspecialidad(int especialidad) {
        this.especialidad = especialidad;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public String getFotoUrl() {
        return fotoUrl;
    }

    public void setFotoUrl(String fotoUrl) {
        this.fotoUrl = fotoUrl;
    }

    /**
     * Construye el nombre completo del doctor en memoria.
     * Útil para mostrarlo en menú, topbar o sesión.
     *
     * @return nombre completo concatenado sin espacios sobrantes
     */
    public String getNombreCompleto() {
        StringBuilder sb = new StringBuilder();

        if (primerNombre != null) {
            sb.append(primerNombre.trim());
        }
        if (segundoNombre != null && !segundoNombre.trim().isEmpty()) {
            sb.append(" ").append(segundoNombre.trim());
        }
        if (primerApellido != null) {
            sb.append(" ").append(primerApellido.trim());
        }
        if (segundoApellido != null && !segundoApellido.trim().isEmpty()) {
            sb.append(" ").append(segundoApellido.trim());
        }

        return sb.toString().trim();
    }
}