package com.mycompany.immunotrack.service;

import com.mycompany.immunotrack.conexion.ConexionDB;
import com.mycompany.immunotrack.dao.auth.DoctorDAO;
import com.mycompany.immunotrack.dao.auth.UsuarioCuentaDAO;
import com.mycompany.immunotrack.dao.catalogo.EspecialidadMedicaDAO;
import com.mycompany.immunotrack.modelo.auth.Doctor;
import com.mycompany.immunotrack.modelo.auth.UsuarioCuenta;
import com.mycompany.immunotrack.modelo.catalogo.EspecialidadMedica;
import com.mycompany.immunotrack.util.PasswordUtil;
import com.mycompany.immunotrack.util.ValidacionUtil;

import java.sql.Connection;
import java.sql.SQLException;

/**
 * Service principal del módulo de autenticación.
 *
 * Responsabilidad:
 * - validar datos de registro y login
 * - coordinar la creación transaccional de usuario + doctor
 * - validar recuperación de contraseña
 * - actualizar contraseña
 *
 * Esta clase sí contiene reglas de negocio.
 * No ejecuta SQL directo: delega al DAO.
 */
public class AuthService {

    private final UsuarioCuentaDAO usuarioCuentaDAO = new UsuarioCuentaDAO();
    private final DoctorDAO doctorDAO = new DoctorDAO();
    private final EspecialidadMedicaDAO especialidadMedicaDAO = new EspecialidadMedicaDAO();

