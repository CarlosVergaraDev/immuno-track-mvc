<%-- 
    Document   : historia
    Created on : 13/05/2026, 4:54:45 p. m.
    Author     : USUARIO
--%>

<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List" %>
<%@ page import="com.mycompany.immunotrack.modelo.auth.Doctor" %>
<%@ page import="com.mycompany.immunotrack.modelo.paciente.Paciente" %>
<%@ page import="com.mycompany.immunotrack.modelo.historia.DiagnosticoBase" %>
<%@ page import="com.mycompany.immunotrack.modelo.historia.Comorbilidad" %>
<%@ page import="com.mycompany.immunotrack.modelo.historia.Alergia" %>
<%@ page import="com.mycompany.immunotrack.modelo.historia.AntecedentePersonal" %>
<%@ page import="com.mycompany.immunotrack.modelo.historia.AntecedenteFamiliar" %>
<%@ page import="com.mycompany.immunotrack.modelo.historia.AntecedenteQuirurgico" %>
<%@ page import="com.mycompany.immunotrack.modelo.historia.HabitoEstiloVida" %>

<%!
    /*
        Escapa texto antes de imprimirlo en HTML.

        Se usa para evitar que caracteres especiales escritos por el usuario
        afecten la estructura visual de la página.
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
%>

<%
    /*
        Doctor autenticado en la sesión actual.
        Se utiliza para mostrar la información del usuario en la barra superior.
    */
    Doctor doctorSesion = (Doctor) session.getAttribute("doctorSesion");

    /*
        Paciente seleccionado.
        Este objeto es enviado desde HistoriaServlet después de validar
        que el paciente pertenece al doctor autenticado.
    */
    Paciente paciente = (Paciente) request.getAttribute("paciente");

    /*
        Lista lateral de pacientes.
        Permite conservar la navegación lateral dentro del módulo Historia.
    */
    List<Paciente> listaPacientes = (List<Paciente>) request.getAttribute("listaPacientes");

    /*
        Datos clínicos cargados desde HistoriaMedicaService.
    */
    DiagnosticoBase diagnosticoBase = (DiagnosticoBase) request.getAttribute("diagnosticoBase");
    List<Comorbilidad> listaComorbilidades = (List<Comorbilidad>) request.getAttribute("listaComorbilidades");
    List<Alergia> listaAlergias = (List<Alergia>) request.getAttribute("listaAlergias");
    List<AntecedentePersonal> listaAntecedentesPersonales = (List<AntecedentePersonal>) request.getAttribute("listaAntecedentesPersonales");
    List<AntecedenteFamiliar> listaAntecedentesFamiliares = (List<AntecedenteFamiliar>) request.getAttribute("listaAntecedentesFamiliares");
    List<AntecedenteQuirurgico> listaAntecedentesQuirurgicos = (List<AntecedenteQuirurgico>) request.getAttribute("listaAntecedentesQuirurgicos");
    List<HabitoEstiloVida> listaHabitos = (List<HabitoEstiloVida>) request.getAttribute("listaHabitos");

    /*
        Mensaje de error funcional enviado desde el Servlet.
    */
    String mensajeError = (String) request.getAttribute("mensajeError");

    /*
        Imagen temporal del doctor para esta versión académica.
    */
    String fotoDoctorDefault = "https://i.ibb.co/sp3ddZHQ/Gemini-Generated-Image-u0k4pfu0k4pfu0k4.png";

    /*
        Nombre visible del doctor autenticado.
    */
    String nombreDoctor = doctorSesion != null ? doctorSesion.getNombreCompleto() : "Doctor";

    /*
        Identificador del paciente actual.
        Es indispensable para enviar formularios y conservar el contexto clínico.
    */
    int idPaciente = paciente != null ? paciente.getId() : 0;
%>

<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">

    <!--
        Permite adaptación correcta en escritorio, tablet y móvil.
    -->
    <meta name="viewport" content="width=device-width, initial-scale=1.0">

    <title>IMT | Historia Médica</title>

    <!--
        Bootstrap se conserva como base visual y responsiva.
    -->
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">

    <!--
        Estilos internos del sistema.
    -->
    <link href="<%= request.getContextPath() %>/assets/css/app.css" rel="stylesheet">
