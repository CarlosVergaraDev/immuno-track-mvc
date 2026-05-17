package com.mycompany.immunotrack.servlet.medicamento;

import com.mycompany.immunotrack.modelo.auth.Doctor;
import com.mycompany.immunotrack.modelo.medicamento.Medicamento;
import com.mycompany.immunotrack.modelo.paciente.Paciente;
import com.mycompany.immunotrack.service.MedicamentoService;
import com.mycompany.immunotrack.service.PacienteService;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

/**
 * Controlador principal del módulo de Medicamentos.
 *
 * Responsabilidad:
 * - Recibir las acciones del módulo de medicamentos.
 * - Validar que exista una sesión activa.
 * - Verificar que el paciente pertenezca al doctor autenticado.
 * - Registrar, listar, editar y eliminar medicamentos.
 * - Cargar catálogos necesarios para el formulario.
 *
 * Este Servlet mantiene la arquitectura MVC del proyecto:
 * - JSP: vista.
 * - Servlet: controlador.
 * - Service: reglas de negocio.
 * - DAO: acceso a MySQL.
 */
@WebServlet("/MedicamentoServlet")
public class MedicamentoServlet extends HttpServlet {

    private final MedicamentoService medicamentoService = new MedicamentoService();
    private final PacienteService pacienteService = new PacienteService();

    /**
     * Atiende solicitudes GET.
     *
     * Se usa para:
     * - abrir la pestaña Medicina;
     * - cargar un medicamento en modo edición;
     * - eliminar un medicamento.
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        response.setContentType("text/html;charset=UTF-8");

        String accion = obtenerParametro(request, "accion", "ver");

        try {
            Doctor doctorSesion = obtenerDoctorSesion(request, response);

            if (doctorSesion == null) {
                return;
            }

            switch (accion) {
                case "ver":
                    mostrarMedicamentos(request, response, doctorSesion, null, null);
                    break;

                case "editar":
                    mostrarFormularioEdicion(request, response, doctorSesion);
                    break;

                case "eliminar":
                    eliminarMedicamento(request, response, doctorSesion);
                    break;

                default:
                    mostrarMedicamentos(request, response, doctorSesion, null, "Acción de medicamento no reconocida.");
                    break;
            }

        } catch (IllegalArgumentException e) {
            redirigirAlMenu(response, request);
        } catch (RuntimeException e) {
            redirigirAlMenu(response, request);
        }
    }

    /**
     * Atiende solicitudes POST.
     *
     * Se usa para:
     * - registrar un medicamento;
     * - actualizar un medicamento existente.
     */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        response.setContentType("text/html;charset=UTF-8");

        String accion = obtenerParametro(request, "accion", "");

        Doctor doctorSesion = null;

