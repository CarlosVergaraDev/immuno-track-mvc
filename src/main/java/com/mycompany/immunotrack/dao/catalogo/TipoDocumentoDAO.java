package com.mycompany.immunotrack.dao.catalogo;

import com.mycompany.immunotrack.conexion.ConexionDB;
import com.mycompany.immunotrack.modelo.catalogo.TipoDocumento;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO de solo lectura para el catálogo de tipos de documento.
 *
 * Responsabilidad:
 * - listar opciones para el formulario del paciente
 * - validar que un tipo de documento exista
 */
public class TipoDocumentoDAO {

    /**
     * Lista todos los tipos de documento disponibles.
     *
     * @return lista ordenada por nombre
     */
    public List<TipoDocumento> listar() {
        List<TipoDocumento> lista = new ArrayList<>();

        String sql = "SELECT codigo, nombre "
                   + "FROM cat_tipo_documento "
                   + "ORDER BY nombre ASC";

        try (Connection con = ConexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                TipoDocumento item = new TipoDocumento();
                item.setCodigo(rs.getInt("codigo"));
                item.setNombre(rs.getString("nombre"));
                lista.add(item);
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error al listar tipos de documento.", e);
        }

        return lista;
    }

    /**
     * Busca un tipo de documento por código.
     *
     * @param codigo código del catálogo
     * @return objeto encontrado o null
     */
    public TipoDocumento buscarPorCodigo(int codigo) {
        String sql = "SELECT codigo, nombre "
                   + "FROM cat_tipo_documento "
                   + "WHERE codigo = ?";

        try (Connection con = ConexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, codigo);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    TipoDocumento item = new TipoDocumento();
                    item.setCodigo(rs.getInt("codigo"));
                    item.setNombre(rs.getString("nombre"));
                    return item;
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error al buscar tipo de documento.", e);
        }

        return null;
    }
}