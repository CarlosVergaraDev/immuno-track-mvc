package com.mycompany.immunotrack.dao.catalogo;

import com.mycompany.immunotrack.conexion.ConexionDB;
import com.mycompany.immunotrack.modelo.catalogo.EpsAseguradora;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO de solo lectura para el catálogo de EPS o aseguradora.
 */
public class EpsAseguradoraDAO {

    /**
     * Lista todas las EPS o aseguradoras.
     *
     * @return lista ordenada por nombre
     */
    public List<EpsAseguradora> listar() {
        List<EpsAseguradora> lista = new ArrayList<>();

        String sql = "SELECT codigo, nombre "
                   + "FROM cat_eps_aseguradora "
                   + "ORDER BY nombre ASC";

        try (Connection con = ConexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                EpsAseguradora item = new EpsAseguradora();
                item.setCodigo(rs.getInt("codigo"));
                item.setNombre(rs.getString("nombre"));
                lista.add(item);
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error al listar EPS/aseguradoras.", e);
        }

        return lista;
    }

    /**
     * Busca una EPS o aseguradora por código.
     *
     * @param codigo código del catálogo
     * @return objeto encontrado o null
     */
    public EpsAseguradora buscarPorCodigo(int codigo) {
        String sql = "SELECT codigo, nombre "
                   + "FROM cat_eps_aseguradora "
                   + "WHERE codigo = ?";

        try (Connection con = ConexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, codigo);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    EpsAseguradora item = new EpsAseguradora();
                    item.setCodigo(rs.getInt("codigo"));
                    item.setNombre(rs.getString("nombre"));
                    return item;
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error al buscar EPS/aseguradora.", e);
        }

        return null;
    }
}