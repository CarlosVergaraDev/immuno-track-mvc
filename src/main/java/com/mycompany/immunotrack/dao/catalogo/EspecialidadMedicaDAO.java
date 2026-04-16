package com.mycompany.immunotrack.dao.catalogo;

import com.mycompany.immunotrack.conexion.ConexionDB;
import com.mycompany.immunotrack.modelo.catalogo.EspecialidadMedica;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO de solo lectura para el catálogo de especialidades médicas.
 *
 * Responsabilidad:
 * - listar opciones de especialidad para el formulario de registro del doctor
 * - validar que una especialidad seleccionada exista realmente
 *
 * Nota:
 * En la base de datos real, la PK del catálogo es "codigo".
 * Aquí usamos alias "AS id" para que el modelo Java siga siendo limpio y simple.
 */
public class EspecialidadMedicaDAO {

    /**
     * Lista todas las especialidades disponibles.
     *
     * Se ordena por nombre para mejorar la visualización futura en el combo.
     *
     * @return lista de especialidades médicas
     */
    public List<EspecialidadMedica> listar() {
        List<EspecialidadMedica> lista = new ArrayList<>();

        String sql = "SELECT codigo AS id, nombre "
                   + "FROM cat_especialidades_medicas "
                   + "ORDER BY nombre ASC";

        try (Connection con = ConexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                EspecialidadMedica especialidad = new EspecialidadMedica();
                especialidad.setId(rs.getInt("id"));
                especialidad.setNombre(rs.getString("nombre"));
                lista.add(especialidad);
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error al listar especialidades médicas.", e);
        }

        return lista;
    }

    /**
     * Busca una especialidad por su código.
     *
     * Se usa para validar que el id enviado por el formulario
     * realmente pertenece al catálogo.
     *
     * @param id código de especialidad
     * @return especialidad encontrada o null
     */
    public EspecialidadMedica buscarPorId(int id) {
        String sql = "SELECT codigo AS id, nombre "
                   + "FROM cat_especialidades_medicas "
                   + "WHERE codigo = ?";

        try (Connection con = ConexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    EspecialidadMedica especialidad = new EspecialidadMedica();
                    especialidad.setId(rs.getInt("id"));
                    especialidad.setNombre(rs.getString("nombre"));
                    return especialidad;
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error al buscar especialidad médica por id.", e);
        }

        return null;
    }
}