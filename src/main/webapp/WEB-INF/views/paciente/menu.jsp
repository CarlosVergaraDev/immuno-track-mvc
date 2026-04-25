<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List" %>
<%@ page import="com.mycompany.immunotrack.modelo.auth.Doctor" %>
<%@ page import="com.mycompany.immunotrack.modelo.paciente.Paciente" %>

<%
    /*
        Recupera el doctor autenticado desde la sesión actual.
        Este atributo se crea al iniciar sesión correctamente en AuthServlet.
    */
    Doctor doctorSesion = (Doctor) session.getAttribute("doctorSesion");

    /*
        Recupera la lista de pacientes enviada por PacienteServlet.
        Esta lista se usa para alimentar el panel lateral izquierdo.
    */
    List<Paciente> listaPacientes = (List<Paciente>) request.getAttribute("listaPacientes");

    /*
        Recupera un posible mensaje de error.
        Puede venir, por ejemplo, de una búsqueda por documento sin resultados.
    */
    String mensajeError = (String) request.getAttribute("mensajeError");

    /*
        Imagen temporal del doctor para la primera versión académica.
        En una versión posterior podría venir desde doctor.getFotoUrl().
    */
    String fotoDoctorDefault = "https://i.ibb.co/sp3ddZHQ/Gemini-Generated-Image-u0k4pfu0k4pfu0k4.png";

    /*
        Nombre visible del doctor.
        Si por alguna razón no existe sesión, se muestra un texto neutro.
    */
    String nombreDoctor = doctorSesion != null ? doctorSesion.getNombreCompleto() : "Doctor";
%>

<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">

    <!--
        Permite que la interfaz se adapte correctamente a distintos tamaños de pantalla.
    -->
    <meta name="viewport" content="width=device-width, initial-scale=1.0">

    <title>IMT | Menú Principal</title>

    <!--
        Bootstrap se usa como base para componentes, formularios y estructura responsive.
    -->
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">

    <!--
        Hoja de estilos interna del sistema.
        Agrupa el diseño del menú, sidebar y pantallas clínicas.
    -->
    <link href="<%= request.getContextPath() %>/assets/css/app.css" rel="stylesheet">
</head>

<body>

<div class="imt-shell">

    <!--
        Encabezado superior del sistema.
        Muestra la marca, el doctor autenticado y accesos rápidos.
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

            <!--
                Identificación visual del doctor autenticado.
            -->
            <div class="doctor-chip">
                <img src="<%= fotoDoctorDefault %>" alt="Foto del doctor">
                <span><%= nombreDoctor %></span>
            </div>

            <!--
                Botón reservado para dark mode.
                La lógica se implementará más adelante desde configuración visual.
            -->
            <button type="button" class="top-icon-btn" title="Modo oscuro">◐</button>

            <!--
                Botón reservado para configuración de cuenta.
            -->
            <button type="button" class="top-icon-btn" title="Configuración">⚙</button>

            <!--
                Cierre de sesión.
            -->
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
            Permite buscar por documento y navegar hacia pacientes registrados.
        -->
        <aside class="imt-sidebar">
            <div class="sidebar-content">

                <h2 class="sidebar-title">Pacientes</h2>

                <!--
                    Buscador principal por número de documento.
                    Envía la búsqueda al PacienteServlet.
                -->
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

                <% if (mensajeError != null && !mensajeError.trim().isEmpty()) { %>
                    <!--
                        Muestra errores controlados sin romper la vista.
                    -->
                    <div class="error-box">
                        <%= mensajeError %>
                    </div>
                <% } %>

                <% if (listaPacientes != null && !listaPacientes.isEmpty()) { %>

                    <!--
                        Lista dinámica de pacientes registrados.
                        Cada enlace abre el registro/perfil del paciente seleccionado.
                    -->
                    <div class="patient-list">
                        <% for (Paciente paciente : listaPacientes) { %>
                            <a class="patient-item"
                               href="<%= request.getContextPath() %>/PacienteServlet?accion=ver&id=<%= paciente.getId() %>">

                                <span class="patient-dot"></span>
                                <span><%= paciente.getNombreCompleto() %></span>
                            </a>
                        <% } %>
                    </div>

                <% } else { %>

                    <!--
                        Estado vacío cuando aún no existen pacientes registrados.
                    -->
                    <div class="patient-empty">
                        No hay pacientes registrados<br>
                        en la lista
                    </div>

                <% } %>
            </div>

            <!--
                Acción principal para crear un nuevo paciente.
            -->
            <div class="sidebar-footer">
                <a class="new-record-btn"
                   href="<%= request.getContextPath() %>/PacienteServlet?accion=nuevo">
                    <span>＋</span>
                    <span>Nuevo Registro</span>
                </a>
            </div>
        </aside>

        <!--
            Área inicial de trabajo.
            Se muestra cuando todavía no se ha seleccionado un paciente.
        -->
        <section class="workspace">
            <div class="workspace-card">
                <div class="workspace-empty">

                    <div class="workspace-kicker">Área de trabajo</div>

                    <h2 class="workspace-title">
                        Selecciona un paciente para iniciar la gestión clínica.
                    </h2>

                    <p class="workspace-text">
                        Desde aquí podrás acceder a su registro, historia,
                        medicamentos y controles. También puedes crear un nuevo
                        registro si aún no existen pacientes en la lista.
                    </p>
                </div>
            </div>
        </section>

    </main>
</div>

<!--
    Bootstrap JS queda disponible para futuros componentes interactivos.
-->
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>

</body>
</html>