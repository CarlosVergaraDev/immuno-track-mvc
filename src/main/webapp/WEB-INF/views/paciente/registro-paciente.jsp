<%-- 
    Document   : registro-paciente
    Created on : 19/04/2026, 7:31:04 p. m.
    Author     : Carlos Vergara
--%>

<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List" %>
<%@ page import="jakarta.servlet.http.HttpServletRequest" %>
<%@ page import="com.mycompany.immunotrack.modelo.auth.Doctor" %>
<%@ page import="com.mycompany.immunotrack.modelo.paciente.Paciente" %>
<%@ page import="com.mycompany.immunotrack.modelo.catalogo.TipoDocumento" %>
<%@ page import="com.mycompany.immunotrack.modelo.catalogo.Genero" %>
<%@ page import="com.mycompany.immunotrack.modelo.catalogo.Departamento" %>
<%@ page import="com.mycompany.immunotrack.modelo.catalogo.Ciudad" %>
<%@ page import="com.mycompany.immunotrack.modelo.catalogo.EstadoCivil" %>
<%@ page import="com.mycompany.immunotrack.modelo.catalogo.EpsAseguradora" %>

<%!
    /*
        Escapa texto antes de imprimirlo en HTML.

        Se usa para evitar que caracteres especiales escritos por el usuario
        rompan la estructura del documento o se interpreten como código HTML.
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
        Recupera un valor enviado por formulario.

        Si el request trae un parámetro, se usa ese valor.
        Si no existe, se usa el valor de respaldo, normalmente tomado
        del objeto Paciente cargado desde la base de datos.
    */
    private String field(HttpServletRequest request, String nombreParametro, String respaldo) {
        String valor = request.getParameter(nombreParametro);
        return valor != null ? valor : (respaldo != null ? respaldo : "");
    }

    /*
        Marca como seleccionada una opción de un select cuando coincide
        con el valor actual del formulario.
    */
    private String selected(String valorActual, int codigo) {
        return String.valueOf(codigo).equals(valorActual) ? "selected" : "";
    }
%>