    /**
     * Registra una nueva cuenta de doctor.
     *
     * Flujo:
     * 1. valida los campos
     * 2. verifica que el email no exista
     * 3. valida que la especialidad exista
     * 4. abre una transacción
     * 5. inserta usuario_cuenta
     * 6. inserta doctor
     * 7. confirma la transacción
     *
     * Si algo falla:
     * - hace rollback
     * - lanza una excepción clara
     */
    public void registrarCuentaDoctor(String email,
                                      String passwordPlano,
                                      String magicWord,
                                      String primerNombre,
                                      String segundoNombre,
                                      String primerApellido,
                                      String segundoApellido,
                                      String cedula,
                                      String tarjetaProfesional,
                                      int especialidadId,
                                      String telefono,
                                      String fotoUrl) {

        String emailLimpio = ValidacionUtil.validarCorreo(email);
        validarPassword(passwordPlano);

        String magicWordLimpia = ValidacionUtil.validarLongitud(
                magicWord, "La clave de recuperación", 3, 100
        );

        String primerNombreLimpio = ValidacionUtil.textoObligatorio(primerNombre, "El primer nombre");
        String primerApellidoLimpio = ValidacionUtil.textoObligatorio(primerApellido, "El primer apellido");
        String cedulaLimpia = ValidacionUtil.textoObligatorio(cedula, "La cédula");
        String tarjetaLimpia = ValidacionUtil.textoObligatorio(tarjetaProfesional, "La tarjeta profesional");
        String telefonoLimpio = ValidacionUtil.textoObligatorio(telefono, "El teléfono");

        if (usuarioCuentaDAO.buscarPorEmail(emailLimpio) != null) {
            throw new IllegalArgumentException("Ya existe una cuenta registrada con ese correo.");
        }

        EspecialidadMedica especialidad = especialidadMedicaDAO.buscarPorId(especialidadId);
        if (especialidad == null) {
            throw new IllegalArgumentException("La especialidad seleccionada no es válida.");
        }

        String passwordHash = PasswordUtil.hash(passwordPlano);

        UsuarioCuenta usuario = new UsuarioCuenta(
                emailLimpio,
                passwordHash,
                magicWordLimpia,
                "ACTIVA"
        );

        Doctor doctor = new Doctor();
        doctor.setPrimerNombre(primerNombreLimpio);
        doctor.setSegundoNombre(segundoNombre == null || segundoNombre.trim().isEmpty() ? null : segundoNombre.trim());
        doctor.setPrimerApellido(primerApellidoLimpio);
        doctor.setSegundoApellido(segundoApellido == null || segundoApellido.trim().isEmpty() ? null : segundoApellido.trim());
        doctor.setCedula(cedulaLimpia);
        doctor.setTarjetaProfesional(tarjetaLimpia);
        doctor.setEspecialidad(especialidadId);
        doctor.setTelefono(telefonoLimpio);
        doctor.setFotoUrl(fotoUrl == null || fotoUrl.trim().isEmpty() ? null : fotoUrl.trim());

        try (Connection con = ConexionDB.obtenerConexion()) {
            con.setAutoCommit(false);

            try {
                int usuarioId = usuarioCuentaDAO.insertar(con, usuario);
                doctor.setUsuarioCuentaId(usuarioId);

                doctorDAO.insertar(con, doctor);

                con.commit();

            } catch (SQLException e) {
                con.rollback();
                throw new RuntimeException("No se pudo completar el registro del doctor.", e);
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error de conexión al registrar la cuenta.", e);
        }
    }

    /**
     * Valida un inicio de sesión.
     *
     * @param email correo ingresado
     * @param passwordPlano contraseña en texto plano
     * @return UsuarioCuenta autenticado
     */
    public UsuarioCuenta login(String email, String passwordPlano) {
        String emailLimpio = ValidacionUtil.validarCorreo(email);
        String passwordLimpia = ValidacionUtil.textoObligatorio(passwordPlano, "La contraseña");

        UsuarioCuenta usuario = usuarioCuentaDAO.buscarPorEmail(emailLimpio);

        if (usuario == null) {
            throw new IllegalArgumentException("Correo o contraseña incorrectos.");
        }

        if (!usuario.isActiva()) {
            throw new IllegalArgumentException("La cuenta se encuentra inactiva.");
        }

        if (!PasswordUtil.coinciden(passwordLimpia, usuario.getPasswordHash())) {
            throw new IllegalArgumentException("Correo o contraseña incorrectos.");
        }

        return usuario;
    }

    /**
     * Valida email + magic_word para recuperación.
     *
     * @param email correo de la cuenta
     * @param magicWord palabra de recuperación
     * @return UsuarioCuenta validado
     */
    public UsuarioCuenta verificarRecuperacion(String email, String magicWord) {
        String emailLimpio = ValidacionUtil.validarCorreo(email);
        String magicWordLimpia = ValidacionUtil.textoObligatorio(magicWord, "La clave de recuperación");

        UsuarioCuenta usuario = usuarioCuentaDAO.buscarPorEmailYMagicWord(emailLimpio, magicWordLimpia);

        if (usuario == null) {
            throw new IllegalArgumentException("Los datos de recuperación no coinciden.");
        }

        if (!usuario.isActiva()) {
            throw new IllegalArgumentException("La cuenta se encuentra inactiva.");
        }

        return usuario;
    }

    /**
     * Restablece la contraseña de la cuenta.
     *
     * @param usuarioId id de la cuenta
     * @param nuevaPassword nueva contraseña en texto plano
     */
    public void restablecerPassword(int usuarioId, String nuevaPassword) {
        validarPassword(nuevaPassword);
        String nuevoHash = PasswordUtil.hash(nuevaPassword);
        usuarioCuentaDAO.actualizarPassword(usuarioId, nuevoHash);
    }

    /**
     * Valida la contraseña con la política definida por el proyecto.
     *
     * Reglas:
     * - mínimo 12
     * - máximo 29
     * - al menos una mayúscula
     * - al menos una minúscula
     * - al menos un número
     * - al menos un símbolo
     *
     * @param password contraseña a validar
     */
    private void validarPassword(String password) {
        String limpia = ValidacionUtil.validarLongitud(password, "La contraseña", 12, 29);

        boolean tieneMayuscula = limpia.matches(".*[A-Z].*");
        boolean tieneMinuscula = limpia.matches(".*[a-z].*");
        boolean tieneNumero = limpia.matches(".*\\d.*");
        boolean tieneSimbolo = limpia.matches(".*[^A-Za-z0-9].*");

        if (!tieneMayuscula || !tieneMinuscula || !tieneNumero || !tieneSimbolo) {
            throw new IllegalArgumentException(
                    "La contraseña debe incluir mayúscula, minúscula, número y símbolo."
            );
        }
    }
}