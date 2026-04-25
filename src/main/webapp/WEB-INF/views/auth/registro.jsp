<%-- 
    Document   : registro
    Created on : 15/04/2026, 10:16:33 p. m.
    Author     : USUARIO
--%>

<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List" %>
<%@ page import="com.mycompany.immunotrack.modelo.catalogo.EspecialidadMedica" %>
<%
    String mensajeError = (String) request.getAttribute("mensajeError");
    List<EspecialidadMedica> listaEspecialidades = (List<EspecialidadMedica>) request.getAttribute("listaEspecialidades");
%>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>IMT | Registro</title>

    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="<%= request.getContextPath() %>/assets/css/auth.css" rel="stylesheet">
</head>
<body class="auth-body">

<div class="auth-shell">
    <jsp:include page="auth-side-panel.jsp" />

    <div class="auth-panel">
        <div class="auth-panel-inner">
            
            <%-- logo --%>
            <div class="auth-brand-lockup">
                <span class="auth-brand-logo-box">
                    <img
                        class="auth-brand-logo"
                        src="https://i.ibb.co/6ckj3Z9S/700022db-4e5a-4b82-b949-ce860df45d62.png"
                        alt="Logo Immuno Track"
                    >
                </span>
                <span class="auth-brand-separator"></span>
                <div class="auth-brand-text">IMT</div>
            </div>   
            
            <h1 class="auth-title">Registro</h1>
            <p class="auth-subtitle">Incorpore sus credenciales al portal clínico profesional</p>

            <% if (mensajeError != null && !mensajeError.trim().isEmpty()) { %>
                <div class="auth-alert"><%= mensajeError %></div>
            <% } %>

            <form class="auth-form" method="post" action="<%= request.getContextPath() %>/AuthServlet">
                <input type="hidden" name="accion" value="registrar">
                <input type="hidden" name="fotoUrl" value="">

                <div class="auth-section-label">Datos de acceso</div>

                <div class="mb-4">
                    <label for="email" class="form-label">Correo electrónico institucional</label>
                    <input
                        type="email"
                        class="form-control"
                        id="email"
                        name="email"
                        placeholder="doctor@hospital.org"
                        value="<%= request.getParameter("email") != null ? request.getParameter("email") : "" %>"
                        required
                    >
                </div>

                <div class="mb-4">
                    <label for="password" class="form-label">Contraseña</label>
                    <input
                        type="password"
                        class="form-control"
                        id="password"
                        name="password"
                        placeholder="••••••••"
                        required
                    >
                </div>

                <div class="mb-4">
                    <label for="magicWord" class="form-label">Clave de recuperación</label>
                    <input
                        type="text"
                        class="form-control"
                        id="magicWord"
                        name="magicWord"
                        placeholder="Frase o código secreto"
                        value="<%= request.getParameter("magicWord") != null ? request.getParameter("magicWord") : "" %>"
                        required
                    >
                </div>

                <div class="auth-section-label">Datos profesionales</div>

                <div class="row g-3">
                    <div class="col-md-6">
                        <label for="primerNombre" class="form-label">Primer nombre</label>
                        <input
                            type="text"
                            class="form-control"
                            id="primerNombre"
                            name="primerNombre"
                            placeholder="Ej. Ana"
                            value="<%= request.getParameter("primerNombre") != null ? request.getParameter("primerNombre") : "" %>"
                            required
                        >
                    </div>

                    <div class="col-md-6">
                        <label for="segundoNombre" class="form-label">Segundo nombre</label>
                        <input
                            type="text"
                            class="form-control"
                            id="segundoNombre"
                            name="segundoNombre"
                            placeholder="Ej. María"
                            value="<%= request.getParameter("segundoNombre") != null ? request.getParameter("segundoNombre") : "" %>"
                        >
                    </div>

                    <div class="col-md-6">
                        <label for="primerApellido" class="form-label">Primer apellido</label>
                        <input
                            type="text"
                            class="form-control"
                            id="primerApellido"
                            name="primerApellido"
                            placeholder="Ej. Rodríguez"
                            value="<%= request.getParameter("primerApellido") != null ? request.getParameter("primerApellido") : "" %>"
                            required
                        >
                    </div>

                    <div class="col-md-6">
                        <label for="segundoApellido" class="form-label">Segundo apellido</label>
                        <input
                            type="text"
                            class="form-control"
                            id="segundoApellido"
                            name="segundoApellido"
                            placeholder="Ej. Pérez"
                            value="<%= request.getParameter("segundoApellido") != null ? request.getParameter("segundoApellido") : "" %>"
                        >
                    </div>

                    <div class="col-md-6">
                        <label for="cedula" class="form-label">Cédula</label>
                        <input
                            type="text"
                            class="form-control"
                            id="cedula"
                            name="cedula"
                            placeholder="DNI / Cédula"
                            value="<%= request.getParameter("cedula") != null ? request.getParameter("cedula") : "" %>"
                            required
                        >
                    </div>

                    <div class="col-md-6">
                        <label for="tarjetaProfesional" class="form-label">Tarjeta profesional</label>
                        <input
                            type="text"
                            class="form-control"
                            id="tarjetaProfesional"
                            name="tarjetaProfesional"
                            placeholder="Ej. MP 123456"
                            value="<%= request.getParameter("tarjetaProfesional") != null ? request.getParameter("tarjetaProfesional") : "" %>"
                            required
                        >
                    </div>

                    <div class="col-md-6">
                        <label for="especialidad" class="form-label">Especialidad</label>
                        <select class="form-select" id="especialidad" name="especialidad" required>
                            <option value="">Seleccione</option>
                            <% if (listaEspecialidades != null) {
                                   for (EspecialidadMedica item : listaEspecialidades) {
                                       String seleccionada = "";
                                       if (request.getParameter("especialidad") != null &&
                                           request.getParameter("especialidad").equals(String.valueOf(item.getId()))) {
                                           seleccionada = "selected";
                                       }
                            %>
                                <option value="<%= item.getId() %>" <%= seleccionada %>><%= item.getNombre() %></option>
                            <%     }
                               } %>
                        </select>
                    </div>

                    <div class="col-md-6">
                        <label for="telefono" class="form-label">Teléfono</label>
                        <input
                            type="text"
                            class="form-control"
                            id="telefono"
                            name="telefono"
                            placeholder="+57 31..."
                            value="<%= request.getParameter("telefono") != null ? request.getParameter("telefono") : "" %>"
                            required
                        >
                    </div>
                </div>

                <div class="mt-4">
                    <button type="submit" class="btn auth-submit w-100">Registrar cuenta</button>
                </div>
            </form>

            <div class="auth-policy">
                Yo confirmo que al registrarme he leído detenidamente el acuerdo de acceso y
                <a href="#">Acepto políticas de privacidad y términos de servicio</a>
            </div>

            <div class="auth-link-row">
                ¿Ya posee una cuenta?
                <a href="<%= request.getContextPath() %>/AuthServlet?accion=login">Iniciar sesión</a>
            </div>

            <div class="auth-footer-note">
                © 2024 Immuno Track — Clinical Sanctuary Protocol
            </div>
        </div>
    </div>
</div>

</body>
</html>