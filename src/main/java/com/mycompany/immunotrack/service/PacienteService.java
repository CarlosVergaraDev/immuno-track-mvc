package com.mycompany.immunotrack.service;

import com.mycompany.immunotrack.dao.catalogo.CiudadDAO;
import com.mycompany.immunotrack.dao.catalogo.DepartamentoDAO;
import com.mycompany.immunotrack.dao.catalogo.EpsAseguradoraDAO;
import com.mycompany.immunotrack.dao.catalogo.EstadoCivilDAO;
import com.mycompany.immunotrack.dao.catalogo.GeneroDAO;
import com.mycompany.immunotrack.dao.catalogo.TipoDocumentoDAO;
import com.mycompany.immunotrack.dao.paciente.PacienteDAO;
import com.mycompany.immunotrack.modelo.paciente.Paciente;
import com.mycompany.immunotrack.util.ValidacionUtil;

import java.sql.Date;

/**
 * Service principal del módulo paciente.
 *
 * Responsabilidad:
 * - validar datos del formulario
 * - aplicar reglas de negocio del paciente
 * - delegar persistencia al DAO
 *
 * Reglas relevantes en esta etapa:
 * - el paciente siempre pertenece a un doctor
 * - el número de documento es el criterio principal de búsqueda
 * - no se debe repetir documento para el mismo doctor
 */
public class PacienteService {

    private final PacienteDAO pacienteDAO = new PacienteDAO();

    private final TipoDocumentoDAO tipoDocumentoDAO = new TipoDocumentoDAO();
    private final GeneroDAO generoDAO = new GeneroDAO();
    private final DepartamentoDAO departamentoDAO = new DepartamentoDAO();
    private final CiudadDAO ciudadDAO = new CiudadDAO();
    private final EstadoCivilDAO estadoCivilDAO = new EstadoCivilDAO();
    private final EpsAseguradoraDAO epsAseguradoraDAO = new EpsAseguradoraDAO();

    /**
     * Registra un nuevo paciente.
     *
     * @param doctorId doctor autenticado
     * @param fotoUrl foto opcional
     * @param tipoDocumentoTexto tipo documento recibido como texto
     * @param numeroDocumento número de documento
     * @param primerNombre primer nombre
     * @param segundoNombre segundo nombre
     * @param primerApellido primer apellido
     * @param segundoApellido segundo apellido
     * @param generoTexto género
     * @param fechaNacimientoTexto fecha en formato yyyy-MM-dd
     * @param ciudadTexto ciudad
     * @param departamentoTexto departamento
     * @param estadoCivilTexto estado civil
     * @param ocupacion ocupación
     * @param epsTexto eps
     * @param telefono teléfono
     * @param email correo del paciente
     */
    public void registrarPaciente(int doctorId,
                                  String fotoUrl,
                                  String tipoDocumentoTexto,
                                  String numeroDocumento,
                                  String primerNombre,
                                  String segundoNombre,
                                  String primerApellido,
                                  String segundoApellido,
                                  String generoTexto,
                                  String fechaNacimientoTexto,
                                  String ciudadTexto,
                                  String departamentoTexto,
                                  String estadoCivilTexto,
                                  String ocupacion,
                                  String epsTexto,
                                  String telefono,
                                  String email) {

        Paciente paciente = construirPacienteValidado(
                0,
                doctorId,
                fotoUrl,
                tipoDocumentoTexto,
                numeroDocumento,
                primerNombre,
                segundoNombre,
                primerApellido,
                segundoApellido,
                generoTexto,
                fechaNacimientoTexto,
                ciudadTexto,
                departamentoTexto,
                estadoCivilTexto,
                ocupacion,
                epsTexto,
                telefono,
                email
        );

        Paciente existente = pacienteDAO.buscarPorDocumentoYDoctor(
                paciente.getNumeroDocumento(),
                doctorId
        );

        if (existente != null) {
            throw new IllegalArgumentException("Ya existe un paciente con ese documento para este doctor.");
        }

        pacienteDAO.insertar(paciente);
    }

    /**
     * Lista todos los pacientes del doctor autenticado.
     *
     * @param doctorId id del doctor
     * @return lista de pacientes
     */
    public java.util.List<Paciente> listarPacientesPorDoctor(int doctorId) {
        validarDoctorId(doctorId);
        return pacienteDAO.listarPorDoctor(doctorId);
    }