<%
    /*
        Doctor autenticado en la sesión actual.
        Este dato fue almacenado al iniciar sesión correctamente.
    */
    Doctor doctorSesion = (Doctor) session.getAttribute("doctorSesion");

    /*
        Paciente enviado por PacienteServlet.

        Si paciente es null:
        - la pantalla funciona como nuevo registro.

        Si paciente existe:
        - la pantalla funciona como vista o edición.
    */
    Paciente paciente = (Paciente) request.getAttribute("paciente");

    /*
        Bandera enviada por el Servlet cuando se abre el registro
        en modo edición.
    */
    Boolean modoEdicionAttr = (Boolean) request.getAttribute("modoEdicion");
    boolean modoEdicion = Boolean.TRUE.equals(modoEdicionAttr);

    /*
        Estados funcionales de la pantalla.
    */
    boolean modoNuevo = paciente == null;
    boolean modoVista = paciente != null && !modoEdicion;

    /*
        En modo vista los campos quedan bloqueados.
        En modo nuevo y edición quedan habilitados.
    */
    String disabled = modoVista ? "disabled" : "";

    /*
        Acción que se enviará al PacienteServlet.
        - guardar: nuevo paciente
        - actualizar: paciente existente
    */
    String accionFormulario = modoEdicion ? "actualizar" : "guardar";

    /*
        Catálogos requeridos para los desplegables del formulario.
    */
    List<TipoDocumento> listaTiposDocumento = (List<TipoDocumento>) request.getAttribute("listaTiposDocumento");
    List<Genero> listaGeneros = (List<Genero>) request.getAttribute("listaGeneros");
    List<Departamento> listaDepartamentos = (List<Departamento>) request.getAttribute("listaDepartamentos");
    List<Ciudad> listaCiudades = (List<Ciudad>) request.getAttribute("listaCiudades");
    List<EstadoCivil> listaEstadosCiviles = (List<EstadoCivil>) request.getAttribute("listaEstadosCiviles");
    List<EpsAseguradora> listaEpsAseguradoras = (List<EpsAseguradora>) request.getAttribute("listaEpsAseguradoras");

    /*
        Lista lateral de pacientes.
        Permite mantener la navegación disponible desde esta misma pantalla.
    */
    List<Paciente> listaPacientes = (List<Paciente>) request.getAttribute("listaPacientes");

    /*
        Mensaje de error controlado enviado desde el Servlet.
    */
    String mensajeError = (String) request.getAttribute("mensajeError");

    /*
        Imagen temporal del doctor para esta versión académica.
        Más adelante puede reemplazarse por la foto real del perfil médico.
    */
    String fotoDoctorDefault = "https://i.ibb.co/sp3ddZHQ/Gemini-Generated-Image-u0k4pfu0k4pfu0k4.png";

    /*
        Nombre visible del doctor autenticado.
    */
    String nombreDoctor = doctorSesion != null ? doctorSesion.getNombreCompleto() : "Doctor";

    /*
        Valores actuales del formulario.

        Orden de prioridad:
        1. Parámetros reenviados desde el formulario.
        2. Datos del paciente cargado.
        3. Valor vacío o valor por defecto.
    */
    String fotoUrl = field(request, "fotoUrl", paciente != null ? paciente.getFotoUrl() : "");
    String tipoDocumento = field(request, "tipoDocumento", paciente != null ? String.valueOf(paciente.getTipoDocumento()) : "");
    String numeroDocumento = field(request, "numeroDocumento", paciente != null ? paciente.getNumeroDocumento() : "");
    String primerNombre = field(request, "primerNombre", paciente != null ? paciente.getPrimerNombre() : "");
    String segundoNombre = field(request, "segundoNombre", paciente != null ? paciente.getSegundoNombre() : "");
    String primerApellido = field(request, "primerApellido", paciente != null ? paciente.getPrimerApellido() : "");
    String segundoApellido = field(request, "segundoApellido", paciente != null ? paciente.getSegundoApellido() : "");
    String genero = field(request, "genero", paciente != null ? String.valueOf(paciente.getGenero()) : "");
    String fechaNacimiento = field(request, "fechaNacimiento", paciente != null && paciente.getFechaNacimiento() != null ? paciente.getFechaNacimiento().toString() : "");
    String departamento = field(request, "departamento", paciente != null ? String.valueOf(paciente.getDepartamento()) : "");
    String ciudad = field(request, "ciudad", paciente != null ? String.valueOf(paciente.getCiudad()) : "");
    String estadoCivil = field(request, "estadoCivil", paciente != null ? String.valueOf(paciente.getEstadoCivil()) : "");
    String ocupacion = field(request, "ocupacion", paciente != null ? paciente.getOcupacion() : "");
    String epsAseguradora = field(request, "epsAseguradora", paciente != null ? String.valueOf(paciente.getEpsAseguradora()) : "");
    String telefono = field(request, "telefono", paciente != null ? paciente.getTelefono() : "");
    String email = field(request, "email", paciente != null ? paciente.getEmail() : "");
    String estado = field(request, "estado", paciente != null ? paciente.getEstado() : "ACTIVO");
%>

<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">

    <!--
        Permite que la pantalla se adapte correctamente
        en escritorio, tablet y móvil.
    -->
    <meta name="viewport" content="width=device-width, initial-scale=1.0">

    <title>IMT | Registro de Paciente</title>

    <!--
        Bootstrap se utiliza como base estructural y responsive.
    -->
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">

    <!--
        Estilos internos del sistema clínico.
    -->
    <link href="<%= request.getContextPath() %>/assets/css/app.css" rel="stylesheet">
</head>

<body>