</head>

<body>

<div class="imt-shell">

    <!--
        Barra superior global del sistema.
    -->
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

        <!--
            Panel lateral de pacientes.
        -->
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

        <!--
            Área principal de Historia Médica.
        -->
        <section class="workspace">
            <div class="patient-workspace-card">

                <!--
                    Cabecera reutilizable del paciente.
                    Activa la pestaña Historia.
                -->
                <jsp:include page="../paciente/paciente-header.jsp">
                    <jsp:param name="activeTab" value="historia" />
                </jsp:include>

                <% if (mensajeError != null && !mensajeError.trim().isEmpty()) { %>
                    <div class="patient-form-alert">
                        <%= h(mensajeError) %>
                    </div>
                <% } %>

                <div class="clinical-module-intro">
                    <h3>Historia médica</h3>
                    <p>
                        Registre y consulte los antecedentes clínicos base del paciente.
                        Esta información será utilizada como soporte para medicamentos,
                        controles médicos y seguimiento posterior.
                    </p>
                </div>

            <!--
                Diagnóstico base.
                Solo existe un diagnóstico base por historia médica.

                Si todavía no existe:
                - el formulario queda habilitado;
                - el botón Guardar diagnóstico queda activo.

                Si ya existe:
                - los campos quedan bloqueados;
                - el botón queda deshabilitado;
                - el diagnóstico aparece abajo como registro clínico único.
            -->
            
            <section class="clinical-section">
                <div class="clinical-section-header">
                    <h4>Diagnóstico base</h4>
                    <span>Registro único</span>
                </div>

                <form method="post" action="<%= request.getContextPath() %>/HistoriaServlet" class="clinical-form">
                    <input type="hidden" name="accion" value="guardarDiagnosticoBase">
                    <input type="hidden" name="idPaciente" value="<%= idPaciente %>">

                    <div class="patient-form-grid">
                        <div class="patient-form-group">
                            <label for="nombreDiagnostico">Diagnóstico</label>
                            <input id="nombreDiagnostico"
                                   type="text"
                                   name="nombreDiagnostico"
                                   value="<%= diagnosticoBase != null ? h(diagnosticoBase.getNombreDiagnostico()) : "" %>"
                                   placeholder="Ej: Lupus eritematoso sistémico"
                                   <%= diagnosticoBase != null ? "disabled" : "" %>
                                   required>
                        </div>

                        <div class="patient-form-group">
                            <label for="observacionesDiagnostico">Información</label>
                        <textarea 
                            id="observacionesDiagnostico"
                            name="observacionesDiagnostico"
                            placeholder="Detalle clínico relevante"
                            rows="4"
                            <%= diagnosticoBase != null ? "disabled" : "" %>><%= diagnosticoBase != null ? h(diagnosticoBase.getObservaciones()) : "" %>
                        </textarea>
                        </div>
                    </div>

                    <div class="clinical-form-actions">
                        <% if (diagnosticoBase == null) { %>
                            <button type="submit" class="patient-action-btn patient-action-primary">
                                Guardar diagnóstico
                            </button>
                        <% } else { %>
                            <button type="button" class="patient-action-btn patient-action-disabled" disabled>
                                Diagnóstico registrado
                            </button>
                        <% } %>
                    </div>
                </form>

                <div class="clinical-list">
                    <% if (diagnosticoBase != null) { %>

                        <div class="clinical-list-item">
                            <div>
                                <strong><%= h(diagnosticoBase.getNombreDiagnostico()) %></strong>
                                <p><%= h(diagnosticoBase.getObservaciones()) %></p>
                            </div>

                            <a href="<%= request.getContextPath() %>/HistoriaServlet?accion=eliminarDiagnosticoBase&idPaciente=<%= idPaciente %>&id=<%= diagnosticoBase.getId() %>"
                               onclick="return confirm('¿Desea eliminar el diagnóstico base?');">
                                Eliminar
                            </a>
                        </div>

                    <% } else { %>

                        <div class="clinical-empty">
                            Sin diagnóstico base registrado.
                        </div>

                    <% } %>
                </div>
            </section>

                <div class="clinical-section-grid">

                    <!--
                        Comorbilidades.
                    -->
                    <section class="clinical-section">
                        <div class="clinical-section-header">
                            <h4>Comorbilidades</h4>
                            <span>Múltiples registros</span>
                        </div>

                        <form method="post" action="<%= request.getContextPath() %>/HistoriaServlet" class="clinical-form">
                            <input type="hidden" name="accion" value="agregarComorbilidad">
                            <input type="hidden" name="idPaciente" value="<%= idPaciente %>">

                            <div class="patient-form-group">
                                <label>Nombre</label>
                                <input type="text" name="nombreComorbilidad" placeholder="Ej: Hipertensión arterial" required>
                            </div>

                            <div class="patient-form-group">
                                <label>Información</label>
                                <textarea name="observacionesComorbilidad"
                                    placeholder="Detalle clínico" rows="4">  
                                </textarea>
                            </div>

                            <button type="submit" class="patient-action-btn patient-action-primary">
                                Agregar
                            </button>
                        </form>

                        <div class="clinical-list">
                            <% if (listaComorbilidades != null && !listaComorbilidades.isEmpty()) {
                                   for (Comorbilidad item : listaComorbilidades) { %>

                                <div class="clinical-list-item">
                                    <div>
                                        <strong><%= h(item.getNombreComorbilidad()) %></strong>
                                        <p><%= h(item.getObservaciones()) %></p>
                                    </div>

                                    <a href="<%= request.getContextPath() %>/HistoriaServlet?accion=eliminarComorbilidad&idPaciente=<%= idPaciente %>&id=<%= item.getId() %>"
                                       onclick="return confirm('¿Desea eliminar esta comorbilidad?');">
                                        Eliminar
                                    </a>
                                </div>

                            <%     }
                               } else { %>

                                <div class="clinical-empty">Sin comorbilidades registradas.</div>

                            <% } %>
                        </div>
                    </section>

                    <!--
                        Alergias.
                    -->
                    <section class="clinical-section">
                        <div class="clinical-section-header">
                            <h4>Alergias</h4>
                            <span>Catálogo</span>
                        </div>

                        <form method="post" action="<%= request.getContextPath() %>/HistoriaServlet" class="clinical-form">
                            <input type="hidden" name="accion" value="agregarAlergia">
                            <input type="hidden" name="idPaciente" value="<%= idPaciente %>">

                            <div class="patient-form-group">
                                <label>Tipo de alergia</label>
                                <select name="tipoAlergia" required>
                                    <option value="">Seleccione</option>
                                    <option value="1">Medicamentosa</option>
                                    <option value="2">Alimentaria</option>
                                    <option value="3">Ambiental</option>
                                    <option value="4">Material / sustancia</option>
                                    <option value="5">Otros</option>
                                </select>
                            </div>

                            <div class="patient-form-group">
                                <label>Información</label>
                                <textarea name="observacionesAlergia"
                                    placeholder="Detalle de la alergia"
                                    rows="4" required>
                                </textarea>
                            </div>

                            <button type="submit" class="patient-action-btn patient-action-primary">
                                Agregar
                            </button>
                        </form>

                        <div class="clinical-list">
                            <% if (listaAlergias != null && !listaAlergias.isEmpty()) {
                                   for (Alergia item : listaAlergias) { %>

                                <div class="clinical-list-item">
                                    <div>
                                        <strong><%= h(item.getTipoAlergiaNombre()) %></strong>
                                        <p><%= h(item.getObservaciones()) %></p>
                                    </div>

                                    <a href="<%= request.getContextPath() %>/HistoriaServlet?accion=eliminarAlergia&idPaciente=<%= idPaciente %>&id=<%= item.getId() %>"
                                       onclick="return confirm('¿Desea eliminar esta alergia?');">
                                        Eliminar
                                    </a>
                                </div>

                            <%     }
                               } else { %>

                                <div class="clinical-empty">Sin alergias registradas.</div>

                            <% } %>
                        </div>
                    </section>

                    <!--
                        Antecedentes personales.
                    -->
                    <section class="clinical-section">
                        <div class="clinical-section-header">
                            <h4>Antecedentes personales</h4>
                            <span>Catálogo</span>
                        </div>

                        <form method="post" action="<%= request.getContextPath() %>/HistoriaServlet" class="clinical-form">
                            <input type="hidden" name="accion" value="agregarAntecedentePersonal">
                            <input type="hidden" name="idPaciente" value="<%= idPaciente %>">

                            <div class="patient-form-group">
                                <label>Tipo</label>
                                <select name="tipoAntecedente" required>
                                    <option value="">Seleccione</option>
                                    <option value="1">Trombótico / vascular</option>
                                    <option value="2">Neurológico</option>
                                    <option value="3">Traumático</option>
                                    <option value="4">Infeccioso previo</option>
                                    <option value="5">Psiquiátrico / psicológico</option>
                                    <option value="6">Tóxico</option>
                                    <option value="7">Otro</option>
                                </select>
                            </div>

                            <div class="patient-form-group">
                                <label>Información</label>
                                <input type="text" name="observacionesAntecedentePersonal" placeholder="Detalle del antecedente" required>
                            </div>

                            <button type="submit" class="patient-action-btn patient-action-primary">
                                Agregar
                            </button>
                        </form>

                        <div class="clinical-list">
                            <% if (listaAntecedentesPersonales != null && !listaAntecedentesPersonales.isEmpty()) {
                                   for (AntecedentePersonal item : listaAntecedentesPersonales) { %>

                                <div class="clinical-list-item">
                                    <div>
                                        <strong><%= h(item.getTipoAntecedenteNombre()) %></strong>
                                        <p><%= h(item.getObservaciones()) %></p>
                                    </div>

                                    <a href="<%= request.getContextPath() %>/HistoriaServlet?accion=eliminarAntecedentePersonal&idPaciente=<%= idPaciente %>&id=<%= item.getId() %>"
                                       onclick="return confirm('¿Desea eliminar este antecedente personal?');">
                                        Eliminar
                                    </a>
                                </div>

                            <%     }
                               } else { %>

                                <div class="clinical-empty">Sin antecedentes personales registrados.</div>

                            <% } %>
                        </div>
                    </section>

                    <!--
                        Antecedentes familiares.
                    -->
                    <section class="clinical-section">
                        <div class="clinical-section-header">
                            <h4>Antecedentes familiares</h4>
                            <span>Múltiples registros</span>
                        </div>

                        <form method="post" action="<%= request.getContextPath() %>/HistoriaServlet" class="clinical-form">
                            <input type="hidden" name="accion" value="agregarAntecedenteFamiliar">
                            <input type="hidden" name="idPaciente" value="<%= idPaciente %>">

                            <div class="patient-form-group">
                                <label>Vínculo consanguíneo</label>
                                <input type="text" name="vinculoConsanguineo" placeholder="Ej: Madre, padre, hermano" required>
                            </div>

                            <div class="patient-form-group">
                                <label>Información</label>
                                <textarea name="observacionesAntecedenteFamiliar"
                                    placeholder="Detalle del antecedente"
                                    rows="4" required>
                                </textarea>
                            </div>

                            <button type="submit" class="patient-action-btn patient-action-primary">
                                Agregar
                            </button>
                        </form>

                        <div class="clinical-list">
                            <% if (listaAntecedentesFamiliares != null && !listaAntecedentesFamiliares.isEmpty()) {
                                   for (AntecedenteFamiliar item : listaAntecedentesFamiliares) { %>

                                <div class="clinical-list-item">
                                    <div>
                                        <strong><%= h(item.getVinculoConsanguineo()) %></strong>
                                        <p><%= h(item.getObservaciones()) %></p>
                                    </div>

                                    <a href="<%= request.getContextPath() %>/HistoriaServlet?accion=eliminarAntecedenteFamiliar&idPaciente=<%= idPaciente %>&id=<%= item.getId() %>"
                                       onclick="return confirm('¿Desea eliminar este antecedente familiar?');">
                                        Eliminar
                                    </a>
                                </div>

                            <%     }
                               } else { %>

                                <div class="clinical-empty">Sin antecedentes familiares registrados.</div>

                            <% } %>
                        </div>
                    </section>

                    <!--
                        Antecedentes quirúrgicos.
                    -->
                    <section class="clinical-section">
                        <div class="clinical-section-header">
                            <h4>Antecedentes quirúrgicos</h4>
                            <span>Múltiples registros</span>
                        </div>

                        <form method="post" action="<%= request.getContextPath() %>/HistoriaServlet" class="clinical-form">
                            <input type="hidden" name="accion" value="agregarAntecedenteQuirurgico">
                            <input type="hidden" name="idPaciente" value="<%= idPaciente %>">

                            <div class="patient-form-group">
                                <label>Tipo de procedimiento</label>
                                <input type="text" name="tipoProcedimiento" placeholder="Ej: Apendicectomía" required>
                            </div>

                            <div class="patient-form-group">
                                <label>Información</label>
                                <textarea name="observacionesAntecedenteQuirurgico"
                                    placeholder="Detalle quirúrgico" rows="4" required>
                                </textarea>
                            </div>

                            <button type="submit" class="patient-action-btn patient-action-primary">
                                Agregar
                            </button>
                        </form>

                        <div class="clinical-list">
                            <% if (listaAntecedentesQuirurgicos != null && !listaAntecedentesQuirurgicos.isEmpty()) {
                                   for (AntecedenteQuirurgico item : listaAntecedentesQuirurgicos) { %>

                                <div class="clinical-list-item">
                                    <div>
                                        <strong><%= h(item.getTipoProcedimiento()) %></strong>
                                        <p><%= h(item.getObservaciones()) %></p>
                                    </div>

                                    <a href="<%= request.getContextPath() %>/HistoriaServlet?accion=eliminarAntecedenteQuirurgico&idPaciente=<%= idPaciente %>&id=<%= item.getId() %>"
                                       onclick="return confirm('¿Desea eliminar este antecedente quirúrgico?');">
                                        Eliminar
                                    </a>
                                </div>

                            <%     }
                               } else { %>

                                <div class="clinical-empty">Sin antecedentes quirúrgicos registrados.</div>

                            <% } %>
                        </div>
                    </section>

                    <!--
                        Hábitos y estilo de vida.
                    -->
                    <section class="clinical-section">
                        <div class="clinical-section-header">
                            <h4>Hábitos y estilo de vida</h4>
                            <span>Catálogo</span>
                        </div>

                        <form method="post" action="<%= request.getContextPath() %>/HistoriaServlet" class="clinical-form">
                            <input type="hidden" name="accion" value="agregarHabito">
                            <input type="hidden" name="idPaciente" value="<%= idPaciente %>">

                            <div class="patient-form-group">
                                <label>Tipo de hábito</label>
                                <select name="tipoHabito" required>
                                    <option value="">Seleccione</option>
                                    <option value="1">Tabaquismo</option>
                                    <option value="2">Alcohol</option>
                                    <option value="3">Actividad física</option>
                                    <option value="4">Alimentación</option>
                                    <option value="5">Estrés</option>
                                    <option value="6">Otros</option>
                                </select>
                            </div>

                            <div class="patient-form-group">
                                <label>Información</label>
                                <textarea name="observacionesHabito"
                                    placeholder="Detalle del hábito"
                                    rows="4" required>
                                </textarea>
                            </div>

                            <button type="submit" class="patient-action-btn patient-action-primary">
                                Agregar
                            </button>
                        </form>

                        <div class="clinical-list">
                            <% if (listaHabitos != null && !listaHabitos.isEmpty()) {
                                   for (HabitoEstiloVida item : listaHabitos) { %>

                                <div class="clinical-list-item">
                                    <div>
                                        <strong><%= h(item.getTipoHabitoNombre()) %></strong>
                                        <p><%= h(item.getObservaciones()) %></p>
                                    </div>

                                    <a href="<%= request.getContextPath() %>/HistoriaServlet?accion=eliminarHabito&idPaciente=<%= idPaciente %>&id=<%= item.getId() %>"
                                       onclick="return confirm('¿Desea eliminar este hábito?');">
                                        Eliminar
                                    </a>
                                </div>

                            <%     }
                               } else { %>

                                <div class="clinical-empty">Sin hábitos registrados.</div>

                            <% } %>
                        </div>
                    </section>
                </div>
            </div>
        </section>
    </main>
</div>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>

</body>
</html>