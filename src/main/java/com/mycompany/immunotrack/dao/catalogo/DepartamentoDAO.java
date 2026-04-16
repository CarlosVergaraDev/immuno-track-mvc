package com.mycompany.immunotrack.dao.catalogo;

import com.mycompany.immunotrack.conexion.ConexionDB;
import com.mycompany.immunotrack.modelo.catalogo.Departamento;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO de solo lectura para el catálogo de departamentos.
 */
public class DepartamentoDAO {

    /**
     * Lista todos los departamentos.
     *
     * @return lista ordenada por nombre
     */
    public List<Departamento> listar() {
        List<Departamento> lista = new ArrayList<>();

        String sql = "SELECT codigo, nombre "
                   + "FROM cat_departamento "
                   + "ORDER BY nombre ASC";

        try (Connection con = ConexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Departamento item = new Departamento();
                item.setCodigo(rs.getInt("codigo"));
                item.setNombre(rs.getString("nombre"));
                lista.add(item);
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error al listar departamentos.", e);
        }

        return lista;
    }

    /**
     * Busca un departamento por código.
     *
     * @param codigo código del catálogo
     * @return departamento encontrado o null
     */
    public Departamento buscarPorCodigo(int codigo) {
        String sql = "SELECT codigo, nombre "
                   + "FROM cat_departamento "
                   + "WHERE codigo = ?";

        try (Connection con = ConexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, codigo);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Departamento item = new Departamento();
                    item.setCodigo(rs.getInt("codigo"));
                    item.setNombre(rs.getString("nombre"));
                    return item;
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error al buscar departamento.", e);
        }

        return null;
    }
}