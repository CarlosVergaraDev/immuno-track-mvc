package com.mycompany.immunotrack.servlet.paciente;

import com.mycompany.immunotrack.modelo.auth.Doctor;
import com.mycompany.immunotrack.modelo.paciente.Paciente;
import com.mycompany.immunotrack.service.CatalogoService;
import com.mycompany.immunotrack.service.PacienteService;
import com.mycompany.immunotrack.util.RequestUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.List;

/**
 * Servlet principal del módulo de pacientes.
 *
 * Función dentro del patrón MVC:
 * - Recibe las solicitudes HTTP relacionadas con pacientes.
 * - Interpreta la acción solicitada por el usuario.
 * - Delega la lógica de negocio a PacienteService.
 * - Carga catálogos mediante CatalogoService.
 * - Redirige o reenvía hacia las vistas JSP correspondientes.
 *
 * En esta versión se utiliza una vista reutilizable:
 * - registro-paciente.jsp
 *
 * Esa misma JSP cubre:
 * - nuevo paciente
 * - visualización de paciente
 * - edición de paciente
 */
@WebServlet("/PacienteServlet")
public class PacienteServlet extends HttpServlet {

    /**
     * Servicio encargado de las reglas de negocio del paciente.
     */
    private final PacienteService pacienteService = new PacienteService();

    /**
     * Servicio encargado de cargar catálogos para los formularios.
     */
    private final CatalogoService catalogoService = new CatalogoService();

    /**
     * Procesa solicitudes GET.
     *
     * Acciones principales:
     * - menu
     * - listar
     * - nuevo
     * - ver
     * - editar
     * - eliminar
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        response.setContentType("text/html;charset=UTF-8");

        String accion = RequestUtil.param(request, "accion");

        if (accion.isEmpty()) {
            accion = "menu";
        }

        try {
            switch (accion) {
                case "menu":
                    mostrarMenu(request, response);
                    break;

                case "listar":
                    mostrarMenu(request, response);
                    break;

                case "nuevo":
                    mostrarFormularioNuevo(request, response);
                    break;

                case "ver":
                    verPaciente(request, response);
                    break;

                case "editar":
                    mostrarFormularioEdicion(request, response);
                    break;

                case "eliminar":
                    eliminarPaciente(request, response);
                    break;

                default:
                    mostrarMenu(request, response);
                    break;
            }

        } catch (IllegalArgumentException e) {
            manejarErrorGet(request, response, e.getMessage());
        }
    }

    /**
     * Procesa solicitudes POST.
     *
     * Acciones principales:
     * - guardar
     * - buscarPorDocumento
     * - actualizar
     */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        response.setContentType("text/html;charset=UTF-8");

        String accion = RequestUtil.param(request, "accion");

