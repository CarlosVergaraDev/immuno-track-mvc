package com.mycompany.immunotrack.servlet.historia;

import com.mycompany.immunotrack.modelo.auth.Doctor;
import com.mycompany.immunotrack.modelo.paciente.Paciente;
import com.mycompany.immunotrack.service.HistoriaMedicaService;
import com.mycompany.immunotrack.service.PacienteService;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

/**
 * Controlador principal del módulo de Historia Médica.
 *
 * Responsabilidad:
 * - Recibir las acciones relacionadas con la historia clínica del paciente.
 * - Validar que exista una sesión activa.
 * - Verificar que el paciente consultado pertenezca al doctor autenticado.
 * - Delegar la lógica clínica a HistoriaMedicaService.
 * - Cargar la información necesaria para renderizar historia.jsp.
 *
 * Este Servlet mantiene la estructura MVC del proyecto:
 * - JSP: vista.
 * - Servlet: controlador.
 * - Service: reglas de negocio.
 * - DAO: persistencia en MySQL.
 */
@WebServlet("/HistoriaServlet")
public class HistoriaServlet extends HttpServlet {

    private final HistoriaMedicaService historiaService = new HistoriaMedicaService();
    private final PacienteService pacienteService = new PacienteService();

    /**
     * Atiende solicitudes GET.
     *
     * Se usa principalmente para:
     * - abrir la historia médica del paciente;
     * - eliminar registros específicos de la historia;
     * - volver a renderizar la vista actualizada.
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
                    mostrarHistoria(request, response, doctorSesion, null);
                    break;

                case "eliminarComorbilidad":
                    eliminarComorbilidad(request, response, doctorSesion);
                    break;

                case "eliminarAlergia":
                    eliminarAlergia(request, response, doctorSesion);
                    break;

                case "eliminarAntecedentePersonal":
                    eliminarAntecedentePersonal(request, response, doctorSesion);
                    break;

                case "eliminarAntecedenteFamiliar":
                    eliminarAntecedenteFamiliar(request, response, doctorSesion);
                    break;

                case "eliminarAntecedenteQuirurgico":
                    eliminarAntecedenteQuirurgico(request, response, doctorSesion);
                    break;

                case "eliminarHabito":
                    eliminarHabito(request, response, doctorSesion);
                    break;
                    
                case "eliminarDiagnosticoBase":
                    eliminarDiagnosticoBase(request, response, doctorSesion);
                    break;

                default:
                    mostrarHistoria(request, response, doctorSesion, "Acción de historia médica no reconocida.");
                    break;
            }

        } catch (IllegalArgumentException e) {
            redirigirAlMenuConError(response, request, e.getMessage());
        } catch (RuntimeException e) {
            redirigirAlMenuConError(response, request, "Ocurrió un error al procesar la historia médica.");
        }
    }

    
    
    
     /**
     * Elimina el diagnóstico base del paciente seleccionado.
     *
     * Antes de eliminar, se valida que el paciente pertenezca al doctor
     * autenticado para conservar la separación de información clínica.
     */
    private void eliminarDiagnosticoBase(HttpServletRequest request, HttpServletResponse response,
        Doctor doctorSesion)
        throws IOException {

        int idPaciente = obtenerIdPaciente(request);
        validarPacienteDelDoctor(idPaciente, doctorSesion.getId());

        int id = convertirEntero(request.getParameter("id"), "Identificador de diagnóstico base inválido.");
        historiaService.eliminarDiagnosticoBase(id);

        redirigirHistoria(response, request, idPaciente);
    }
    
    
    
    /**
     * Atiende solicitudes POST.
     *
     * Se usa para guardar o agregar información clínica:
     * - diagnóstico base;
     * - comorbilidades;
     * - alergias;
     * - antecedentes personales;
     * - antecedentes familiares;
     * - antecedentes quirúrgicos;
     * - hábitos y estilo de vida.
     */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        response.setContentType("text/html;charset=UTF-8");

        String accion = obtenerParametro(request, "accion", "");

