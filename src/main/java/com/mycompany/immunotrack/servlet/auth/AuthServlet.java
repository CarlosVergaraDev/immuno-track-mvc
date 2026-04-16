package com.mycompany.immunotrack.servlet.auth;

import com.mycompany.immunotrack.modelo.auth.Doctor;
import com.mycompany.immunotrack.modelo.auth.UsuarioCuenta;
import com.mycompany.immunotrack.service.AuthService;
import com.mycompany.immunotrack.service.CatalogoService;
import com.mycompany.immunotrack.service.DoctorService;
import com.mycompany.immunotrack.util.RequestUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

/**
 * Servlet principal del módulo de autenticación.
 *
 * Responsabilidad:
 * - mostrar pantallas de acceso
 * - procesar login
 * - procesar registro de cuenta
 * - manejar recuperación y restablecimiento
 * - crear y destruir la sesión HTTP
 *
 * Nota:
 * Las JSP aquí referenciadas ya apuntan a la estructura final del proyecto,
 * aunque todavía no las estemos implementando.
 */
@WebServlet("/AuthServlet")
public class AuthServlet extends HttpServlet {

    private final AuthService authService = new AuthService();
    private final DoctorService doctorService = new DoctorService();
    private final CatalogoService catalogoService = new CatalogoService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        response.setContentType("text/html;charset=UTF-8");

        String accion = RequestUtil.param(request, "accion");

        if (accion.isEmpty()) {
            accion = "login";
        }

        switch (accion) {
            case "login":
                mostrarLogin(request, response);
                break;

            case "registro":
                mostrarRegistro(request, response);
                break;

            case "recuperar":
                mostrarRecuperacion(request, response);
                break;

            case "restablecer":
                mostrarRestablecer(request, response);
                break;

            case "logout":
                logout(request, response);
                break;

            case "menu":
                mostrarMenu(request, response);
                break;

            default:
                mostrarLogin(request, response);
                break;
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        response.setContentType("text/html;charset=UTF-8");

        String accion = RequestUtil.param(request, "accion");

        try {
            switch (accion) {
                case "login":
                    procesarLogin(request, response);
                    break;

                case "registrar":
                    procesarRegistro(request, response);
                    break;

                case "verificarRecuperacion":
                    procesarVerificarRecuperacion(request, response);
                    break;

                case "restablecerPassword":
                    procesarRestablecerPassword(request, response);
                    break;

                default:
                    response.sendRedirect(request.getContextPath() + "/AuthServlet?accion=login");
                    break;
            }

        } catch (IllegalArgumentException e) {
            request.setAttribute("mensajeError", e.getMessage());

            if ("registrar".equals(accion)) {
                request.setAttribute("listaEspecialidades", catalogoService.listarEspecialidades());
                request.getRequestDispatcher("/WEB-INF/views/auth/registro.jsp").forward(request, response);
            } else if ("verificarRecuperacion".equals(accion)) {
                request.getRequestDispatcher("/WEB-INF/views/auth/recuperar-password.jsp").forward(request, response);
            } else if ("restablecerPassword".equals(accion)) {
                request.getRequestDispatcher("/WEB-INF/views/auth/restablecer-password.jsp").forward(request, response);
            } else {
                request.getRequestDispatcher("/WEB-INF/views/auth/login.jsp").forward(request, response);
            }
        }
    }

    /**
     * Muestra la pantalla de login.
     */
    private void mostrarLogin(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.getRequestDispatcher("/WEB-INF/views/auth/login.jsp").forward(request, response);
    }

    /**
     * Muestra la pantalla de registro y carga el catálogo de especialidades.
     */
    private void mostrarRegistro(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setAttribute("listaEspecialidades", catalogoService.listarEspecialidades());
        request.getRequestDispatcher("/WEB-INF/views/auth/registro.jsp").forward(request, response);
    }

    /**
     * Muestra la pantalla de recuperación.
     */
    private void mostrarRecuperacion(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.getRequestDispatcher("/WEB-INF/views/auth/recuperar-password.jsp").forward(request, response);
    }

    /**
     * Muestra la pantalla de restablecimiento solo si ya se validó la recuperación.
     */
    private void mostrarRestablecer(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute("usuarioRecuperacionId") == null) {
            response.sendRedirect(request.getContextPath() + "/AuthServlet?accion=recuperar");
            return;
        }