        try {
            doctorSesion = obtenerDoctorSesion(request, response);

            if (doctorSesion == null) {
                return;
            }

            switch (accion) {
                case "guardar":
                    guardarMedicamento(request, response, doctorSesion);
                    break;

                case "actualizar":
                    actualizarMedicamento(request, response, doctorSesion);
                    break;

                default:
                    mostrarMedicamentos(request, response, doctorSesion, null, "Acción de guardado no reconocida.");
                    break;
            }

        } catch (IllegalArgumentException e) {
            if (doctorSesion != null) {
                mostrarMedicamentos(request, response, doctorSesion, null, e.getMessage());
            } else {
                response.sendRedirect(request.getContextPath() + "/AuthServlet?accion=login");
            }

        } catch (RuntimeException e) {
            if (doctorSesion != null) {
                mostrarMedicamentos(request, response, doctorSesion, null, "Ocurrió un error al guardar el medicamento.");
            } else {
                response.sendRedirect(request.getContextPath() + "/AuthServlet?accion=login");
            }
        }
    }

    /**
     * Carga la pantalla principal de Medicamentos.
     *
     * Esta vista recibe:
     * - paciente seleccionado;
     * - lista lateral de pacientes;
     * - lista de medicamentos del paciente;
     * - catálogos para los selects;
     * - medicamento en edición, si aplica;
     * - mensaje de error, si aplica.
     */
    private void mostrarMedicamentos(HttpServletRequest request, HttpServletResponse response,
                                     Doctor doctorSesion, Medicamento medicamentoEdicion,
                                     String mensajeError)
            throws ServletException, IOException {

        int idPaciente = obtenerIdPaciente(request);

        /*
            Se valida que el paciente pertenezca al doctor autenticado.
            Esto evita que se consulte información clínica ajena manipulando la URL.
        */
        Paciente paciente = pacienteService.obtenerPacientePorId(idPaciente, doctorSesion.getId());

        request.setAttribute("paciente", paciente);
        request.setAttribute("listaPacientes", pacienteService.listarPacientesPorDoctor(doctorSesion.getId()));

        request.setAttribute("listaMedicamentos", medicamentoService.listarMedicamentosPorPaciente(idPaciente));

        request.setAttribute("listaPresentaciones", medicamentoService.listarPresentaciones());
        request.setAttribute("listaUnidadesConcentracion", medicamentoService.listarUnidadesConcentracion());
        request.setAttribute("listaUnidadesFrecuencia", medicamentoService.listarUnidadesFrecuencia());

        if (medicamentoEdicion != null) {
            request.setAttribute("medicamentoEdicion", medicamentoEdicion);
        }

        if (mensajeError != null && !mensajeError.trim().isEmpty()) {
            request.setAttribute("mensajeError", mensajeError);
        }

        request.getRequestDispatcher("/WEB-INF/views/medicamento/medicina.jsp").forward(request, response);
    }

    /**
     * Abre la vista de medicamentos con un registro cargado en modo edición.
     */
    private void mostrarFormularioEdicion(HttpServletRequest request, HttpServletResponse response,
                                          Doctor doctorSesion)
            throws ServletException, IOException {

        int idPaciente = obtenerIdPaciente(request);
        validarPacienteDelDoctor(idPaciente, doctorSesion.getId());

        int idMedicamento = convertirEntero(
                request.getParameter("idMedicamento"),
                "El identificador del medicamento no es válido."
        );

        Medicamento medicamentoEdicion = medicamentoService.obtenerMedicamentoPorId(idMedicamento, idPaciente);

        mostrarMedicamentos(request, response, doctorSesion, medicamentoEdicion, null);
    }

    /**
     * Registra un medicamento nuevo para el paciente seleccionado.
     */
    private void guardarMedicamento(HttpServletRequest request, HttpServletResponse response,
                                    Doctor doctorSesion)
            throws IOException {

        int idPaciente = obtenerIdPaciente(request);
        validarPacienteDelDoctor(idPaciente, doctorSesion.getId());

        medicamentoService.registrarMedicamento(
                idPaciente,
                request.getParameter("nombreMedicamento"),
                request.getParameter("presentacion"),
                request.getParameter("concentracionValor"),
                request.getParameter("concentracionUnidad"),
                request.getParameter("cantidadPrincipal"),
                request.getParameter("frecuenciaValor"),
                request.getParameter("frecuenciaUnidad"),
                request.getParameter("observaciones")
        );

        redirigirMedicamentos(response, request, idPaciente);
    }

    /**
     * Actualiza un medicamento existente.
     */
    private void actualizarMedicamento(HttpServletRequest request, HttpServletResponse response,
                                       Doctor doctorSesion)
            throws IOException {

        int idPaciente = obtenerIdPaciente(request);
        validarPacienteDelDoctor(idPaciente, doctorSesion.getId());

        int idMedicamento = convertirEntero(
                request.getParameter("idMedicamento"),
                "El identificador del medicamento no es válido."
        );

        medicamentoService.actualizarMedicamento(
                idMedicamento,
                idPaciente,
                request.getParameter("nombreMedicamento"),
                request.getParameter("presentacion"),
                request.getParameter("concentracionValor"),
                request.getParameter("concentracionUnidad"),
                request.getParameter("cantidadPrincipal"),
                request.getParameter("frecuenciaValor"),
                request.getParameter("frecuenciaUnidad"),
                request.getParameter("observaciones"),
                request.getParameter("estado")
        );

        redirigirMedicamentos(response, request, idPaciente);
    }

    /**
     * Elimina un medicamento del paciente seleccionado.
     */
    private void eliminarMedicamento(HttpServletRequest request, HttpServletResponse response,
                                     Doctor doctorSesion)
            throws IOException {

        int idPaciente = obtenerIdPaciente(request);
        validarPacienteDelDoctor(idPaciente, doctorSesion.getId());

        int idMedicamento = convertirEntero(
                request.getParameter("idMedicamento"),
                "El identificador del medicamento no es válido."
        );

        medicamentoService.eliminarMedicamento(idMedicamento, idPaciente);

        redirigirMedicamentos(response, request, idPaciente);
    }

    /**
     * Obtiene el doctor autenticado desde la sesión.
     */
    private Doctor obtenerDoctorSesion(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute("doctorSesion") == null) {
            response.sendRedirect(request.getContextPath() + "/AuthServlet?accion=login");
            return null;
        }

        return (Doctor) session.getAttribute("doctorSesion");
    }

    /**
     * Valida que el paciente exista y pertenezca al doctor autenticado.
     */
    private void validarPacienteDelDoctor(int idPaciente, int doctorId) {
        pacienteService.obtenerPacientePorId(idPaciente, doctorId);
    }

    /**
     * Obtiene el id del paciente desde el request.
     *
     * Se acepta idPaciente como nombre principal.
     * También se acepta id como respaldo por compatibilidad con enlaces anteriores.
     */
    private int obtenerIdPaciente(HttpServletRequest request) {
        String idPacienteTexto = request.getParameter("idPaciente");

        if (idPacienteTexto == null || idPacienteTexto.trim().isEmpty()) {
            idPacienteTexto = request.getParameter("id");
        }

        return convertirEntero(idPacienteTexto, "El identificador del paciente no es válido.");
    }

    /**
     * Convierte un texto a entero con mensaje funcional controlado.
     */
    private int convertirEntero(String valor, String mensajeError) {
        try {
            return Integer.parseInt(valor);
        } catch (NumberFormatException | NullPointerException e) {
            throw new IllegalArgumentException(mensajeError);
        }
    }

    /**
     * Retorna un parámetro del request o un valor por defecto.
     */
    private String obtenerParametro(HttpServletRequest request, String nombre, String valorPorDefecto) {
        String valor = request.getParameter(nombre);
        return valor != null && !valor.trim().isEmpty() ? valor : valorPorDefecto;
    }

    /**
     * Redirige nuevamente a la pestaña Medicina del paciente.
     */
    private void redirigirMedicamentos(HttpServletResponse response, HttpServletRequest request, int idPaciente)
            throws IOException {

        response.sendRedirect(request.getContextPath()
                + "/MedicamentoServlet?accion=ver&idPaciente=" + idPaciente);
    }

    /**
     * Redirige al menú principal cuando no es posible continuar.
     */
    private void redirigirAlMenu(HttpServletResponse response, HttpServletRequest request)
            throws IOException {

        response.sendRedirect(request.getContextPath() + "/PacienteServlet?accion=menu");
    }
}