<div class="imt-shell">

    <!--
        Barra superior global del sistema.
    -->
    <header class="imt-topbar">
        
        <!-- logo -->       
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

            <!--
                Botón visible reservado para dark mode.
                La lógica se implementará más adelante.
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
            Permite buscar y navegar entre pacientes ya registrados.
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
            Área principal del formulario de paciente.
        -->
        <section class="workspace">
            <div class="patient-workspace-card">

                <!--
                    Cabecera reutilizable del paciente.

                    Si no existe paciente:
                    - muestra REGISTRO.

                    Si existe paciente:
                    - muestra avatar/foto del paciente.
                    - muestra nombre completo.
                    - muestra tabs Registro, Historia, Medicina y Control.
                -->
                <jsp:include page="paciente-header.jsp">
                    <jsp:param name="activeTab" value="registro" />
                </jsp:include>

                <% if (mensajeError != null && !mensajeError.trim().isEmpty()) { %>
                    <div class="patient-form-alert">
                        <%= h(mensajeError) %>
                    </div>
                <% } %>

                <form method="post" action="<%= request.getContextPath() %>/PacienteServlet">

                    <input type="hidden" name="accion" value="<%= accionFormulario %>">

                    <% if (paciente != null) { %>
                        <input type="hidden" name="idPaciente" value="<%= paciente.getId() %>">
                    <% } %>

                    <input type="hidden" name="estado" value="<%= h(estado) %>">

                    <div class="patient-form-grid">

                        <div class="patient-form-group">
                            <label for="tipoDocumento">Documento</label>
                            <select id="tipoDocumento" name="tipoDocumento" <%= disabled %> required>
                                <option value="">Seleccione</option>

                                <% if (listaTiposDocumento != null) {
                                       for (TipoDocumento item : listaTiposDocumento) { %>
                                           <option value="<%= item.getCodigo() %>" <%= selected(tipoDocumento, item.getCodigo()) %>>
                                               <%= h(item.getNombre()) %>
                                           </option>
                                <%     }
                                   } %>
                            </select>
                        </div>

                        <div class="patient-form-group">
                            <label for="numeroDocumento">Número</label>
                            <input id="numeroDocumento"
                                   type="text"
                                   name="numeroDocumento"
                                   value="<%= h(numeroDocumento) %>"
                                   <%= disabled %>
                                   required>
                        </div>

                        <div class="patient-form-group">
                            <label for="fotoUrl">Imagen</label>
                            <input id="fotoUrl"
                                   type="text"
                                   name="fotoUrl"
                                   placeholder="https://..."
                                   value="<%= h(fotoUrl) %>"
                                   <%= disabled %>>
                        </div>

                        <div class="patient-form-group">
                            <label for="primerNombre">Primer nombre</label>
                            <input id="primerNombre"
                                   type="text"
                                   name="primerNombre"
                                   value="<%= h(primerNombre) %>"
                                   <%= disabled %>
                                   required>
                        </div>

                        <div class="patient-form-group">
                            <label for="segundoNombre">Segundo nombre</label>
                            <input id="segundoNombre"
                                   type="text"
                                   name="segundoNombre"
                                   value="<%= h(segundoNombre) %>"
                                   <%= disabled %>>
                        </div>

                        <div class="patient-form-group">
                            <label for="primerApellido">Primer apellido</label>
                            <input id="primerApellido"
                                   type="text"
                                   name="primerApellido"
                                   value="<%= h(primerApellido) %>"
                                   <%= disabled %>
                                   required>
                        </div>

                        <div class="patient-form-group">
                            <label for="segundoApellido">Segundo apellido</label>
                            <input id="segundoApellido"
                                   type="text"
                                   name="segundoApellido"
                                   value="<%= h(segundoApellido) %>"
                                   <%= disabled %>>
                        </div>

                        <div class="patient-form-group">
                            <label for="genero">Género</label>
                            <select id="genero" name="genero" <%= disabled %> required>
                                <option value="">Seleccione</option>

                                <% if (listaGeneros != null) {
                                       for (Genero item : listaGeneros) { %>
                                           <option value="<%= item.getCodigo() %>" <%= selected(genero, item.getCodigo()) %>>
                                               <%= h(item.getNombre()) %>
                                           </option>
                                <%     }
                                   } %>
                            </select>
                        </div>

                        <div class="patient-form-group">
                            <label for="fechaNacimiento">Fecha de nacimiento</label>
                            <input id="fechaNacimiento"
                                   type="date"
                                   name="fechaNacimiento"
                                   value="<%= h(fechaNacimiento) %>"
                                   <%= disabled %>
                                   required>
                        </div>

                        <div class="patient-form-group">
                            <label for="departamento">Departamento</label>
                            <select id="departamento" name="departamento" <%= disabled %> required>
                                <option value="">Seleccione</option>

                                <% if (listaDepartamentos != null) {
                                       for (Departamento item : listaDepartamentos) { %>
                                           <option value="<%= item.getCodigo() %>" <%= selected(departamento, item.getCodigo()) %>>
                                               <%= h(item.getNombre()) %>
                                           </option>
                                <%     }
                                   } %>
                            </select>
                        </div>

                        <div class="patient-form-group">
                            <label for="ciudad">Ciudad</label>
                            <select id="ciudad" name="ciudad" <%= disabled %> required>
                                <option value="" data-departamento="">Seleccione</option>

                                <% if (listaCiudades != null) {
                                       for (Ciudad item : listaCiudades) { %>

                                           <%--
                                               Cada ciudad conserva el departamento al que pertenece.
                                               Esto permite filtrar el desplegable sin recargar la página.
                                           --%>
                                           <option
                                               value="<%= item.getCodigo() %>"
                                               data-departamento="<%= item.getDepartamentoCodigo() %>"
                                               <%= selected(ciudad, item.getCodigo()) %>>
                                               <%= h(item.getNombre()) %>
                                           </option>

                                <%     }
                                   } %>
                            </select>
                        </div>

                        <div class="patient-form-group">
                            <label for="estadoCivil">Estado civil</label>
                            <select id="estadoCivil" name="estadoCivil" <%= disabled %> required>
                                <option value="">Seleccione</option>

                                <% if (listaEstadosCiviles != null) {
                                       for (EstadoCivil item : listaEstadosCiviles) { %>
                                           <option value="<%= item.getCodigo() %>" <%= selected(estadoCivil, item.getCodigo()) %>>
                                               <%= h(item.getNombre()) %>
                                           </option>
                                <%     }
                                   } %>
                            </select>
                        </div>

                        <div class="patient-form-group">
                            <label for="ocupacion">Ocupación</label>
                            <input id="ocupacion"
                                   type="text"
                                   name="ocupacion"
                                   value="<%= h(ocupacion) %>"
                                   <%= disabled %>>
                        </div>

                        <div class="patient-form-group">
                            <label for="epsAseguradora">EPS / Aseguradora</label>
                            <select id="epsAseguradora" name="epsAseguradora" <%= disabled %> required>
                                <option value="">Seleccione</option>

                                <% if (listaEpsAseguradoras != null) {
                                       for (EpsAseguradora item : listaEpsAseguradoras) { %>
                                           <option value="<%= item.getCodigo() %>" <%= selected(epsAseguradora, item.getCodigo()) %>>
                                               <%= h(item.getNombre()) %>
                                           </option>
                                <%     }
                                   } %>
                            </select>
                        </div>

                        <div class="patient-form-group">
                            <label for="telefono">Teléfono</label>
                            <input id="telefono"
                                   type="text"
                                   name="telefono"
                                   value="<%= h(telefono) %>"
                                   <%= disabled %>
                                   required>
                        </div>

                        <div class="patient-form-group">
                            <label for="email">Email</label>
                            <input id="email"
                                   type="email"
                                   name="email"
                                   value="<%= h(email) %>"
                                   <%= disabled %>
                                   required>
                        </div>
                    </div>

                    <div class="patient-form-actions">

                        <% if (modoNuevo) { %>

                            <a class="patient-action-btn patient-action-secondary"
                               href="<%= request.getContextPath() %>/PacienteServlet?accion=menu">
                                Cancelar
                            </a>

                            <button type="submit" class="patient-action-btn patient-action-primary">
                                Guardar
                            </button>

                        <% } else if (modoVista) { %>

                            <a class="patient-action-btn patient-action-danger"
                               href="<%= request.getContextPath() %>/PacienteServlet?accion=eliminar&id=<%= paciente.getId() %>"
                               onclick="return confirm('¿Desea eliminar este paciente?');">
                                Eliminar
                            </a>

                            <a class="patient-action-btn patient-action-secondary"
                               href="<%= request.getContextPath() %>/PacienteServlet?accion=editar&id=<%= paciente.getId() %>">
                                Editar
                            </a>

                            <button type="button" class="patient-action-btn patient-action-disabled" disabled>
                                Guardar
                            </button>

                        <% } else { %>

                            <a class="patient-action-btn patient-action-secondary"
                               href="<%= request.getContextPath() %>/PacienteServlet?accion=ver&id=<%= paciente.getId() %>">
                                Cancelar
                            </a>

                            <button type="submit" class="patient-action-btn patient-action-primary">
                                Guardar
                            </button>

                        <% } %>

                    </div>
                </form>
            </div>
        </section>
    </main>
