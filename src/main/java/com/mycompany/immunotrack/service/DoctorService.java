package com.mycompany.immunotrack.service;

import com.mycompany.immunotrack.dao.auth.DoctorDAO;
import com.mycompany.immunotrack.modelo.auth.Doctor;

/**
 * Service del perfil profesional del doctor.
 *
 * Responsabilidad actual:
 * - recuperar el doctor autenticado a partir de usuario_cuenta_id
 *
 * En esta fase todavía no estamos implementando:
 * - edición del perfil del doctor
 * - cambio de email
 * - cambio de contraseña
 * - eliminación de cuenta
 *
 * Pero esta clase ya queda lista como capa intermedia
 * entre el Servlet y el DAO.
 */
public class DoctorService {

    /**
     * DAO de acceso a datos del doctor.
     */
    private final DoctorDAO doctorDAO = new DoctorDAO();

    /**
     * Obtiene el perfil del doctor asociado a una cuenta de usuario.
     *
     * Flujo:
     * - valida que el id recibido sea válido
     * - consulta el DAO
     * - si no existe, lanza una excepción controlada
     *
     * @param usuarioCuentaId id de la tabla usuario_cuenta
     * @return Doctor encontrado
     */
    public Doctor obtenerDoctorPorUsuarioCuentaId(int usuarioCuentaId) {
        if (usuarioCuentaId <= 0) {
            throw new IllegalArgumentException("El id de usuario no es válido.");
        }

        Doctor doctor = doctorDAO.buscarPorUsuarioCuentaId(usuarioCuentaId);

        if (doctor == null) {
            throw new IllegalArgumentException("No se encontró el perfil del doctor.");
        }

        return doctor;
    }
}