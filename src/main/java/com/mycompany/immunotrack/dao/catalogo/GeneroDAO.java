package com.mycompany.immunotrack.dao.catalogo;

import com.mycompany.immunotrack.conexion.ConexionDB;
import com.mycompany.immunotrack.modelo.catalogo.Genero;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO de solo lectura para el catálogo de género.
 */
public class GeneroDAO {

    /**
     * Lista todos los géneros del catálogo.
     *
     * @return lista ordenada por nombre
     */
    public List<Genero> listar() {
        List<Genero> lista = new ArrayList<>();

        String sql = "SELECT codigo, nombre "
                   + "FROM cat_genero "
                   + "ORDER BY nombre ASC";

        try (Connection con = ConexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Genero item = new Genero();
                item.setCodigo(rs.getInt("codigo"));
                item.setNombre(rs.getString("nombre"));
                lista.add(item);
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error al listar géneros.", e);
        }

        return lista;
    }

    /**
     * Busca un género por código.
     *
     * @param codigo código del catálogo
     * @return género encontrado o null
     */
    public Genero buscarPorCodigo(int codigo) {
        String sql = "SELECT codigo, nombre "
                   + "FROM cat_genero "
                   + "WHERE codigo = ?";

        try (Connection con = ConexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, codigo);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Genero item = new Genero();
                    item.setCodigo(rs.getInt("codigo"));
                    item.setNombre(rs.getString("nombre"));
                    return item;
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error al buscar género.", e);
        }

        return null;
    }
}