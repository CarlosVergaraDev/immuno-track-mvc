package com.mycompany.immunotrack.dao.auth;

import com.mycompany.immunotrack.conexion.ConexionDB;
import com.mycompany.immunotrack.modelo.auth.UsuarioCuenta;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * DAO encargado del acceso a datos de la entidad UsuarioCuenta.
 *
 * Responsabilidad:
 * - consultar usuarios por email
 * - insertar cuentas nuevas
 * - validar recuperación por email + magic_word
 * - actualizar contraseña
 *
 * Importante:
 * - aquí NO se valida formato de correo ni fortaleza de contraseña
 * - esas validaciones pertenecen a la capa service
 */
public class UsuarioCuentaDAO {

    /**
     * Busca una cuenta por correo.
     *
     * Uso típico:
     * - validar que un email no esté repetido al registrar
     * - localizar la cuenta durante el login
     *
     * @param email correo a consultar
     * @return UsuarioCuenta si existe, null si no existe
     */
    public UsuarioCuenta buscarPorEmail(String email) {
        String sql = "SELECT id, email, password_hash, magic_word, estado_cuenta "
                   + "FROM usuario_cuenta "
                   + "WHERE email = ?";

        try (Connection con = ConexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, email);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearUsuario(rs);
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error al buscar usuario por email.", e);
        }

        return null;
    }

    /**
     * Inserta una nueva cuenta usando una conexión ya abierta.
     *
     * Por qué recibe Connection:
     * - porque el registro del doctor debe ser transaccional
     * - primero se inserta usuario_cuenta
     * - luego se inserta doctor
     * - ambos pasos deben pertenecer a la misma transacción
     *
     * @param con conexión activa
     * @param usuario objeto a insertar
     * @return id generado de usuario_cuenta
     * @throws SQLException si falla el INSERT o la recuperación del id
     */
    public int insertar(Connection con, UsuarioCuenta usuario) throws SQLException {
        String sql = "INSERT INTO usuario_cuenta (email, password_hash, magic_word, estado_cuenta) "
                   + "VALUES (?, ?, ?, ?)";

        try (PreparedStatement ps = con.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, usuario.getEmail());
            ps.setString(2, usuario.getPasswordHash());
            ps.setString(3, usuario.getMagicWord());
            ps.setString(4, usuario.getEstadoCuenta());

            int filas = ps.executeUpdate();

            if (filas == 0) {
                throw new SQLException("No se pudo insertar la cuenta del usuario.");
            }

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }

        throw new SQLException("No se pudo obtener el id generado de usuario_cuenta.");
    }

    /**
     * Busca una cuenta usando email + magic_word.
     *
     * Uso típico:
     * - flujo de recuperación de contraseña
     *
     * @param email correo del usuario
     * @param magicWord palabra de recuperación
     * @return UsuarioCuenta si coincide, null si no coincide
     */
    public UsuarioCuenta buscarPorEmailYMagicWord(String email, String magicWord) {
        String sql = "SELECT id, email, password_hash, magic_word, estado_cuenta "
                   + "FROM usuario_cuenta "
                   + "WHERE email = ? AND magic_word = ?";

        try (Connection con = ConexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, email);
            ps.setString(2, magicWord);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearUsuario(rs);
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error al validar recuperación de cuenta.", e);
        }

        return null;
    }

    /**
     * Actualiza el hash de contraseña de una cuenta existente.
     *
     * @param usuarioId id de usuario_cuenta
     * @param nuevoPasswordHash nuevo hash calculado en service
     */
    public void actualizarPassword(int usuarioId, String nuevoPasswordHash) {
        String sql = "UPDATE usuario_cuenta "
                   + "SET password_hash = ? "
                   + "WHERE id = ?";

        try (Connection con = ConexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, nuevoPasswordHash);
            ps.setInt(2, usuarioId);

            int filas = ps.executeUpdate();

            if (filas == 0) {
                throw new RuntimeException("No se actualizó la contraseña del usuario.");
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error al actualizar la contraseña.", e);
        }
    }

    /**
     * Reconstruye un objeto UsuarioCuenta a partir de una fila SQL.
     *
     * @param rs fila actual del ResultSet
     * @return objeto UsuarioCuenta listo para usar en la capa Java
     * @throws SQLException si falla la lectura de columnas
     */
    private UsuarioCuenta mapearUsuario(ResultSet rs) throws SQLException {
        UsuarioCuenta usuario = new UsuarioCuenta();
        usuario.setId(rs.getInt("id"));
        usuario.setEmail(rs.getString("email"));
        usuario.setPasswordHash(rs.getString("password_hash"));
        usuario.setMagicWord(rs.getString("magic_word"));
        usuario.setEstadoCuenta(rs.getString("estado_cuenta"));
        return usuario;
    }
}