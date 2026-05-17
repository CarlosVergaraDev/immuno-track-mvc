package com.mycompany.immunotrack.dao.medicamento;

import com.mycompany.immunotrack.conexion.ConexionDB;
import com.mycompany.immunotrack.modelo.catalogo.CatalogoItem;
import com.mycompany.immunotrack.modelo.medicamento.Medicamento;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import java.util.ArrayList;
import java.util.List;

/**
 * DAO encargado de la persistencia del módulo de Medicamentos.
 *
 * Responsabilidad principal:
 * - Insertar medicamentos asociados a un paciente.
 * - Listar medicamentos del paciente seleccionado.
 * - Buscar un medicamento específico.
 * - Actualizar medicamentos.
 * - Eliminar medicamentos.
 * - Consultar catálogos simples usados por el formulario.
 *
 * Esta clase se limita al acceso a datos. Las validaciones funcionales
 * se realizan en la capa Service.
 */
public class MedicamentoDAO {

    /**
     * Lista los medicamentos asociados a un paciente.
     *
     * La consulta usa LEFT JOIN con catálogos para mostrar nombres legibles
     * de presentación, unidad de concentración y unidad de frecuencia.
     *
     * @param pacienteId identificador del paciente.
     * @return lista de medicamentos registrados.
     */
    public List<Medicamento> listarPorPaciente(int pacienteId) {
        List<Medicamento> lista = new ArrayList<>();

        String sql = "SELECT "
                + "m.id, m.paciente_id, m.nombre_medicamento, "
                + "m.presentacion, cp.nombre AS presentacion_nombre, "
                + "m.concentracion_valor, "
                + "m.concentracion_unidad, ccu.nombre AS concentracion_unidad_nombre, "
                + "m.cantidad_principal, "
                + "m.frecuencia_valor, "
                + "m.frecuencia_unidad, cfu.nombre AS frecuencia_unidad_nombre, "
                + "m.observaciones, m.estado, m.created_at, m.updated_at "
                + "FROM medicamento m "
                + "LEFT JOIN cat_presentacion_medicamento cp ON cp.codigo = m.presentacion "
                + "LEFT JOIN cat_concentracion_unidad ccu ON ccu.codigo = m.concentracion_unidad "
                + "LEFT JOIN cat_frecuencia_unidad cfu ON cfu.codigo = m.frecuencia_unidad "
                + "WHERE m.paciente_id = ? "
                + "ORDER BY m.id DESC";

        try (Connection con = ConexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, pacienteId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearMedicamento(rs));
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error al listar medicamentos del paciente.", e);
        }

