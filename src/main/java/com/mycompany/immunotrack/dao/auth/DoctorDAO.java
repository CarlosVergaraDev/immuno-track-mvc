package com.mycompany.immunotrack.dao.auth;

import com.mycompany.immunotrack.conexion.ConexionDB;
import com.mycompany.immunotrack.modelo.auth.Doctor;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * DAO encargado del acceso a datos del perfil profesional del doctor.
 *
 * Responsabilidad:
 * - insertar el perfil del doctor durante el registro
 * - consultar el doctor autenticado por usuario_cuenta_id
 * - recuperar el doctor por id cuando sea necesario
 *
 * Nota:
 * La creación del doctor debe vivir en la misma transacción
 * que la creación de usuario_cuenta.
 */
public class DoctorDAO {

    /**
     * Inserta el perfil del doctor usando una conexión ya abierta.
     *
     * Esto permite que usuario_cuenta y doctor se registren
     * como una sola operación transaccional.
     *
     * @param con conexión activa
     * @param doctor objeto doctor a insertar
     * @return id generado de doctor
     * @throws SQLException si falla el INSERT
     */
    public int insertar(Connection con, Doctor doctor) throws SQLException {
        String sql = "INSERT INTO doctor ("
                   + "usuario_cuenta_id, "
                   + "primer_nombre, "
                   + "segundo_nombre, "
                   + "primer_apellido, "
                   + "segundo_apellido, "
                   + "cedula, "
                   + "tarjeta_profesional, "
                   + "especialidad, "
                   + "telefono, "
                   + "foto_url"
                   + ") VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement ps = con.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, doctor.getUsuarioCuentaId());
            ps.setString(2, doctor.getPrimerNombre());
            ps.setString(3, doctor.getSegundoNombre());
            ps.setString(4, doctor.getPrimerApellido());
            ps.setString(5, doctor.getSegundoApellido());
            ps.setString(6, doctor.getCedula());
            ps.setString(7, doctor.getTarjetaProfesional());
            ps.setInt(8, doctor.getEspecialidad());
            ps.setString(9, doctor.getTelefono());
            ps.setString(10, doctor.getFotoUrl());

            int filas = ps.executeUpdate();

            if (filas == 0) {
                throw new SQLException("No se pudo insertar el doctor.");
            }

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }

        throw new SQLException("No se pudo obtener el id generado del doctor.");
    }

    /**
     * Busca el perfil del doctor a partir del id de usuario_cuenta.
     *
     * Uso típico:
     * - después del login
     * - para cargar la sesión
     * - para mostrar el nombre del doctor en menú interno
     *
     * @param usuarioCuentaId id de la cuenta autenticada
     * @return Doctor si existe, null si no existe
     */
    public Doctor buscarPorUsuarioCuentaId(int usuarioCuentaId) {
        String sql = "SELECT "
                   + "id, "
                   + "usuario_cuenta_id, "
                   + "primer_nombre, "
                   + "segundo_nombre, "
                   + "primer_apellido, "
                   + "segundo_apellido, "
                   + "cedula, "
                   + "tarjeta_profesional, "
                   + "especialidad, "
                   + "telefono, "
                   + "foto_url "
                   + "FROM doctor "
                   + "WHERE usuario_cuenta_id = ?";

        try (Connection con = ConexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, usuarioCuentaId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearDoctor(rs);
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error al buscar doctor por usuario_cuenta_id.", e);
        }

        return null;
    }

    /**
     * Busca un doctor por su id.
     *
     * @param doctorId id del doctor
     * @return Doctor encontrado o null
     */
    public Doctor buscarPorId(int doctorId) {
        String sql = "SELECT "
                   + "id, "
                   + "usuario_cuenta_id, "
                   + "primer_nombre, "
                   + "segundo_nombre, "
                   + "primer_apellido, "
                   + "segundo_apellido, "
                   + "cedula, "
                   + "tarjeta_profesional, "
                   + "especialidad, "
                   + "telefono, "
                   + "foto_url "
                   + "FROM doctor "
                   + "WHERE id = ?";

        try (Connection con = ConexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, doctorId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearDoctor(rs);
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error al buscar doctor por id.", e);
        }

        return null;
    }

    /**
     * Convierte una fila SQL en un objeto Doctor.
     *
     * @param rs fila actual del ResultSet
     * @return objeto Doctor reconstruido
     * @throws SQLException si ocurre un error al leer columnas
     */
    private Doctor mapearDoctor(ResultSet rs) throws SQLException {
        Doctor doctor = new Doctor();
        doctor.setId(rs.getInt("id"));
        doctor.setUsuarioCuentaId(rs.getInt("usuario_cuenta_id"));
        doctor.setPrimerNombre(rs.getString("primer_nombre"));
        doctor.setSegundoNombre(rs.getString("segundo_nombre"));
        doctor.setPrimerApellido(rs.getString("primer_apellido"));
        doctor.setSegundoApellido(rs.getString("segundo_apellido"));
        doctor.setCedula(rs.getString("cedula"));
        doctor.setTarjetaProfesional(rs.getString("tarjeta_profesional"));
        doctor.setEspecialidad(rs.getInt("especialidad"));
        doctor.setTelefono(rs.getString("telefono"));
        doctor.setFotoUrl(rs.getString("foto_url"));
        return doctor;
    }
}