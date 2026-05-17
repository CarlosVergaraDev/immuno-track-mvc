<%-- 
    Document   : paciente-header
    Created on : 19/04/2026, 10:49:39 p. m.
    Author     : USUARIO
--%>

<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="com.mycompany.immunotrack.modelo.paciente.Paciente" %>

<%!
    /*
        Escapa texto antes de imprimirlo en HTML.
        Se usa en esta cabecera porque aquí se renderizan datos del paciente.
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
        Genera iniciales básicas del paciente.
        Se usan como respaldo visual cuando no existe foto_url.
    */
    private String inicialesPaciente(Paciente paciente) {
        if (paciente == null) {
            return "";
        }

        String inicialNombre = "";
        String inicialApellido = "";

        if (paciente.getPrimerNombre() != null && !paciente.getPrimerNombre().trim().isEmpty()) {
            inicialNombre = paciente.getPrimerNombre().trim().substring(0, 1);
        }

        if (paciente.getPrimerApellido() != null && !paciente.getPrimerApellido().trim().isEmpty()) {
            inicialApellido = paciente.getPrimerApellido().trim().substring(0, 1);
        }

        return (inicialNombre + inicialApellido).toUpperCase();
    }
%>

<%
    /*
        Paciente cargado desde el Servlet.
        Si no existe, la pantalla está en modo nuevo registro.
    */
    Paciente paciente = (Paciente) request.getAttribute("paciente");

    /*
        Pestaña activa enviada desde la vista que incluye esta cabecera.
        Valores esperados:
        - registro
        - historia
        - medicina
        - control
    */
    String activeTab = request.getParameter("activeTab");
    if (activeTab == null || activeTab.trim().isEmpty()) {
        activeTab = "registro";
    }

    boolean existePaciente = paciente != null;
    String nombrePaciente = existePaciente ? paciente.getNombreCompleto() : "REGISTRO";

    String fotoUrl = existePaciente ? paciente.getFotoUrl() : null;
    boolean tieneFoto = fotoUrl != null && !fotoUrl.trim().isEmpty();

    String iniciales = existePaciente ? inicialesPaciente(paciente) : "";
%>

<div class="patient-form-header">

    <% if (existePaciente) { %>

        <!--
            Cabecera de paciente registrado.
            Se muestra en Registro, Historia, Medicina y Control.
        -->
        <div class="patient-header-profile">

            <div class="patient-avatar patient-avatar-lg">

                <% if (tieneFoto) { %>

                    <!--
                        Si el paciente tiene foto_url, se renderiza la imagen.
                        Si la URL falla, el navegador simplemente no cargará la imagen.
                    -->
                    <img class="patient-avatar-img"
                         src="<%= h(fotoUrl) %>"
                         alt="Foto de <%= h(nombrePaciente) %>">

                <% } else { %>

                    <!--
                        Respaldo visual cuando no hay foto_url registrada.
                    -->
                    <span><%= h(iniciales) %></span>

                <% } %>

            </div>

            <div class="patient-header-info">
                <h2 class="patient-form-title"><%= h(nombrePaciente) %></h2>
            </div>
        </div>

    <% } else { %>

        <!--
            Cabecera para nuevo registro.
            Todavía no hay paciente guardado, por eso no se muestra avatar.
        -->
        <div>
            <h2 class="patient-form-title">REGISTRO</h2>
        </div>

    <% } %>
</div>

<% if (existePaciente) { %>

    <!--
        Navegación interna del paciente.
        Esta cabecera será reutilizada por las cuatro secciones clínicas.
    -->
    <nav class="patient-tabs">

        <a class="patient-tab <%= "registro".equals(activeTab) ? "active" : "" %>"
           href="<%= request.getContextPath() %>/PacienteServlet?accion=ver&id=<%= paciente.getId() %>">
            Registro
        </a>

        <a class="patient-tab <%= "historia".equals(activeTab) ? "active" : "" %>"
           href="<%= request.getContextPath() %>/HistoriaServlet?accion=ver&idPaciente=<%= paciente.getId() %>">
            Historia
        </a>

        <a class="patient-tab <%= "medicina".equals(activeTab) ? "active" : "" %>"
           href="<%= request.getContextPath() %>/MedicamentoServlet?accion=ver&idPaciente=<%= paciente.getId() %>">
            Medicina
        </a>

        <a class="patient-tab <%= "control".equals(activeTab) ? "active" : "" %>"
           href="#">
            Control
        </a>

    </nav>

<% } %>