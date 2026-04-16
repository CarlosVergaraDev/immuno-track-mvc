<%-- 
    Document   : restablecer-password
    Created on : 15/04/2026, 10:16:58 p. m.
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
    <title>IMT | Restablecer contraseña</title>

    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="<%= request.getContextPath() %>/assets/css/auth.css" rel="stylesheet">
</head>
<body class="auth-body">

<div class="auth-shell">
    <jsp:include page="auth-side-panel.jsp" />

    <div class="auth-panel">
        <div class="auth-panel-inner">
            <h1 class="auth-title">Restablecer contraseña</h1>
            <p class="auth-subtitle">
                Cree una nueva contraseña segura para su cuenta de Immuno Track. Asegúrese de que sea única.
            </p>

            <% if (mensajeError != null && !mensajeError.trim().isEmpty()) { %>
                <div class="auth-alert"><%= mensajeError %></div>
            <% } %>

            <form class="auth-form" method="post" action="<%= request.getContextPath() %>/AuthServlet">
                <input type="hidden" name="accion" value="restablecerPassword">

                <div class="mb-4">
                    <label for="nuevaPassword" class="form-label">New Password</label>
                    <input
                        type="password"
                        class="form-control"
                        id="nuevaPassword"
                        name="nuevaPassword"
                        placeholder="••••••••"
                        required
                    >
                </div>

                <div class="mb-4">
                    <label for="confirmarPassword" class="form-label">Confirm Password</label>
                    <input
                        type="password"
                        class="form-control"
                        id="confirmarPassword"
                        name="confirmarPassword"
                        placeholder="••••••••"
                        required
                    >
                </div>

                <button type="submit" class="btn auth-submit w-100">Restablecer contraseña</button>
            </form>

            <div class="auth-link-row">
                <a href="<%= request.getContextPath() %>/AuthServlet?accion=login">← Volver al inicio de sesión</a>
            </div>

            <div class="auth-footer-note">
                © 2024 Immuno Track Research Hub
            </div>
        </div>
    </div>
</div>

</body>
</html>