        try {
            switch (accion) {
                case "guardar":
                    guardarPaciente(request, response);
                    break;

                case "buscarPorDocumento":
                    buscarPorDocumento(request, response);
                    break;

                case "actualizar":
                    actualizarPaciente(request, response);
                    break;

                default:
                    response.sendRedirect(request.getContextPath() + "/PacienteServlet?accion=menu");
                    break;
            }

        } catch (IllegalArgumentException e) {
            manejarErrorPost(request, response, accion, e.getMessage());
        }
    }

    /**
     * Muestra el menú principal del sistema.
     *
     * En esta pantalla se carga:
     * - doctor autenticado desde sesión
     * - lista lateral de pacientes
     * - área de trabajo inicial
     */
    private void mostrarMenu(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        Doctor doctorSesion = obtenerDoctorSesion(request);

        List<Paciente> lista = pacienteService.listarPacientesPorDoctor(doctorSesion.getId());
        request.setAttribute("listaPacientes", lista);

        request.getRequestDispatcher("/WEB-INF/views/paciente/menu.jsp").forward(request, response);
    }

    /**
     * Abre el formulario de nuevo paciente.
     *
     * Esta acción usa registro-paciente.jsp sin objeto paciente,
     * por lo tanto la vista entiende que está en modo nuevo.
     */
    private void mostrarFormularioNuevo(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        Doctor doctorSesion = obtenerDoctorSesion(request);

        cargarCatalogosPaciente(request);
        cargarListaPacientes(request, doctorSesion.getId());

        request.getRequestDispatcher("/WEB-INF/views/paciente/registro-paciente.jsp").forward(request, response);
    }

    /**
     * Abre el registro de un paciente ya creado.
     *
     * La misma JSP se usa en modo vista:
     * - campos deshabilitados
     * - botones Eliminar / Editar / Guardar deshabilitado
     */
    private void verPaciente(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        Doctor doctorSesion = obtenerDoctorSesion(request);
        int idPaciente = RequestUtil.paramInt(request, "id");

        Paciente paciente = pacienteService.obtenerPacientePorId(idPaciente, doctorSesion.getId());

        request.setAttribute("paciente", paciente);

        cargarCatalogosPaciente(request);
        cargarListaPacientes(request, doctorSesion.getId());

        request.getRequestDispatcher("/WEB-INF/views/paciente/registro-paciente.jsp").forward(request, response);
    }

    /**
     * Abre el formulario de edición de paciente.
     *
     * La vista recibe:
     * - el paciente cargado
     * - modoEdicion = true
     *
     * Con eso la JSP habilita los campos y permite guardar cambios.
     */
    private void mostrarFormularioEdicion(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        Doctor doctorSesion = obtenerDoctorSesion(request);
        int idPaciente = RequestUtil.paramInt(request, "id");

        Paciente paciente = pacienteService.obtenerPacientePorId(idPaciente, doctorSesion.getId());

        request.setAttribute("paciente", paciente);
        request.setAttribute("modoEdicion", true);

        cargarCatalogosPaciente(request);
        cargarListaPacientes(request, doctorSesion.getId());

        request.getRequestDispatcher("/WEB-INF/views/paciente/registro-paciente.jsp").forward(request, response);
    }

    /**
     * Registra un nuevo paciente.
     *
     * Los datos se reciben desde registro-paciente.jsp.
     * La validación principal queda en PacienteService.
     */
    private void guardarPaciente(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        Doctor doctorSesion = obtenerDoctorSesion(request);

        pacienteService.registrarPaciente(
                doctorSesion.getId(),
                RequestUtil.param(request, "fotoUrl"),
                RequestUtil.param(request, "tipoDocumento"),
                RequestUtil.param(request, "numeroDocumento"),
                RequestUtil.param(request, "primerNombre"),
                RequestUtil.param(request, "segundoNombre"),
                RequestUtil.param(request, "primerApellido"),
                RequestUtil.param(request, "segundoApellido"),
                RequestUtil.param(request, "genero"),
                RequestUtil.param(request, "fechaNacimiento"),
                RequestUtil.param(request, "ciudad"),
                RequestUtil.param(request, "departamento"),
                RequestUtil.param(request, "estadoCivil"),
                RequestUtil.param(request, "ocupacion"),
                RequestUtil.param(request, "epsAseguradora"),
                RequestUtil.param(request, "telefono"),
                RequestUtil.param(request, "email")
        );

        /*
         * Después de guardar se vuelve al menú.
         * Allí se recarga la lista lateral de pacientes.
         */
        response.sendRedirect(request.getContextPath() + "/PacienteServlet?accion=menu");
    }

    /**
     * Busca un paciente por número de documento.
     *
     * Si lo encuentra, redirige a la vista del paciente cargado.
     */
    private void buscarPorDocumento(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        Doctor doctorSesion = obtenerDoctorSesion(request);

        Paciente paciente = pacienteService.buscarPacientePorDocumento(
                doctorSesion.getId(),
                RequestUtil.param(request, "numeroDocumento")
        );

        response.sendRedirect(request.getContextPath() + "/PacienteServlet?accion=ver&id=" + paciente.getId());
    }

    /**
     * Actualiza los datos de un paciente existente.
     *
     * La acción conserva el contexto del doctor autenticado
     * para evitar modificar registros que no pertenecen a su cuenta.
     */
    private void actualizarPaciente(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        Doctor doctorSesion = obtenerDoctorSesion(request);

        int idPaciente = RequestUtil.paramInt(request, "idPaciente");

        String estado = RequestUtil.param(request, "estado");
        if (estado.isEmpty()) {
            estado = "ACTIVO";
        }

        pacienteService.actualizarPaciente(
                idPaciente,
                doctorSesion.getId(),
                RequestUtil.param(request, "fotoUrl"),
                RequestUtil.param(request, "tipoDocumento"),
                RequestUtil.param(request, "numeroDocumento"),
                RequestUtil.param(request, "primerNombre"),
                RequestUtil.param(request, "segundoNombre"),
                RequestUtil.param(request, "primerApellido"),
                RequestUtil.param(request, "segundoApellido"),
                RequestUtil.param(request, "genero"),
                RequestUtil.param(request, "fechaNacimiento"),
                RequestUtil.param(request, "ciudad"),
                RequestUtil.param(request, "departamento"),
                RequestUtil.param(request, "estadoCivil"),
                RequestUtil.param(request, "ocupacion"),
                RequestUtil.param(request, "epsAseguradora"),
                RequestUtil.param(request, "telefono"),
                RequestUtil.param(request, "email"),
                estado
        );

        /*
         * Después de actualizar se vuelve al registro cargado del paciente.
         */
        response.sendRedirect(request.getContextPath() + "/PacienteServlet?accion=ver&id=" + idPaciente);
    }

    /**
     * Elimina un paciente.
     *
     * La eliminación se valida por doctor autenticado desde el service/DAO.
     */
    private void eliminarPaciente(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        Doctor doctorSesion = obtenerDoctorSesion(request);
        int idPaciente = RequestUtil.paramInt(request, "id");

        pacienteService.eliminarPaciente(idPaciente, doctorSesion.getId());

        response.sendRedirect(request.getContextPath() + "/PacienteServlet?accion=menu");
    }

    /**
     * Carga los catálogos necesarios para el formulario del paciente.
     *
     * Estos datos alimentan los select:
     * - tipo de documento
     * - género
     * - departamento
     * - ciudad
     * - estado civil
     * - EPS / aseguradora
     */
    private void cargarCatalogosPaciente(HttpServletRequest request) {
        request.setAttribute("listaTiposDocumento", catalogoService.listarTiposDocumento());
        request.setAttribute("listaGeneros", catalogoService.listarGeneros());
        request.setAttribute("listaDepartamentos", catalogoService.listarDepartamentos());
        request.setAttribute("listaCiudades", catalogoService.listarCiudades());
        request.setAttribute("listaEstadosCiviles", catalogoService.listarEstadosCiviles());
        request.setAttribute("listaEpsAseguradoras", catalogoService.listarEpsAseguradoras());
    }

    /**
     * Carga la lista lateral de pacientes.
     *
     * Se usa en menú, registro, vista y edición para mantener
     * la navegación lateral siempre disponible.
     */
    private void cargarListaPacientes(HttpServletRequest request, int doctorId) {
        List<Paciente> lista = pacienteService.listarPacientesPorDoctor(doctorId);
        request.setAttribute("listaPacientes", lista);
    }

    /**
     * Recupera el doctor autenticado desde la sesión.
     *
     * Si no existe sesión válida, se lanza una excepción controlada.
     * En condiciones normales, AuthFilter evita que esto ocurra.
     */
    private Doctor obtenerDoctorSesion(HttpServletRequest request) {
        HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute("doctorSesion") == null) {
            throw new IllegalArgumentException("No existe una sesión válida del doctor.");
        }

        return (Doctor) session.getAttribute("doctorSesion");
    }

    /**
     * Maneja errores ocurridos durante acciones GET.
     *
     * En vez de dejar la pantalla vacía, vuelve al menú con la lista
     * de pacientes y muestra el mensaje de error.
     */
    private void manejarErrorGet(HttpServletRequest request,
                                 HttpServletResponse response,
                                 String mensajeError)
            throws ServletException, IOException {

        request.setAttribute("mensajeError", mensajeError);

        Doctor doctorSesion = obtenerDoctorSesion(request);
        cargarListaPacientes(request, doctorSesion.getId());

        request.getRequestDispatcher("/WEB-INF/views/paciente/menu.jsp").forward(request, response);
    }

    /**
     * Maneja errores ocurridos durante acciones POST.
     *
     * Para guardar y actualizar:
     * - recarga catálogos
     * - conserva los parámetros enviados en el request
     * - regresa al formulario
     *
     * Para búsqueda:
     * - vuelve al menú con mensaje de error
     */
    private void manejarErrorPost(HttpServletRequest request,
                                  HttpServletResponse response,
                                  String accion,
                                  String mensajeError)
            throws ServletException, IOException {

        request.setAttribute("mensajeError", mensajeError);

        Doctor doctorSesion = obtenerDoctorSesion(request);

        if ("guardar".equals(accion)) {
            cargarCatalogosPaciente(request);
            cargarListaPacientes(request, doctorSesion.getId());

            request.getRequestDispatcher("/WEB-INF/views/paciente/registro-paciente.jsp").forward(request, response);
            return;
        }

        if ("actualizar".equals(accion)) {
            int idPaciente = RequestUtil.paramInt(request, "idPaciente");

            Paciente paciente = pacienteService.obtenerPacientePorId(idPaciente, doctorSesion.getId());

            request.setAttribute("paciente", paciente);
            request.setAttribute("modoEdicion", true);

            cargarCatalogosPaciente(request);
            cargarListaPacientes(request, doctorSesion.getId());

            request.getRequestDispatcher("/WEB-INF/views/paciente/registro-paciente.jsp").forward(request, response);
            return;
        }

        cargarListaPacientes(request, doctorSesion.getId());
        request.getRequestDispatcher("/WEB-INF/views/paciente/menu.jsp").forward(request, response);
    }
}