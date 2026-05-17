<<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List" %>
<%@ page import="java.math.BigDecimal" %>
<%@ page import="com.mycompany.immunotrack.modelo.auth.Doctor" %>
<%@ page import="com.mycompany.immunotrack.modelo.paciente.Paciente" %>
<%@ page import="com.mycompany.immunotrack.modelo.medicamento.Medicamento" %>
<%@ page import="com.mycompany.immunotrack.modelo.catalogo.CatalogoItem" %>

<%!
    /*
        Escapa texto antes de imprimirlo en HTML.

        Esto protege la estructura de la página cuando los textos vienen
        desde formularios o desde la base de datos.
    */
    private String h(String value) {
        if (value == null) {
            return "";
        }

        return value
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;");
    }

    /*
        Convierte un BigDecimal en texto limpio para mostrarlo en inputs.
        Ejemplo: 500.00 -> 500
    */
    private String decimalTexto(BigDecimal value) {
        if (value == null) {
            return "";
        }

        return value.stripTrailingZeros().toPlainString();
    }
%>

<%
    /*
        Usuario autenticado.
    */
    Doctor doctorSesion = (Doctor) session.getAttribute("doctorSesion");

    /*
        Paciente seleccionado para gestionar medicamentos.
    */
    Paciente paciente = (Paciente) request.getAttribute("paciente");

    /*
        Lista lateral de pacientes del doctor autenticado.
    */
    List<Paciente> listaPacientes = (List<Paciente>) request.getAttribute("listaPacientes");

    /*
        Medicamentos registrados para el paciente.
    */
    List<Medicamento> listaMedicamentos = (List<Medicamento>) request.getAttribute("listaMedicamentos");

    /*
        Catálogos usados por el formulario.
    */
    List<CatalogoItem> listaPresentaciones = (List<CatalogoItem>) request.getAttribute("listaPresentaciones");
    List<CatalogoItem> listaUnidadesConcentracion = (List<CatalogoItem>) request.getAttribute("listaUnidadesConcentracion");
    List<CatalogoItem> listaUnidadesFrecuencia = (List<CatalogoItem>) request.getAttribute("listaUnidadesFrecuencia");

    /*
        Si existe medicamentoEdicion, la pantalla entra en modo edición.
        Si es null, la pantalla queda en modo registro.
    */
    Medicamento medicamentoEdicion = (Medicamento) request.getAttribute("medicamentoEdicion");
    boolean modoEdicion = medicamentoEdicion != null;

    /*
        Mensaje funcional de error enviado desde el Servlet.
    */
    String mensajeError = (String) request.getAttribute("mensajeError");

    /*
        Datos visuales del doctor para la barra superior.
    */
    String fotoDoctorDefault = "https://i.ibb.co/sp3ddZHQ/Gemini-Generated-Image-u0k4pfu0k4pfu0k4.png";
    String nombreDoctor = doctorSesion != null ? doctorSesion.getNombreCompleto() : "Doctor";

    /*
        Identificador del paciente actual.
    */
    int idPaciente = paciente != null ? paciente.getId() : 0;
%>

<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">

    <meta name="viewport" content="width=device-width, initial-scale=1.0">

    <title>IMT | Medicamentos</title>

    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="<%= request.getContextPath() %>/assets/css/app.css" rel="stylesheet">
</head>

<body>

