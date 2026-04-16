package com.mycompany.immunotrack.dao.catalogo;

import com.mycompany.immunotrack.conexion.ConexionDB;
import com.mycompany.immunotrack.modelo.catalogo.EstadoCivil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO de solo lectura para el catálogo de estado civil.
 */
public class EstadoCivilDAO {

    /**
     * Lista todos los estados civiles.
     *
     * @return lista ordenada por nombre
     */
    public List<EstadoCivil> listar() {
        List<EstadoCivil> lista = new ArrayList<>();

        String sql = "SELECT codigo, nombre "
                   + "FROM cat_estado_civil "
                   + "ORDER BY nombre ASC";

        try (Connection con = ConexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                EstadoCivil item = new EstadoCivil();
                item.setCodigo(rs.getInt("codigo"));
                item.setNombre(rs.getString("nombre"));
                lista.add(item);
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error al listar estados civiles.", e);
        }

        return lista;
    }

    /**
     * Busca un estado civil por código.
     *
     * @param codigo código del catálogo
     * @return estado civil encontrado o null
     */
    public EstadoCivil buscarPorCodigo(int codigo) {
        String sql = "SELECT codigo, nombre "
                   + "FROM cat_estado_civil "
                   + "WHERE codigo = ?";

        try (Connection con = ConexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, codigo);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    EstadoCivil item = new EstadoCivil();
                    item.setCodigo(rs.getInt("codigo"));
                    item.setNombre(rs.getString("nombre"));
                    return item;
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error al buscar estado civil.", e);
        }

        return null;
    }
}
