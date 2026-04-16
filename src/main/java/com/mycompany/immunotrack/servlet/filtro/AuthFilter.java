package com.mycompany.immunotrack.servlet.filtro;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.FilterConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

/**
 * Filtro básico de autenticación para proteger rutas internas.
 *
 * En esta primera etapa protegemos PacienteServlet.
 * Más adelante se ampliará a historia, medicamentos y control.
 */
@WebFilter(urlPatterns = {"/PacienteServlet"})
public class AuthFilter implements Filter {

    @Override
    public void init(FilterConfig filterConfig) {
        // No se requiere configuración inicial por ahora.
    }

    @Override
    public void doFilter(jakarta.servlet.ServletRequest request,
                         jakarta.servlet.ServletResponse response,
                         FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse res = (HttpServletResponse) response;

        /**
         * Se intenta recuperar la sesión actual sin crear una nueva.
         * Si no existe, significa que el usuario aún no se autenticó.
         */
        HttpSession session = req.getSession(false);

        /**
         * Consideramos autenticado al usuario solo si existen
         * tanto la cuenta como el perfil del doctor en sesión.
         */
        boolean autenticado = session != null
                && session.getAttribute("usuarioSesion") != null
                && session.getAttribute("doctorSesion") != null;

        /**
         * Si no está autenticado, se redirige al login.
         */
        if (!autenticado) {
            res.sendRedirect(req.getContextPath() + "/AuthServlet?accion=login");
            return;
        }

        /**
         * Si la sesión es válida, se permite continuar con la cadena.
         */
        chain.doFilter(request, response);
    }

    @Override
    public void destroy() {
        // No hay recursos manuales que liberar.
    }
}