        return lista;
    }

    /**
     * Busca un medicamento por id y paciente.
     *
     * Se usa paciente_id como filtro adicional para evitar que se consulte
     * un medicamento que no pertenece al paciente actual.
     *
     * @param medicamentoId identificador del medicamento.
     * @param pacienteId identificador del paciente.
     * @return medicamento encontrado o null si no existe.
     */
    public Medicamento buscarPorIdYPaciente(int medicamentoId, int pacienteId) {
        String sql = "SELECT "
                + "m.id, m.paciente_id, m.nombre_medicamento, "
                + "m.presentacion, cp.nombre AS presentacion_nombre, "
                + "m.concentracion_valor, "
                + "m.concentracion_unidad, ccu.nombre AS concentracion_unidad_nombre, "
                + "m.cantidad_principal, "
                + "m.frecuencia_valor, "
                + "m.frecuencia_unidad, cfu.nombre AS frecuencia_unidad_nombre, "
                + "m.observaciones, m.estado, m.created_at, m.updated_at "
                + "FROM medicamento m "
                + "LEFT JOIN cat_presentacion_medicamento cp ON cp.codigo = m.presentacion "
                + "LEFT JOIN cat_concentracion_unidad ccu ON ccu.codigo = m.concentracion_unidad "
                + "LEFT JOIN cat_frecuencia_unidad cfu ON cfu.codigo = m.frecuencia_unidad "
                + "WHERE m.id = ? AND m.paciente_id = ?";

        try (Connection con = ConexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, medicamentoId);
            ps.setInt(2, pacienteId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearMedicamento(rs);
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error al buscar el medicamento.", e);
        }

        return null;
    }

    /**
     * Inserta un nuevo medicamento.
     *
     * @param medicamento objeto con los datos a guardar.
     */
    public void insertar(Medicamento medicamento) {
        String sql = "INSERT INTO medicamento "
                + "(paciente_id, nombre_medicamento, presentacion, concentracion_valor, "
                + "concentracion_unidad, cantidad_principal, frecuencia_valor, frecuencia_unidad, "
                + "observaciones, estado) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection con = ConexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, medicamento.getPacienteId());
            ps.setString(2, medicamento.getNombreMedicamento());
            ps.setInt(3, medicamento.getPresentacion());
            ps.setBigDecimal(4, medicamento.getConcentracionValor());
            ps.setInt(5, medicamento.getConcentracionUnidad());
            ps.setBigDecimal(6, medicamento.getCantidadPrincipal());
            ps.setInt(7, medicamento.getFrecuenciaValor());
            ps.setInt(8, medicamento.getFrecuenciaUnidad());
            ps.setString(9, medicamento.getObservaciones());
            ps.setString(10, medicamento.getEstado());

            ps.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Error al registrar el medicamento.", e);
        }
    }

    /**
     * Actualiza un medicamento existente.
     *
     * El filtro incluye id y paciente_id para mantener la operación dentro
     * del contexto del paciente seleccionado.
     *
     * @param medicamento objeto con los datos actualizados.
     */
    public void actualizar(Medicamento medicamento) {
        String sql = "UPDATE medicamento SET "
                + "nombre_medicamento = ?, "
                + "presentacion = ?, "
                + "concentracion_valor = ?, "
                + "concentracion_unidad = ?, "
                + "cantidad_principal = ?, "
                + "frecuencia_valor = ?, "
                + "frecuencia_unidad = ?, "
                + "observaciones = ?, "
                + "estado = ? "
                + "WHERE id = ? AND paciente_id = ?";

        try (Connection con = ConexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, medicamento.getNombreMedicamento());
            ps.setInt(2, medicamento.getPresentacion());
            ps.setBigDecimal(3, medicamento.getConcentracionValor());
            ps.setInt(4, medicamento.getConcentracionUnidad());
            ps.setBigDecimal(5, medicamento.getCantidadPrincipal());
            ps.setInt(6, medicamento.getFrecuenciaValor());
            ps.setInt(7, medicamento.getFrecuenciaUnidad());
            ps.setString(8, medicamento.getObservaciones());
            ps.setString(9, medicamento.getEstado());
            ps.setInt(10, medicamento.getId());
            ps.setInt(11, medicamento.getPacienteId());

            ps.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Error al actualizar el medicamento.", e);
        }
    }

    /**
     * Elimina un medicamento asociado a un paciente.
     *
     * @param medicamentoId identificador del medicamento.
     * @param pacienteId identificador del paciente.
     */
    public void eliminar(int medicamentoId, int pacienteId) {
        String sql = "DELETE FROM medicamento WHERE id = ? AND paciente_id = ?";

        try (Connection con = ConexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, medicamentoId);
            ps.setInt(2, pacienteId);

            ps.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Error al eliminar el medicamento.", e);
        }
    }

    /**
     * Lista presentaciones de medicamento.
     *
     * @return catálogo de presentaciones.
     */
    public List<CatalogoItem> listarPresentaciones() {
        return listarCatalogoSimple("cat_presentacion_medicamento");
    }

    /**
     * Lista unidades de concentración.
     *
     * @return catálogo de unidades de concentración.
     */
    public List<CatalogoItem> listarUnidadesConcentracion() {
        return listarCatalogoSimple("cat_concentracion_unidad");
    }

    /**
     * Lista unidades de frecuencia.
     *
     * @return catálogo de unidades de frecuencia.
     */
    public List<CatalogoItem> listarUnidadesFrecuencia() {
        return listarCatalogoSimple("cat_frecuencia_unidad");
    }

    /**
     * Consulta un catálogo simple compuesto por código y nombre.
     *
     * El nombre de la tabla no viene del usuario. Solo se usa desde métodos
     * internos controlados, por lo que no se expone a inyección SQL.
     *
     * @param tabla nombre de tabla de catálogo.
     * @return lista de elementos del catálogo.
     */
    private List<CatalogoItem> listarCatalogoSimple(String tabla) {
        List<CatalogoItem> lista = new ArrayList<>();

        String sql = "SELECT codigo, nombre FROM " + tabla + " ORDER BY codigo ASC";

        try (Connection con = ConexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                CatalogoItem item = new CatalogoItem();

                item.setCodigo(rs.getInt("codigo"));
                item.setNombre(rs.getString("nombre"));

                lista.add(item);
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error al listar catálogo: " + tabla, e);
        }

        return lista;
    }

    /**
     * Convierte una fila de ResultSet en objeto Medicamento.
     *
     * @param rs resultado SQL posicionado en una fila válida.
     * @return objeto Medicamento construido.
     * @throws SQLException si ocurre un error al leer columnas.
     */
    private Medicamento mapearMedicamento(ResultSet rs) throws SQLException {
        Medicamento medicamento = new Medicamento();

        medicamento.setId(rs.getInt("id"));
        medicamento.setPacienteId(rs.getInt("paciente_id"));
        medicamento.setNombreMedicamento(rs.getString("nombre_medicamento"));

        medicamento.setPresentacion(rs.getInt("presentacion"));
        medicamento.setPresentacionNombre(rs.getString("presentacion_nombre"));

        medicamento.setConcentracionValor(rs.getBigDecimal("concentracion_valor"));
        medicamento.setConcentracionUnidad(rs.getInt("concentracion_unidad"));
        medicamento.setConcentracionUnidadNombre(rs.getString("concentracion_unidad_nombre"));

        medicamento.setCantidadPrincipal(rs.getBigDecimal("cantidad_principal"));

        medicamento.setFrecuenciaValor(rs.getInt("frecuencia_valor"));
        medicamento.setFrecuenciaUnidad(rs.getInt("frecuencia_unidad"));
        medicamento.setFrecuenciaUnidadNombre(rs.getString("frecuencia_unidad_nombre"));

        medicamento.setObservaciones(rs.getString("observaciones"));
        medicamento.setEstado(rs.getString("estado"));

        medicamento.setCreatedAt(rs.getTimestamp("created_at"));
        medicamento.setUpdatedAt(rs.getTimestamp("updated_at"));

        return medicamento;
    }
}