        request.getRequestDispatcher("/WEB-INF/views/auth/restablecer-password.jsp").forward(request, response);
    }

    /**
     * Muestra el menú interno.
     * Esta acción ya exige una sesión válida.
     */
    private void mostrarMenu(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute("usuarioSesion") == null) {
            response.sendRedirect(request.getContextPath() + "/AuthServlet?accion=login");
            return;
        }

        request.getRequestDispatcher("/WEB-INF/views/paciente/menu.jsp").forward(request, response);
    }

    /**
     * Cierra la sesión actual y devuelve al login.
     */
    private void logout(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        HttpSession session = request.getSession(false);

        if (session != null) {
            session.invalidate();
        }

        response.sendRedirect(request.getContextPath() + "/AuthServlet?accion=login");
    }

    /**
     * Procesa el inicio de sesión.
     *
     * Flujo:
     * - valida credenciales en service
     * - carga el perfil doctor
     * - crea sesión
     * - redirige al menú interno
     */
    private void procesarLogin(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        String email = RequestUtil.param(request, "email");
        String password = RequestUtil.param(request, "password");

        UsuarioCuenta usuario = authService.login(email, password);
        Doctor doctor = doctorService.obtenerDoctorPorUsuarioCuentaId(usuario.getId());

        HttpSession session = request.getSession(true);
        session.setAttribute("usuarioSesion", usuario);
        session.setAttribute("doctorSesion", doctor);

        response.sendRedirect(request.getContextPath() + "/AuthServlet?accion=menu");
    }

    /**
     * Procesa el registro inicial de la cuenta + doctor.
     */
    private void procesarRegistro(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        String email = RequestUtil.param(request, "email");
        String password = RequestUtil.param(request, "password");
        String magicWord = RequestUtil.param(request, "magicWord");
        String primerNombre = RequestUtil.param(request, "primerNombre");
        String segundoNombre = RequestUtil.param(request, "segundoNombre");
        String primerApellido = RequestUtil.param(request, "primerApellido");
        String segundoApellido = RequestUtil.param(request, "segundoApellido");
        String cedula = RequestUtil.param(request, "cedula");
        String tarjetaProfesional = RequestUtil.param(request, "tarjetaProfesional");
        int especialidad = RequestUtil.paramInt(request, "especialidad");
        String telefono = RequestUtil.param(request, "telefono");
        String fotoUrl = RequestUtil.param(request, "fotoUrl");

        authService.registrarCuentaDoctor(
                email,
                password,
                magicWord,
                primerNombre,
                segundoNombre,
                primerApellido,
                segundoApellido,
                cedula,
                tarjetaProfesional,
                especialidad,
                telefono,
                fotoUrl
        );

        response.sendRedirect(request.getContextPath() + "/AuthServlet?accion=login");
    }

    /**
     * Valida el flujo de recuperación por email + magic_word.
     * Si es correcto, deja el id del usuario en sesión temporal.
     */
    private void procesarVerificarRecuperacion(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        String email = RequestUtil.param(request, "email");
        String magicWord = RequestUtil.param(request, "magicWord");

        UsuarioCuenta usuario = authService.verificarRecuperacion(email, magicWord);

        HttpSession session = request.getSession(true);
        session.setAttribute("usuarioRecuperacionId", usuario.getId());

        response.sendRedirect(request.getContextPath() + "/AuthServlet?accion=restablecer");
    }

    /**
     * Procesa el cambio de contraseña después de validar la recuperación.
     */
    private void procesarRestablecerPassword(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute("usuarioRecuperacionId") == null) {
            response.sendRedirect(request.getContextPath() + "/AuthServlet?accion=recuperar");
            return;
        }

        int usuarioId = (Integer) session.getAttribute("usuarioRecuperacionId");
        String nuevaPassword = RequestUtil.param(request, "nuevaPassword");

        authService.restablecerPassword(usuarioId, nuevaPassword);

        session.removeAttribute("usuarioRecuperacionId");

        response.sendRedirect(request.getContextPath() + "/AuthServlet?accion=login");
    }
}