    /**
     * Busca un paciente por documento dentro del contexto del doctor.
     *
     * @param doctorId doctor autenticado
     * @param numeroDocumento documento a buscar
     * @return paciente encontrado
     */
    public Paciente buscarPacientePorDocumento(int doctorId, String numeroDocumento) {
        validarDoctorId(doctorId);

        String documentoLimpio = ValidacionUtil.textoObligatorio(numeroDocumento, "El número de documento");

        Paciente paciente = pacienteDAO.buscarPorDocumentoYDoctor(documentoLimpio, doctorId);

        if (paciente == null) {
            throw new IllegalArgumentException("No se encontró un paciente con ese documento.");
        }

        return paciente;
    }

    /**
     * Busca un paciente por id, validando el doctor dueño.
     *
     * @param pacienteId id del paciente
     * @param doctorId doctor autenticado
     * @return paciente encontrado
     */
    public Paciente obtenerPacientePorId(int pacienteId, int doctorId) {
        if (pacienteId <= 0) {
            throw new IllegalArgumentException("El id del paciente no es válido.");
        }

        validarDoctorId(doctorId);

        Paciente paciente = pacienteDAO.buscarPorIdYDoctor(pacienteId, doctorId);

        if (paciente == null) {
            throw new IllegalArgumentException("No se encontró el paciente solicitado.");
        }

        return paciente;
    }

    /**
     * Actualiza un paciente existente.
     */
    public void actualizarPaciente(int idPaciente,
                                   int doctorId,
                                   String fotoUrl,
                                   String tipoDocumentoTexto,
                                   String numeroDocumento,
                                   String primerNombre,
                                   String segundoNombre,
                                   String primerApellido,
                                   String segundoApellido,
                                   String generoTexto,
                                   String fechaNacimientoTexto,
                                   String ciudadTexto,
                                   String departamentoTexto,
                                   String estadoCivilTexto,
                                   String ocupacion,
                                   String epsTexto,
                                   String telefono,
                                   String email,
                                   String estado) {

        Paciente pacienteActualizado = construirPacienteValidado(
                idPaciente,
                doctorId,
                fotoUrl,
                tipoDocumentoTexto,
                numeroDocumento,
                primerNombre,
                segundoNombre,
                primerApellido,
                segundoApellido,
                generoTexto,
                fechaNacimientoTexto,
                ciudadTexto,
                departamentoTexto,
                estadoCivilTexto,
                ocupacion,
                epsTexto,
                telefono,
                email
        );

        String estadoLimpio = ValidacionUtil.textoObligatorio(estado, "El estado");
        pacienteActualizado.setEstado(estadoLimpio);

        Paciente existente = pacienteDAO.buscarPorDocumentoYDoctor(
                pacienteActualizado.getNumeroDocumento(),
                doctorId
        );

        if (existente != null && existente.getId() != idPaciente) {
            throw new IllegalArgumentException("Ya existe otro paciente con ese documento para este doctor.");
        }

        pacienteDAO.actualizar(pacienteActualizado);
    }

    /**
     * Elimina un paciente validando el doctor autenticado.
     *
     * @param pacienteId id del paciente
     * @param doctorId doctor autenticado
     */
    public void eliminarPaciente(int pacienteId, int doctorId) {
        if (pacienteId <= 0) {
            throw new IllegalArgumentException("El id del paciente no es válido.");
        }

        validarDoctorId(doctorId);
        pacienteDAO.eliminar(pacienteId, doctorId);
    }