<div class="imt-shell">

    <!-- Barra superior global -->
    <header class="imt-topbar">

        <div class="imt-brand imt-brand-lockup">
            <span class="imt-header-logo-box">
                <img
                    class="imt-header-logo"
                    src="https://i.ibb.co/6ckj3Z9S/700022db-4e5a-4b82-b949-ce860df45d62.png"
                    data-light-logo="https://i.ibb.co/6ckj3Z9S/700022db-4e5a-4b82-b949-ce860df45d62.png"
                    data-dark-logo="https://i.ibb.co/1txFTmX3/5a0a173a-1c18-4ccb-8f9d-2917505459b2.png"
                    alt="Logo Immuno Track"
                >
            </span>

            <span class="imt-brand-separator"></span>

            <div class="imt-brand-text">
                <h1 class="imt-brand-title">IMT</h1>
                <p class="imt-brand-subtitle">Portal Clínico</p>
            </div>
        </div>

        <div class="imt-top-actions">
            <div class="doctor-chip">
                <img src="<%= fotoDoctorDefault %>" alt="Foto del doctor">
                <span><%= h(nombreDoctor) %></span>
            </div>

            <button type="button" class="top-icon-btn" title="Modo oscuro">◐</button>
            <button type="button" class="top-icon-btn" title="Configuración">⚙</button>

            <a class="top-icon-btn logout-btn"
               href="<%= request.getContextPath() %>/AuthServlet?accion=logout"
               title="Cerrar sesión">
                ↪
            </a>
        </div>
    </header>

    <main class="imt-main">

        <!-- Sidebar lateral de pacientes -->
        <aside class="imt-sidebar">
            <div class="sidebar-content">
                <h2 class="sidebar-title">Pacientes</h2>

                <form class="patient-search"
                      method="post"
                      action="<%= request.getContextPath() %>/PacienteServlet">

                    <input type="hidden" name="accion" value="buscarPorDocumento">

                    <input
                        type="text"
                        class="form-control"
                        name="numeroDocumento"
                        placeholder="Cédula"
                        aria-label="Buscar paciente por cédula"
                        required
                    >

                    <button type="submit" title="Buscar">⌕</button>
                </form>

                <% if (listaPacientes != null && !listaPacientes.isEmpty()) { %>

                    <div class="patient-list">
                        <% for (Paciente item : listaPacientes) { %>
                            <a class="patient-item"
                               href="<%= request.getContextPath() %>/PacienteServlet?accion=ver&id=<%= item.getId() %>">

                                <span class="patient-dot"></span>
                                <span><%= h(item.getNombreCompleto()) %></span>
                            </a>
                        <% } %>
                    </div>

                <% } else { %>

                    <div class="patient-empty">
                        No hay pacientes registrados<br>
                        en la lista
                    </div>

                <% } %>
            </div>

            <div class="sidebar-footer">
                <a class="new-record-btn"
                   href="<%= request.getContextPath() %>/PacienteServlet?accion=nuevo">
                    <span>＋</span>
                    <span>Nuevo Registro</span>
                </a>
            </div>
        </aside>

        <!-- Área principal de Medicamentos -->
        <section class="workspace">
            <div class="patient-workspace-card">

                <!-- Cabecera reutilizable del paciente -->
                <jsp:include page="../paciente/paciente-header.jsp">
                    <jsp:param name="activeTab" value="medicina" />
                </jsp:include>

                <% if (mensajeError != null && !mensajeError.trim().isEmpty()) { %>
                    <div class="patient-form-alert">
                        <%= h(mensajeError) %>
                    </div>
                <% } %>

                <div class="clinical-module-intro">
                    <h3>Medicamentos</h3>
                    <p>
                        Registre los medicamentos asociados al paciente, incluyendo
                        presentación, concentración, frecuencia de uso, estado y observaciones clínicas.
                    </p>
                </div>

                <!-- Formulario principal -->
                <section class="clinical-section">
                    <div class="clinical-section-header">
                        <h4><%= modoEdicion ? "Editar medicamento" : "Registrar medicamento" %></h4>
                        <span><%= modoEdicion ? "Actualización" : "Nuevo registro" %></span>
                    </div>

                    <form method="post"
                          action="<%= request.getContextPath() %>/MedicamentoServlet"
                          class="clinical-form">

                        <input type="hidden" name="accion" value="<%= modoEdicion ? "actualizar" : "guardar" %>">
                        <input type="hidden" name="idPaciente" value="<%= idPaciente %>">

                        <% if (modoEdicion) { %>
                            <input type="hidden" name="idMedicamento" value="<%= medicamentoEdicion.getId() %>">
                        <% } %>

                        <div class="patient-form-grid">

                            <div class="patient-form-group">
                                <label for="nombreMedicamento">Medicamento</label>
                                <input id="nombreMedicamento"
                                       type="text"
                                       name="nombreMedicamento"
                                       value="<%= modoEdicion ? h(medicamentoEdicion.getNombreMedicamento()) : "" %>"
                                       placeholder="Ej: Hidroxicloroquina"
                                       required>
                            </div>

                            <div class="patient-form-group">
                                <label for="presentacion">Presentación</label>
                                <select id="presentacion" name="presentacion" required>
                                    <option value="">Seleccione</option>

                                    <% if (listaPresentaciones != null) {
                                           for (CatalogoItem item : listaPresentaciones) {
                                               boolean selected = modoEdicion && medicamentoEdicion.getPresentacion() == item.getCodigo();
                                    %>
                                        <option value="<%= item.getCodigo() %>" <%= selected ? "selected" : "" %>>
                                            <%= h(item.getNombre()) %>
                                        </option>
                                    <%     }
                                       } %>
                                </select>
                            </div>

                            <div class="patient-form-group">
                                <label for="concentracionValor">Concentración</label>
                                <input id="concentracionValor"
                                       type="number"
                                       step="0.01"
                                       min="0"
                                       name="concentracionValor"
                                       value="<%= modoEdicion ? decimalTexto(medicamentoEdicion.getConcentracionValor()) : "" %>"
                                       placeholder="Ej: 500"
                                       required>
                            </div>

                            <div class="patient-form-group">
                                <label for="concentracionUnidad">Unidad de concentración</label>
                                <select id="concentracionUnidad" name="concentracionUnidad" required>
                                    <option value="">Seleccione</option>

                                    <% if (listaUnidadesConcentracion != null) {
                                           for (CatalogoItem item : listaUnidadesConcentracion) {
                                               boolean selected = modoEdicion && medicamentoEdicion.getConcentracionUnidad() == item.getCodigo();
                                    %>
                                        <option value="<%= item.getCodigo() %>" <%= selected ? "selected" : "" %>>
                                            <%= h(item.getNombre()) %>
                                        </option>
                                    <%     }
                                       } %>
                                </select>
                            </div>

                            <div class="patient-form-group">
                                <label for="cantidadPrincipal">Cantidad principal</label>
                                <input id="cantidadPrincipal"
                                       type="number"
                                       step="0.01"
                                       min="0"
                                       name="cantidadPrincipal"
                                       value="<%= modoEdicion ? decimalTexto(medicamentoEdicion.getCantidadPrincipal()) : "" %>"
                                       placeholder="Ej: 1"
                                       required>
                            </div>

                            <div class="patient-form-group">
                                <label for="frecuenciaValor">Intervalo de frecuencia</label>
                                <input id="frecuenciaValor"
                                       type="number"
                                       min="1"
                                       name="frecuenciaValor"
                                       value="<%= modoEdicion ? medicamentoEdicion.getFrecuenciaValor() : "" %>"
                                       placeholder="Ej: 8"
                                       required>
                            </div>

                            <div class="patient-form-group">
                                <label for="frecuenciaUnidad">Unidad de frecuencia</label>
                                <select id="frecuenciaUnidad" name="frecuenciaUnidad" required>
                                    <option value="">Seleccione</option>

                                    <% if (listaUnidadesFrecuencia != null) {
                                           for (CatalogoItem item : listaUnidadesFrecuencia) {
                                               boolean selected = modoEdicion && medicamentoEdicion.getFrecuenciaUnidad() == item.getCodigo();
                                    %>
                                        <option value="<%= item.getCodigo() %>" <%= selected ? "selected" : "" %>>
                                            <%= h(item.getNombre()) %>
                                        </option>
                                    <%     }
                                       } %>
                                </select>
                            </div>

                            <% if (modoEdicion) { %>
                                <div class="patient-form-group">
                                    <label for="estado">Estado</label>
                                    <select id="estado" name="estado" required>
                                        <option value="ACTIVO" <%= "ACTIVO".equals(medicamentoEdicion.getEstado()) ? "selected" : "" %>>Activo</option>
                                        <option value="SUSPENDIDO" <%= "SUSPENDIDO".equals(medicamentoEdicion.getEstado()) ? "selected" : "" %>>Suspendido</option>
                                        <option value="FINALIZADO" <%= "FINALIZADO".equals(medicamentoEdicion.getEstado()) ? "selected" : "" %>>Finalizado</option>
                                    </select>
                                </div>
                            <% } %>

                            <div class="patient-form-group medication-observation-field">
                                <label for="observaciones">Observaciones</label>
                                <textarea id="observaciones"
                                          name="observaciones"
                                          rows="4"
                                          placeholder="Indicaciones, tolerancia, ajustes o comentarios clínicos"><%= modoEdicion ? h(medicamentoEdicion.getObservaciones()) : "" %></textarea>
                            </div>
                        </div>

                        <div class="clinical-form-actions">
                            <% if (modoEdicion) { %>
                                <a class="patient-action-btn patient-action-secondary"
                                   href="<%= request.getContextPath() %>/MedicamentoServlet?accion=ver&idPaciente=<%= idPaciente %>">
                                    Cancelar
                                </a>

                                <button type="submit" class="patient-action-btn patient-action-primary">
                                    Actualizar
                                </button>
                            <% } else { %>
                                <button type="submit" class="patient-action-btn patient-action-primary">
                                    Agregar
                                </button>
                            <% } %>
                        </div>
                    </form>
                </section>

                <!-- Listado de medicamentos -->
                <section class="clinical-section">
                    <div class="clinical-section-header">
                        <h4>Medicamentos registrados</h4>
                        <span>Tratamiento</span>
                    </div>

                    <div class="clinical-list">

                        <% if (listaMedicamentos != null && !listaMedicamentos.isEmpty()) {
                               for (Medicamento item : listaMedicamentos) {
                        %>

                            <div class="clinical-list-item medication-list-item">
                                <div>
                                    <strong><%= h(item.getNombreMedicamento()) %></strong>

                                    <p>
                                        Presentación: <%= h(item.getPresentacionNombre()) %> ·
                                        Concentración: <%= h(item.getConcentracionTexto()) %> ·
                                        Frecuencia: <%= h(item.getFrecuenciaTexto()) %>
                                    </p>

                                    <p>
                                        Estado: <%= h(item.getEstado()) %>
                                    </p>

                                    <% if (item.getObservaciones() != null && !item.getObservaciones().trim().isEmpty()) { %>
                                        <p><%= h(item.getObservaciones()) %></p>
                                    <% } %>
                                </div>

                                <div class="medication-actions">
                                    <a href="<%= request.getContextPath() %>/MedicamentoServlet?accion=editar&idPaciente=<%= idPaciente %>&idMedicamento=<%= item.getId() %>">
                                        Editar
                                    </a>

                                    <a href="<%= request.getContextPath() %>/MedicamentoServlet?accion=eliminar&idPaciente=<%= idPaciente %>&idMedicamento=<%= item.getId() %>"
                                       onclick="return confirm('¿Desea eliminar este medicamento?');">
                                        Eliminar
                                    </a>
                                </div>
                            </div>

                        <%     }
                           } else { %>

                            <div class="clinical-empty">
                                Sin medicamentos registrados.
                            </div>

                        <% } %>

                    </div>
                </section>

            </div>
        </section>
    </main>
</div>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>

</body>
</html>