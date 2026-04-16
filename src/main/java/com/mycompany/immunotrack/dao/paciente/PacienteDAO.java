package com.mycompany.immunotrack.dao.paciente;

import com.mycompany.immunotrack.conexion.ConexionDB;
import com.mycompany.immunotrack.modelo.paciente.Paciente;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO principal del módulo paciente.
 *
 * Responsabilidad:
 * - insertar pacientes
 * - listar pacientes de un doctor
 * - buscar por documento/cédula
 * - consultar detalle por id
 * - actualizar
 * - eliminar
 *
 * Importante:
 * Todas las operaciones se hacen bajo el contexto del doctor autenticado.
 * Esto evita mezclar pacientes entre cuentas distintas.
 */
public class PacienteDAO {

    /**
     * Inserta un nuevo paciente.
     *
     * @param paciente objeto paciente validado
     */
    public void insertar(Paciente paciente) {
        String sql = "INSERT INTO paciente ("
                   + "doctor_id, foto_url, tipo_documento, numero_documento, "
                   + "primer_nombre, segundo_nombre, primer_apellido, segundo_apellido, "
                   + "genero, fecha_nacimiento, ciudad, departamento, estado_civil, "
                   + "ocupacion, eps_aseguradora, telefono, email, estado"
                   + ") VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection con = ConexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, paciente.getDoctorId());
            ps.setString(2, paciente.getFotoUrl());
            ps.setInt(3, paciente.getTipoDocumento());
            ps.setString(4, paciente.getNumeroDocumento());
            ps.setString(5, paciente.getPrimerNombre());
            ps.setString(6, paciente.getSegundoNombre());
            ps.setString(7, paciente.getPrimerApellido());
            ps.setString(8, paciente.getSegundoApellido());
            ps.setInt(9, paciente.getGenero());
            ps.setDate(10, paciente.getFechaNacimiento());
            ps.setInt(11, paciente.getCiudad());
            ps.setInt(12, paciente.getDepartamento());
            ps.setInt(13, paciente.getEstadoCivil());
            ps.setString(14, paciente.getOcupacion());
            ps.setInt(15, paciente.getEpsAseguradora());
            ps.setString(16, paciente.getTelefono());
            ps.setString(17, paciente.getEmail());
            ps.setString(18, paciente.getEstado());

            ps.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Error al insertar paciente.", e);
        }
    }

    /**
     * Lista los pacientes asociados a un doctor.
     *
     * @param doctorId id del doctor autenticado
     * @return lista de pacientes ordenada por apellido y nombre
     */
    public List<Paciente> listarPorDoctor(int doctorId) {
        List<Paciente> lista = new ArrayList<>();

        String sql = "SELECT * "
                   + "FROM paciente "
                   + "WHERE doctor_id = ? "
                   + "ORDER BY primer_apellido ASC, primer_nombre ASC";

        try (Connection con = ConexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, doctorId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearPaciente(rs));
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error al listar pacientes del doctor.", e);
        }

        return lista;
    }

    /**
     * Busca un paciente por su id, pero validando también el doctor dueño.
     *
     * @param pacienteId id del paciente
     * @param doctorId id del doctor autenticado
     * @return paciente encontrado o null
     */
    public Paciente buscarPorIdYDoctor(int pacienteId, int doctorId) {
        String sql = "SELECT * "
                   + "FROM paciente "
                   + "WHERE id = ? AND doctor_id = ?";

        try (Connection con = ConexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, pacienteId);
            ps.setInt(2, doctorId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearPaciente(rs);
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error al buscar paciente por id.", e);
        }

        return null;
    }

    /**
     * Busca un paciente por número de documento dentro del contexto del doctor.
     *
     * @param numeroDocumento documento/cédula a buscar
     * @param doctorId doctor autenticado
     * @return paciente encontrado o null
     */
    public Paciente buscarPorDocumentoYDoctor(String numeroDocumento, int doctorId) {
        String sql = "SELECT * "
                   + "FROM paciente "
                   + "WHERE numero_documento = ? AND doctor_id = ?";

        try (Connection con = ConexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, numeroDocumento);
            ps.setInt(2, doctorId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearPaciente(rs);
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error al buscar paciente por documento.", e);
        }

        return null;
    }

    /**
     * Actualiza un paciente existente.
     *
     * La actualización también valida el doctor dueño para proteger integridad lógica.
     *
     * @param paciente paciente con datos actualizados
     */
    public void actualizar(Paciente paciente) {
        String sql = "UPDATE paciente SET "
                   + "foto_url = ?, "
                   + "tipo_documento = ?, "
                   + "numero_documento = ?, "
                   + "primer_nombre = ?, "
                   + "segundo_nombre = ?, "
                   + "primer_apellido = ?, "
                   + "segundo_apellido = ?, "
                   + "genero = ?, "
                   + "fecha_nacimiento = ?, "
                   + "ciudad = ?, "
                   + "departamento = ?, "
                   + "estado_civil = ?, "
                   + "ocupacion = ?, "
                   + "eps_aseguradora = ?, "
                   + "telefono = ?, "
                   + "email = ?, "
                   + "estado = ? "
                   + "WHERE id = ? AND doctor_id = ?";

        try (Connection con = ConexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, paciente.getFotoUrl());
            ps.setInt(2, paciente.getTipoDocumento());
            ps.setString(3, paciente.getNumeroDocumento());
            ps.setString(4, paciente.getPrimerNombre());
            ps.setString(5, paciente.getSegundoNombre());
            ps.setString(6, paciente.getPrimerApellido());
            ps.setString(7, paciente.getSegundoApellido());
            ps.setInt(8, paciente.getGenero());
            ps.setDate(9, paciente.getFechaNacimiento());
            ps.setInt(10, paciente.getCiudad());
            ps.setInt(11, paciente.getDepartamento());
            ps.setInt(12, paciente.getEstadoCivil());
            ps.setString(13, paciente.getOcupacion());
            ps.setInt(14, paciente.getEpsAseguradora());
            ps.setString(15, paciente.getTelefono());
            ps.setString(16, paciente.getEmail());
            ps.setString(17, paciente.getEstado());
            ps.setInt(18, paciente.getId());
            ps.setInt(19, paciente.getDoctorId());

            int filas = ps.executeUpdate();

            if (filas == 0) {
                throw new RuntimeException("No se actualizó el paciente.");
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error al actualizar paciente.", e);
        }
    }

    /**
     * Elimina un paciente.
     *
     * También se controla por doctor para evitar eliminar registros ajenos.
     *
     * @param pacienteId id del paciente
     * @param doctorId id del doctor autenticado
     */
    public void eliminar(int pacienteId, int doctorId) {
        String sql = "DELETE FROM paciente "
                   + "WHERE id = ? AND doctor_id = ?";

        try (Connection con = ConexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, pacienteId);
            ps.setInt(2, doctorId);

            int filas = ps.executeUpdate();

            if (filas == 0) {
                throw new RuntimeException("No se eliminó el paciente.");
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error al eliminar paciente.", e);
        }
    }

    /**
     * Mapea una fila SQL a un objeto Paciente.
     *
     * @param rs fila actual del ResultSet
     * @return paciente reconstruido
     * @throws SQLException si falla la lectura de columnas
     */
    private Paciente mapearPaciente(ResultSet rs) throws SQLException {
        Paciente paciente = new Paciente();

        paciente.setId(rs.getInt("id"));
        paciente.setDoctorId(rs.getInt("doctor_id"));
        paciente.setFotoUrl(rs.getString("foto_url"));
        paciente.setTipoDocumento(rs.getInt("tipo_documento"));
        paciente.setNumeroDocumento(rs.getString("numero_documento"));
        paciente.setPrimerNombre(rs.getString("primer_nombre"));
        paciente.setSegundoNombre(rs.getString("segundo_nombre"));
        paciente.setPrimerApellido(rs.getString("primer_apellido"));
        paciente.setSegundoApellido(rs.getString("segundo_apellido"));
        paciente.setGenero(rs.getInt("genero"));
        paciente.setFechaNacimiento(rs.getDate("fecha_nacimiento"));
        paciente.setCiudad(rs.getInt("ciudad"));
        paciente.setDepartamento(rs.getInt("departamento"));
        paciente.setEstadoCivil(rs.getInt("estado_civil"));
        paciente.setOcupacion(rs.getString("ocupacion"));
        paciente.setEpsAseguradora(rs.getInt("eps_aseguradora"));
        paciente.setTelefono(rs.getString("telefono"));
        paciente.setEmail(rs.getString("email"));
        paciente.setEstado(rs.getString("estado"));

        return paciente;
    }
}