<%-- 
    Document   : login
    Created on : 15/04/2026, 10:16:15 p. m.
    Author     : USUARIO
--%>

<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%
    String mensajeError = (String) request.getAttribute("mensajeError");
    String email = request.getParameter("email") != null ? request.getParameter("email") : "";
%>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>IMT | Acceso al Portal</title>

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
            
            
            <h1 class="auth-title">Acceso al Portal</h1>
            <p class="auth-subtitle">Clinical Sanctuary &amp; Immune Tracking</p>

            <% if (mensajeError != null && !mensajeError.trim().isEmpty()) { %>
                <div class="auth-alert"><%= mensajeError %></div>
            <% } %>

            <form class="auth-form" method="post" action="<%= request.getContextPath() %>/AuthServlet">
                <input type="hidden" name="accion" value="login">

                <div class="mb-4">
                    <label for="email" class="form-label">Email</label>
                    <input
                        type="email"
                        class="form-control"
                        id="email"
                        name="email"
                        placeholder="nombre@clinica.com"
                        value="<%= email %>"
                        required
                    >
                </div>

                <div class="mb-4">
                    <label for="password" class="form-label">Password</label>
                    <input
                        type="password"
                        class="form-control"
                        id="password"
                        name="password"
                        placeholder="••••••••"
                        required
                    >
                </div>

                <button type="submit" class="btn auth-submit w-100">Acceder</button>
            </form>

            <div class="auth-link-row">
                <a href="<%= request.getContextPath() %>/AuthServlet?accion=recuperar">Olvidé mi contraseña</a>
            </div>

            <div class="auth-link-row">
                ¿No tienes una cuenta?
                <a href="<%= request.getContextPath() %>/AuthServlet?accion=registro">Regístrate</a>
            </div>

            <div class="auth-footer-note">
                Authorized Clinical Personnel Only
            </div>
        </div>
    </div>
</div>

</body>
</html>