        try {
            Doctor doctorSesion = obtenerDoctorSesion(request, response);

            if (doctorSesion == null) {
                return;
            }

            switch (accion) {
                case "guardarDiagnosticoBase":
                    guardarDiagnosticoBase(request, response, doctorSesion);
                    break;

                case "agregarComorbilidad":
                    agregarComorbilidad(request, response, doctorSesion);
                    break;

                case "agregarAlergia":
                    agregarAlergia(request, response, doctorSesion);
                    break;

                case "agregarAntecedentePersonal":
                    agregarAntecedentePersonal(request, response, doctorSesion);
                    break;

                case "agregarAntecedenteFamiliar":
                    agregarAntecedenteFamiliar(request, response, doctorSesion);
                    break;

                case "agregarAntecedenteQuirurgico":
                    agregarAntecedenteQuirurgico(request, response, doctorSesion);
                    break;

                case "agregarHabito":
                    agregarHabito(request, response, doctorSesion);
                    break;

                default:
                    mostrarHistoria(request, response, doctorSesion, "Acción de guardado no reconocida.");
                    break;
            }

        } catch (IllegalArgumentException e) {
            Doctor doctorSesion = (Doctor) request.getSession(false).getAttribute("doctorSesion");
            mostrarHistoria(request, response, doctorSesion, e.getMessage());

        } catch (RuntimeException e) {
            Doctor doctorSesion = (Doctor) request.getSession(false).getAttribute("doctorSesion");
            mostrarHistoria(request, response, doctorSesion, "Ocurrió un error al guardar la información clínica.");
        }
    }

    /**
     * Carga la pantalla principal de Historia Médica.
     *
     * Esta vista recibe:
     * - paciente seleccionado;
     * - lista lateral de pacientes;
     * - diagnóstico base;
     * - comorbilidades;
     * - alergias;
     * - antecedentes;
     * - hábitos.
     */
    private void mostrarHistoria(HttpServletRequest request, HttpServletResponse response,
                                 Doctor doctorSesion, String mensajeError)
            throws ServletException, IOException {

        int idPaciente = obtenerIdPaciente(request);

        /*
            Se valida que el paciente pertenezca al doctor autenticado.
            Esto evita que un doctor pueda abrir historias de pacientes ajenos
            manipulando manualmente la URL.
        */
        Paciente paciente = pacienteService.obtenerPacientePorId(idPaciente, doctorSesion.getId());

        request.setAttribute("paciente", paciente);
        request.setAttribute("listaPacientes", pacienteService.listarPacientesPorDoctor(doctorSesion.getId()));

        request.setAttribute("diagnosticoBase", historiaService.obtenerDiagnosticoBasePorPaciente(idPaciente));
        request.setAttribute("listaComorbilidades", historiaService.listarComorbilidadesPorPaciente(idPaciente));
        request.setAttribute("listaAlergias", historiaService.listarAlergiasPorPaciente(idPaciente));
        request.setAttribute("listaAntecedentesPersonales", historiaService.listarAntecedentesPersonalesPorPaciente(idPaciente));
        request.setAttribute("listaAntecedentesFamiliares", historiaService.listarAntecedentesFamiliaresPorPaciente(idPaciente));
        request.setAttribute("listaAntecedentesQuirurgicos", historiaService.listarAntecedentesQuirurgicosPorPaciente(idPaciente));
        request.setAttribute("listaHabitos", historiaService.listarHabitosEstiloVidaPorPaciente(idPaciente));

        if (mensajeError != null && !mensajeError.trim().isEmpty()) {
            request.setAttribute("mensajeError", mensajeError);
        }

        request.getRequestDispatcher("/WEB-INF/views/historia/historia.jsp").forward(request, response);
    }

    private void guardarDiagnosticoBase(HttpServletRequest request, HttpServletResponse response,
                                        Doctor doctorSesion)
            throws ServletException, IOException {

        int idPaciente = obtenerIdPaciente(request);
        validarPacienteDelDoctor(idPaciente, doctorSesion.getId());

        String nombreDiagnostico = request.getParameter("nombreDiagnostico");
        String observaciones = request.getParameter("observacionesDiagnostico");

        historiaService.guardarDiagnosticoBase(idPaciente, nombreDiagnostico, observaciones);

        redirigirHistoria(response, request, idPaciente);
    }

    private void agregarComorbilidad(HttpServletRequest request, HttpServletResponse response,
                                     Doctor doctorSesion)
            throws ServletException, IOException {

        int idPaciente = obtenerIdPaciente(request);
        validarPacienteDelDoctor(idPaciente, doctorSesion.getId());

        String nombreComorbilidad = request.getParameter("nombreComorbilidad");
        String observaciones = request.getParameter("observacionesComorbilidad");

        historiaService.agregarComorbilidad(idPaciente, nombreComorbilidad, observaciones);

        redirigirHistoria(response, request, idPaciente);
    }

    private void agregarAlergia(HttpServletRequest request, HttpServletResponse response,
                                Doctor doctorSesion)
            throws ServletException, IOException {

        int idPaciente = obtenerIdPaciente(request);
        validarPacienteDelDoctor(idPaciente, doctorSesion.getId());

        int tipoAlergia = convertirEntero(request.getParameter("tipoAlergia"), "Debe seleccionar un tipo de alergia.");
        String observaciones = request.getParameter("observacionesAlergia");

        historiaService.agregarAlergia(idPaciente, tipoAlergia, observaciones);

        redirigirHistoria(response, request, idPaciente);
    }

    private void agregarAntecedentePersonal(HttpServletRequest request, HttpServletResponse response,
                                            Doctor doctorSesion)
            throws ServletException, IOException {

        int idPaciente = obtenerIdPaciente(request);
        validarPacienteDelDoctor(idPaciente, doctorSesion.getId());

        int tipoAntecedente = convertirEntero(request.getParameter("tipoAntecedente"), "Debe seleccionar un tipo de antecedente personal.");
        String observaciones = request.getParameter("observacionesAntecedentePersonal");

        historiaService.agregarAntecedentePersonal(idPaciente, tipoAntecedente, observaciones);

        redirigirHistoria(response, request, idPaciente);
    }

    private void agregarAntecedenteFamiliar(HttpServletRequest request, HttpServletResponse response,
                                            Doctor doctorSesion)
            throws ServletException, IOException {

        int idPaciente = obtenerIdPaciente(request);
        validarPacienteDelDoctor(idPaciente, doctorSesion.getId());

        String vinculoConsanguineo = request.getParameter("vinculoConsanguineo");
        String observaciones = request.getParameter("observacionesAntecedenteFamiliar");

        historiaService.agregarAntecedenteFamiliar(idPaciente, vinculoConsanguineo, observaciones);

        redirigirHistoria(response, request, idPaciente);
    }

    private void agregarAntecedenteQuirurgico(HttpServletRequest request, HttpServletResponse response,
                                              Doctor doctorSesion)
            throws ServletException, IOException {

        int idPaciente = obtenerIdPaciente(request);
        validarPacienteDelDoctor(idPaciente, doctorSesion.getId());

        String tipoProcedimiento = request.getParameter("tipoProcedimiento");
        String observaciones = request.getParameter("observacionesAntecedenteQuirurgico");

        historiaService.agregarAntecedenteQuirurgico(idPaciente, tipoProcedimiento, observaciones);

        redirigirHistoria(response, request, idPaciente);
    }

    private void agregarHabito(HttpServletRequest request, HttpServletResponse response,
                               Doctor doctorSesion)
            throws ServletException, IOException {

        int idPaciente = obtenerIdPaciente(request);
        validarPacienteDelDoctor(idPaciente, doctorSesion.getId());

        int tipoHabito = convertirEntero(request.getParameter("tipoHabito"), "Debe seleccionar un tipo de hábito.");
        String observaciones = request.getParameter("observacionesHabito");

        historiaService.agregarHabitoEstiloVida(idPaciente, tipoHabito, observaciones);

        redirigirHistoria(response, request, idPaciente);
    }

    private void eliminarComorbilidad(HttpServletRequest request, HttpServletResponse response,
                                      Doctor doctorSesion)
            throws IOException {

        int idPaciente = obtenerIdPaciente(request);
        validarPacienteDelDoctor(idPaciente, doctorSesion.getId());

        int id = convertirEntero(request.getParameter("id"), "Identificador de comorbilidad inválido.");
        historiaService.eliminarComorbilidad(id);

        redirigirHistoria(response, request, idPaciente);
    }

    private void eliminarAlergia(HttpServletRequest request, HttpServletResponse response,
                                 Doctor doctorSesion)
            throws IOException {

        int idPaciente = obtenerIdPaciente(request);
        validarPacienteDelDoctor(idPaciente, doctorSesion.getId());

        int id = convertirEntero(request.getParameter("id"), "Identificador de alergia inválido.");
        historiaService.eliminarAlergia(id);

        redirigirHistoria(response, request, idPaciente);
    }

    private void eliminarAntecedentePersonal(HttpServletRequest request, HttpServletResponse response,
                                             Doctor doctorSesion)
            throws IOException {

        int idPaciente = obtenerIdPaciente(request);
        validarPacienteDelDoctor(idPaciente, doctorSesion.getId());

        int id = convertirEntero(request.getParameter("id"), "Identificador de antecedente personal inválido.");
        historiaService.eliminarAntecedentePersonal(id);

        redirigirHistoria(response, request, idPaciente);
    }

    private void eliminarAntecedenteFamiliar(HttpServletRequest request, HttpServletResponse response,
                                             Doctor doctorSesion)
            throws IOException {

        int idPaciente = obtenerIdPaciente(request);
        validarPacienteDelDoctor(idPaciente, doctorSesion.getId());

        int id = convertirEntero(request.getParameter("id"), "Identificador de antecedente familiar inválido.");
        historiaService.eliminarAntecedenteFamiliar(id);

        redirigirHistoria(response, request, idPaciente);
    }

    private void eliminarAntecedenteQuirurgico(HttpServletRequest request, HttpServletResponse response,
                                               Doctor doctorSesion)
            throws IOException {

        int idPaciente = obtenerIdPaciente(request);
        validarPacienteDelDoctor(idPaciente, doctorSesion.getId());

        int id = convertirEntero(request.getParameter("id"), "Identificador de antecedente quirúrgico inválido.");
        historiaService.eliminarAntecedenteQuirurgico(id);

        redirigirHistoria(response, request, idPaciente);
    }

    private void eliminarHabito(HttpServletRequest request, HttpServletResponse response,
                                Doctor doctorSesion)
            throws IOException {

        int idPaciente = obtenerIdPaciente(request);
        validarPacienteDelDoctor(idPaciente, doctorSesion.getId());

        int id = convertirEntero(request.getParameter("id"), "Identificador de hábito inválido.");
        historiaService.eliminarHabitoEstiloVida(id);

        redirigirHistoria(response, request, idPaciente);
    }

    /**
     * Obtiene el doctor guardado en sesión.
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
     * Obtiene idPaciente desde el request.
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
     * Retorna un parámetro de request o un valor por defecto.
     */
    private String obtenerParametro(HttpServletRequest request, String nombre, String valorPorDefecto) {
        String valor = request.getParameter(nombre);
        return valor != null && !valor.trim().isEmpty() ? valor : valorPorDefecto;
    }

    /**
     * Redirige nuevamente a la historia médica del paciente.
     */
    private void redirigirHistoria(HttpServletResponse response, HttpServletRequest request, int idPaciente)
            throws IOException {

        response.sendRedirect(request.getContextPath()
                + "/HistoriaServlet?accion=ver&idPaciente=" + idPaciente);
    }

    /**
     * Redirige al menú cuando no es posible continuar en la historia médica.
     */
    private void redirigirAlMenuConError(HttpServletResponse response, HttpServletRequest request, String mensaje)
            throws IOException {

        response.sendRedirect(request.getContextPath() + "/PacienteServlet?accion=menu");
    }
}