</div>

<!--
    Bootstrap JS queda disponible para componentes interactivos futuros.
-->
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>

<script>
    /*
        Filtra el listado de ciudades según el departamento seleccionado.

        La información ya viene desde Java y la base de datos:
        - el Servlet carga todas las ciudades;
        - cada option conserva su departamento en data-departamento;
        - el navegador solo muestra las ciudades compatibles.

        Esto mejora la experiencia de usuario sin cambiar la lógica de persistencia.
    */
    document.addEventListener('DOMContentLoaded', function () {
        const departamentoSelect = document.getElementById('departamento');
        const ciudadSelect = document.getElementById('ciudad');

        if (!departamentoSelect || !ciudadSelect) {
            return;
        }

        function filtrarCiudadesPorDepartamento(limpiarSeleccion) {
            const departamentoSeleccionado = departamentoSelect.value;
            const opcionesCiudad = ciudadSelect.querySelectorAll('option');

            opcionesCiudad.forEach(function (opcion) {
                const esOpcionInicial = opcion.value === "";
                const departamentoCiudad = opcion.getAttribute('data-departamento');
                const perteneceAlDepartamento = departamentoCiudad === departamentoSeleccionado;

                if (esOpcionInicial || (departamentoSeleccionado && perteneceAlDepartamento)) {
                    opcion.hidden = false;
                    opcion.disabled = false;
                } else {
                    opcion.hidden = true;
                    opcion.disabled = true;
                }
            });

            /*
                Si el usuario cambia de departamento, se limpia la ciudad.
                Así se evita conservar una ciudad de otro departamento.
            */
            if (limpiarSeleccion) {
                ciudadSelect.value = "";
            }

            /*
                Si la ciudad seleccionada quedó deshabilitada por el filtro,
                se limpia automáticamente.
            */
            const opcionActual = ciudadSelect.options[ciudadSelect.selectedIndex];

            if (opcionActual && opcionActual.disabled) {
                ciudadSelect.value = "";
            }
        }

        /*
            Primera carga:
            - conserva ciudad si el paciente ya existe;
            - deja solo "Seleccione" si es un registro nuevo.
        */
        filtrarCiudadesPorDepartamento(false);

        /*
            Cambio manual de departamento.
        */
        departamentoSelect.addEventListener('change', function () {
            filtrarCiudadesPorDepartamento(true);
        });
    });
</script>

</body>
</html>