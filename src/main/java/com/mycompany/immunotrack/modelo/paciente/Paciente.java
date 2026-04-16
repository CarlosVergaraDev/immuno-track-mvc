package com.mycompany.immunotrack.modelo.paciente;

import java.sql.Date;

/**
 * Modelo que representa la tabla paciente.
 *
 * Responsabilidad:
 * - almacenar los datos demográficos y administrativos del paciente
 * - servir como objeto central de intercambio para el módulo paciente
 *
 * Importante:
 * - este modelo sigue las columnas reales del esquema que acabas de confirmar
 * - ya no incluye telefono_contacto_emergencia
 * - ahora sí incluye email, porque vas a incorporarlo a la tabla paciente
 */
public class Paciente {

    /**
     * Identificador único del paciente.
     */
    private int id;

    /**
     * Doctor propietario o responsable del paciente.
     * Relación lógica: un doctor puede tener muchos pacientes.
     */
    private int doctorId;

    /**
     * URL de imagen o foto del paciente.
     * Es opcional.
     */
    private String fotoUrl;

    /**
     * Código del tipo de documento.
     * Relaciona con el catálogo cat_tipo_documento.
     */
    private int tipoDocumento;

    /**
     * Número de documento del paciente.
     * Este campo será clave para la búsqueda principal por cédula/documento.
     */
    private String numeroDocumento;

    /**
     * Primer nombre del paciente.
     */
    private String primerNombre;

    /**
     * Segundo nombre del paciente.
     * Puede venir nulo o vacío.
     */
    private String segundoNombre;

    /**
     * Primer apellido del paciente.
     */
    private String primerApellido;

    /**
     * Segundo apellido del paciente.
     * Puede venir nulo o vacío.
     */
    private String segundoApellido;

    /**
     * Código del género.
     */
    private int genero;

    /**
     * Fecha de nacimiento del paciente.
     */
    private Date fechaNacimiento;

    /**
     * Código de la ciudad seleccionada.
     */
    private int ciudad;

    /**
     * Código del departamento seleccionado.
     */
    private int departamento;

    /**
     * Código del estado civil.
     */
    private int estadoCivil;

    /**
     * Ocupación del paciente.
     */
    private String ocupacion;

    /**
     * Código de EPS o aseguradora.
     */
    private int epsAseguradora;

    /**
     * Teléfono principal del paciente.
     */
    private String telefono;

    /**
     * Correo electrónico del paciente.
     * Lo agregamos porque ahora hará parte del esquema actualizado.
     */
    private String email;

    /**
     * Estado lógico del paciente.
     * Ejemplo esperado: ACTIVO o INACTIVO, según la definición de tu BD.
     */
    private String estado;

    /**
     * Constructor vacío.
     */
    public Paciente() {
    }

    /**
     * Constructor completo.
     */
    public Paciente(int id, int doctorId, String fotoUrl, int tipoDocumento, String numeroDocumento,
                    String primerNombre, String segundoNombre, String primerApellido, String segundoApellido,
                    int genero, Date fechaNacimiento, int ciudad, int departamento, int estadoCivil,
                    String ocupacion, int epsAseguradora, String telefono, String email, String estado) {
        this.id = id;
        this.doctorId = doctorId;
        this.fotoUrl = fotoUrl;
        this.tipoDocumento = tipoDocumento;
        this.numeroDocumento = numeroDocumento;
        this.primerNombre = primerNombre;
        this.segundoNombre = segundoNombre;
        this.primerApellido = primerApellido;
        this.segundoApellido = segundoApellido;
        this.genero = genero;
        this.fechaNacimiento = fechaNacimiento;
        this.ciudad = ciudad;
        this.departamento = departamento;
        this.estadoCivil = estadoCivil;
        this.ocupacion = ocupacion;
        this.epsAseguradora = epsAseguradora;
        this.telefono = telefono;
        this.email = email;
        this.estado = estado;
    }

    /**
     * Constructor útil para inserciones nuevas.
     * No incluye el id porque normalmente lo genera la base de datos.
     */
    public Paciente(int doctorId, String fotoUrl, int tipoDocumento, String numeroDocumento,
                    String primerNombre, String segundoNombre, String primerApellido, String segundoApellido,
                    int genero, Date fechaNacimiento, int ciudad, int departamento, int estadoCivil,
                    String ocupacion, int epsAseguradora, String telefono, String email, String estado) {
        this.doctorId = doctorId;
        this.fotoUrl = fotoUrl;
        this.tipoDocumento = tipoDocumento;
        this.numeroDocumento = numeroDocumento;
        this.primerNombre = primerNombre;
        this.segundoNombre = segundoNombre;
        this.primerApellido = primerApellido;
        this.segundoApellido = segundoApellido;
        this.genero = genero;
        this.fechaNacimiento = fechaNacimiento;
        this.ciudad = ciudad;
        this.departamento = departamento;
        this.estadoCivil = estadoCivil;
        this.ocupacion = ocupacion;
        this.epsAseguradora = epsAseguradora;
        this.telefono = telefono;
        this.email = email;
        this.estado = estado;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    } 

    public int getDoctorId() {
        return doctorId;
    }

    public void setDoctorId(int doctorId) {
        this.doctorId = doctorId;
    }

    public String getFotoUrl() {
        return fotoUrl;
    }

    public void setFotoUrl(String fotoUrl) {
        this.fotoUrl = fotoUrl;
    }

    public int getTipoDocumento() {
        return tipoDocumento;
    }

    public void setTipoDocumento(int tipoDocumento) {
        this.tipoDocumento = tipoDocumento;
    }

    public String getNumeroDocumento() {
        return numeroDocumento;
    }

    public void setNumeroDocumento(String numeroDocumento) {
        this.numeroDocumento = numeroDocumento;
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

    public int getGenero() {
        return genero;
    }

    public void setGenero(int genero) {
        this.genero = genero;
    }

    public Date getFechaNacimiento() {
        return fechaNacimiento;
    }

    public void setFechaNacimiento(Date fechaNacimiento) {
        this.fechaNacimiento = fechaNacimiento;
    }

    public int getCiudad() {
        return ciudad;
    }

    public void setCiudad(int ciudad) {
        this.ciudad = ciudad;
    }

    public int getDepartamento() {
        return departamento;
    }

    public void setDepartamento(int departamento) {
        this.departamento = departamento;
    }

    public int getEstadoCivil() {
        return estadoCivil;
    }

    public void setEstadoCivil(int estadoCivil) {
        this.estadoCivil = estadoCivil;
    }

    public String getOcupacion() {
        return ocupacion;
    }

    public void setOcupacion(String ocupacion) {
        this.ocupacion = ocupacion;
    }

    public int getEpsAseguradora() {
        return epsAseguradora;
    }

    public void setEpsAseguradora(int epsAseguradora) {
        this.epsAseguradora = epsAseguradora;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    /**
     * Devuelve el nombre completo del paciente armando únicamente
     * los componentes que tengan contenido.
     *
     * @return nombre completo limpio y legible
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