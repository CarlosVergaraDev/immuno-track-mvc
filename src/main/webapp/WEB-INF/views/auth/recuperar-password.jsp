<%-- 
    Document   : recuperar-password
    Created on : 15/04/2026, 10:16:43 p. m.
    Author     : USUARIO
--%>

<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%
    String mensajeError = (String) request.getAttribute("mensajeError");
%>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>IMT | Recuperación de Cuenta</title>

    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="<%= request.getContextPath() %>/assets/css/auth.css" rel="stylesheet">
</head>
<body class="auth-body">

<div class="auth-shell">
    <jsp:include page="auth-side-panel.jsp" />

    <div class="auth-panel">
        <div class="auth-panel-inner">
            <h1 class="auth-title">Recuperación de Cuenta</h1>
            <p class="auth-subtitle">
                Ingrese sus credenciales para verificar su identidad clínica y restablecer su acceso de seguridad.
            </p>

            <% if (mensajeError != null && !mensajeError.trim().isEmpty()) { %>
                <div class="auth-alert"><%= mensajeError %></div>
            <% } %>

            <form class="auth-form" method="post" action="<%= request.getContextPath() %>/AuthServlet">
                <input type="hidden" name="accion" value="verificarRecuperacion">

                <div class="mb-4">
                    <label for="email" class="form-label">Correo electrónico registrado</label>
                    <input
                        type="email"
                        class="form-control"
                        id="email"
                        name="email"
                        placeholder="name@clinical.edu"
                        value="<%= request.getParameter("email") != null ? request.getParameter("email") : "" %>"
                        required
                    >
                </div>

                <div class="mb-2">
                    <label for="magicWord" class="form-label">Clave de recuperación</label>
                    <input
                        type="text"
                        class="form-control"
                        id="magicWord"
                        name="magicWord"
                        placeholder="XXXX-XXXX-XXXX"
                        value="<%= request.getParameter("magicWord") != null ? request.getParameter("magicWord") : "" %>"
                        required
                    >
                </div>

                <div class="auth-helper small-muted mb-4">
                    Inserte su clave secreta de recuperación que asignó al momento de registrarse.
                </div>

                <button type="submit" class="btn auth-submit w-100">Verificar</button>
            </form>

            <div class="auth-link-row text-start">
                <a href="<%= request.getContextPath() %>/AuthServlet?accion=login">← Volver al inicio de sesión</a>
            </div>

            <div class="auth-footer-note d-flex justify-content-between flex-wrap gap-2">
                <span>Protocolo Seguro</span>
                <span>AES-256 Activado</span>
            </div>
        </div>
    </div>
</div>

</body>
</html>