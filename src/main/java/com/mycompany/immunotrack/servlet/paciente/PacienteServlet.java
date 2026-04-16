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
 * Servlet principal del módulo paciente.
 *
 * Responsabilidad:
 * - mostrar menú interno con pacientes
 * - abrir formulario de nuevo paciente
 * - guardar paciente
 * - listar pacientes del doctor autenticado
 * - buscar paciente por documento
 * - abrir perfil de paciente
 * - editar paciente
 * - actualizar paciente
 * - eliminar paciente
 *
 * Importante:
 * - este servlet asume que la sesión ya fue validada por AuthFilter
 * - trabaja siempre bajo el contexto del doctor autenticado
 */
@WebServlet("/PacienteServlet")
public class PacienteServlet extends HttpServlet {

    private final PacienteService pacienteService = new PacienteService();
    private final CatalogoService catalogoService = new CatalogoService();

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
                    listarPacientes(request, response);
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
            manejarErrorGet(request, response, accion, e.getMessage());
        }
    }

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
     * Muestra el menú interno del módulo paciente.
     *
     * En esta primera versión del flujo, el menú también carga la lista
     * de pacientes del doctor para alimentar la navegación lateral futura.
     */
    private void mostrarMenu(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        Doctor doctorSesion = obtenerDoctorSesion(request);
        List<Paciente> lista = pacienteService.listarPacientesPorDoctor(doctorSesion.getId());

        request.setAttribute("listaPacientes", lista);
        request.getRequestDispatcher("/WEB-INF/views/paciente/menu.jsp").forward(request, response);
    }

    /**
     * Muestra una vista de listado más explícita de pacientes.
     *
     * Aunque el menú interno también puede contener pacientes en sidebar,
     * esta acción deja listo el caso de uso de listado formal.
     */
    private void listarPacientes(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        Doctor doctorSesion = obtenerDoctorSesion(request);
        List<Paciente> lista = pacienteService.listarPacientesPorDoctor(doctorSesion.getId());

        request.setAttribute("listaPacientes", lista);
        request.getRequestDispatcher("/WEB-INF/views/paciente/lista-pacientes.jsp").forward(request, response);
    }

    /**
     * Muestra el formulario de nuevo paciente.
     *
     * Aquí se cargan todos los catálogos necesarios para poblar los combos.
     */
    private void mostrarFormularioNuevo(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        cargarCatalogosPaciente(request);
        request.getRequestDispatcher("/WEB-INF/views/paciente/registro-paciente.jsp").forward(request, response);
    }

    /**
     * Abre el perfil o vista de detalle de un paciente específico.
     */
    private void verPaciente(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        Doctor doctorSesion = obtenerDoctorSesion(request);
        int idPaciente = RequestUtil.paramInt(request, "id");

        Paciente paciente = pacienteService.obtenerPacientePorId(idPaciente, doctorSesion.getId());

        request.setAttribute("paciente", paciente);
        request.getRequestDispatcher("/WEB-INF/views/paciente/perfil-paciente.jsp").forward(request, response);
    }

    /**
     * Muestra el formulario de edición del paciente.
     *
     * En esta fase reutilizamos la misma JSP de registro para edición,
     * cargándola con el paciente existente y los catálogos.
     */
    private void mostrarFormularioEdicion(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        Doctor doctorSesion = obtenerDoctorSesion(request);
        int idPaciente = RequestUtil.paramInt(request, "id");

        Paciente paciente = pacienteService.obtenerPacientePorId(idPaciente, doctorSesion.getId());

        request.setAttribute("paciente", paciente);
        request.setAttribute("modoEdicion", true);
        cargarCatalogosPaciente(request);

        request.getRequestDispatcher("/WEB-INF/views/paciente/registro-paciente.jsp").forward(request, response);
    }

    /**
     * Procesa el guardado de un nuevo paciente.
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

        response.sendRedirect(request.getContextPath() + "/PacienteServlet?accion=listar");
    }

    /**
     * Procesa la búsqueda principal por documento/cédula.
     *
     * Si encuentra coincidencia, abre el perfil del paciente.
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
     * Procesa la actualización de un paciente existente.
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

        response.sendRedirect(request.getContextPath() + "/PacienteServlet?accion=ver&id=" + idPaciente);
    }

    /**
     * Procesa la eliminación de un paciente.
     */
    private void eliminarPaciente(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        Doctor doctorSesion = obtenerDoctorSesion(request);
        int idPaciente = RequestUtil.paramInt(request, "id");

        pacienteService.eliminarPaciente(idPaciente, doctorSesion.getId());

        response.sendRedirect(request.getContextPath() + "/PacienteServlet?accion=listar");
    }

    /**
     * Carga todos los catálogos que necesita el formulario del paciente.
     *
     * Esto evita repetir múltiples líneas de carga en varias acciones.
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
     * Recupera el doctor autenticado desde sesión.
     *
     * Si no existe, lanza una excepción controlada.
     */
    private Doctor obtenerDoctorSesion(HttpServletRequest request) {
        HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute("doctorSesion") == null) {
            throw new IllegalArgumentException("No existe una sesión válida del doctor.");
        }

        return (Doctor) session.getAttribute("doctorSesion");
    }

    /**
     * Manejo centralizado de errores en acciones GET.
     *
     * Esto deja las respuestas más ordenadas mientras aún no tenemos
     * todas las JSP finales completamente construidas.
     */
    private void manejarErrorGet(HttpServletRequest request,
                                 HttpServletResponse response,
                                 String accion,
                                 String mensajeError)
            throws ServletException, IOException {

        request.setAttribute("mensajeError", mensajeError);

        if ("nuevo".equals(accion) || "editar".equals(accion)) {
            cargarCatalogosPaciente(request);
            request.getRequestDispatcher("/WEB-INF/views/paciente/registro-paciente.jsp").forward(request, response);
            return;
        }

        Doctor doctorSesion = obtenerDoctorSesion(request);
        List<Paciente> lista = pacienteService.listarPacientesPorDoctor(doctorSesion.getId());
        request.setAttribute("listaPacientes", lista);

        request.getRequestDispatcher("/WEB-INF/views/paciente/menu.jsp").forward(request, response);
    }

    /**
     * Manejo centralizado de errores en acciones POST.
     *
     * En guardar/actualizar recargamos catálogos y devolvemos al formulario.
     * En búsqueda, regresamos al menú con la lista disponible.
     */
    private void manejarErrorPost(HttpServletRequest request,
                                  HttpServletResponse response,
                                  String accion,
                                  String mensajeError)
            throws ServletException, IOException {

        request.setAttribute("mensajeError", mensajeError);

        if ("guardar".equals(accion) || "actualizar".equals(accion)) {
            cargarCatalogosPaciente(request);
            request.getRequestDispatcher("/WEB-INF/views/paciente/registro-paciente.jsp").forward(request, response);
            return;
        }

        Doctor doctorSesion = obtenerDoctorSesion(request);
        List<Paciente> lista = pacienteService.listarPacientesPorDoctor(doctorSesion.getId());
        request.setAttribute("listaPacientes", lista);

        request.getRequestDispatcher("/WEB-INF/views/paciente/menu.jsp").forward(request, response);
    }
}