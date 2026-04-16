package com.mycompany.immunotrack.dao.catalogo;

import com.mycompany.immunotrack.conexion.ConexionDB;
import com.mycompany.immunotrack.modelo.catalogo.Ciudad;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO de solo lectura para el catálogo de ciudades.
 *
 * Nota importante:
 * - en tu esquema real, cat_ciudad sí tiene la columna departamento_codigo
 * - esto permite filtrar ciudades por departamento desde la lógica del formulario
 */
public class CiudadDAO {

    /**
     * Lista todas las ciudades del catálogo.
     *
     * @return lista ordenada por nombre
     */
    public List<Ciudad> listar() {
        List<Ciudad> lista = new ArrayList<>();

        String sql = "SELECT codigo, departamento_codigo, nombre "
                   + "FROM cat_ciudad "
                   + "ORDER BY nombre ASC";

        try (Connection con = ConexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Ciudad item = new Ciudad();
                item.setCodigo(rs.getInt("codigo"));
                item.setDepartamentoCodigo(rs.getInt("departamento_codigo"));
                item.setNombre(rs.getString("nombre"));
                lista.add(item);
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error al listar ciudades.", e);
        }

        return lista;
    }

    /**
     * Lista las ciudades que pertenecen a un departamento específico.
     *
     * @param departamentoCodigo código del departamento
     * @return lista de ciudades del departamento
     */
    public List<Ciudad> listarPorDepartamento(int departamentoCodigo) {
        List<Ciudad> lista = new ArrayList<>();

        String sql = "SELECT codigo, departamento_codigo, nombre "
                   + "FROM cat_ciudad "
                   + "WHERE departamento_codigo = ? "
                   + "ORDER BY nombre ASC";

        try (Connection con = ConexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, departamentoCodigo);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Ciudad item = new Ciudad();
                    item.setCodigo(rs.getInt("codigo"));
                    item.setDepartamentoCodigo(rs.getInt("departamento_codigo"));
                    item.setNombre(rs.getString("nombre"));
                    lista.add(item);
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error al listar ciudades por departamento.", e);
        }

        return lista;
    }

    /**
     * Busca una ciudad por su código.
     *
     * @param codigo código de la ciudad
     * @return ciudad encontrada o null
     */
    public Ciudad buscarPorCodigo(int codigo) {
        String sql = "SELECT codigo, departamento_codigo, nombre "
                   + "FROM cat_ciudad "
                   + "WHERE codigo = ?";

        try (Connection con = ConexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, codigo);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Ciudad item = new Ciudad();
                    item.setCodigo(rs.getInt("codigo"));
                    item.setDepartamentoCodigo(rs.getInt("departamento_codigo"));
                    item.setNombre(rs.getString("nombre"));
                    return item;
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error al buscar ciudad.", e);
        }

        return null;
    }
}