    /**
     * Construye un objeto Paciente validado a partir de los datos recibidos.
     *
     * Esta es la parte más importante del service porque:
     * - limpia datos
     * - convierte tipos
     * - valida catálogos
     * - garantiza que no se envíe basura al DAO
     */
    private Paciente construirPacienteValidado(int idPaciente,
                                               int doctorId,
                                               String fotoUrl,
                                               String tipoDocumentoTexto,
                                               String numeroDocumento,
                                               String primerNombre,
                                               String segundoNombre,
                                               String primerApellido,
                                               String segundoApellido,
                                               String generoTexto,
                                               String fechaNacimientoTexto,
                                               String ciudadTexto,
                                               String departamentoTexto,
                                               String estadoCivilTexto,
                                               String ocupacion,
                                               String epsTexto,
                                               String telefono,
                                               String email) {

        validarDoctorId(doctorId);

        int tipoDocumento = ValidacionUtil.enteroPositivo(tipoDocumentoTexto, "El tipo de documento");
        int genero = ValidacionUtil.enteroPositivo(generoTexto, "El género");
        int ciudad = ValidacionUtil.enteroPositivo(ciudadTexto, "La ciudad");
        int departamento = ValidacionUtil.enteroPositivo(departamentoTexto, "El departamento");
        int estadoCivil = ValidacionUtil.enteroPositivo(estadoCivilTexto, "El estado civil");
        int eps = ValidacionUtil.enteroPositivo(epsTexto, "La EPS o aseguradora");

        if (tipoDocumentoDAO.buscarPorCodigo(tipoDocumento) == null) {
            throw new IllegalArgumentException("El tipo de documento seleccionado no es válido.");
        }

        if (generoDAO.buscarPorCodigo(genero) == null) {
            throw new IllegalArgumentException("El género seleccionado no es válido.");
        }

        if (departamentoDAO.buscarPorCodigo(departamento) == null) {
            throw new IllegalArgumentException("El departamento seleccionado no es válido.");
        }

        if (ciudadDAO.buscarPorCodigo(ciudad) == null) {
            throw new IllegalArgumentException("La ciudad seleccionada no es válida.");
        }

        if (estadoCivilDAO.buscarPorCodigo(estadoCivil) == null) {
            throw new IllegalArgumentException("El estado civil seleccionado no es válido.");
        }

        if (epsAseguradoraDAO.buscarPorCodigo(eps) == null) {
            throw new IllegalArgumentException("La EPS o aseguradora seleccionada no es válida.");
        }

        String documentoLimpio = ValidacionUtil.textoObligatorio(numeroDocumento, "El número de documento");
        String primerNombreLimpio = ValidacionUtil.textoObligatorio(primerNombre, "El primer nombre");
        String primerApellidoLimpio = ValidacionUtil.textoObligatorio(primerApellido, "El primer apellido");
        String telefonoLimpio = ValidacionUtil.textoObligatorio(telefono, "El teléfono");
        String emailLimpio = ValidacionUtil.validarCorreo(email);

        Date fechaNacimiento = convertirFecha(fechaNacimientoTexto);

        Paciente paciente = new Paciente();
        paciente.setId(idPaciente);
        paciente.setDoctorId(doctorId);
        paciente.setFotoUrl(fotoUrl == null || fotoUrl.trim().isEmpty() ? null : fotoUrl.trim());
        paciente.setTipoDocumento(tipoDocumento);
        paciente.setNumeroDocumento(documentoLimpio);
        paciente.setPrimerNombre(primerNombreLimpio);
        paciente.setSegundoNombre(segundoNombre == null || segundoNombre.trim().isEmpty() ? null : segundoNombre.trim());
        paciente.setPrimerApellido(primerApellidoLimpio);
        paciente.setSegundoApellido(segundoApellido == null || segundoApellido.trim().isEmpty() ? null : segundoApellido.trim());
        paciente.setGenero(genero);
        paciente.setFechaNacimiento(fechaNacimiento);
        paciente.setCiudad(ciudad);
        paciente.setDepartamento(departamento);
        paciente.setEstadoCivil(estadoCivil);
        paciente.setOcupacion(ocupacion == null || ocupacion.trim().isEmpty() ? null : ocupacion.trim());
        paciente.setEpsAseguradora(eps);
        paciente.setTelefono(telefonoLimpio);
        paciente.setEmail(emailLimpio);
        paciente.setEstado("ACTIVO");

        return paciente;
    }

    /**
     * Convierte un texto a java.sql.Date.
     *
     * @param fechaTexto fecha en formato yyyy-MM-dd
     * @return fecha convertida
     */
    private Date convertirFecha(String fechaTexto) {
        String fechaLimpia = ValidacionUtil.textoObligatorio(fechaTexto, "La fecha de nacimiento");

        try {
            return Date.valueOf(fechaLimpia);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("La fecha de nacimiento no tiene un formato válido.");
        }
    }

    /**
     * Valida el doctor autenticado.
     *
     * @param doctorId id del doctor
     */
    private void validarDoctorId(int doctorId) {
        if (doctorId <= 0) {
            throw new IllegalArgumentException("El doctor autenticado no es válido.");
        }
    }
}