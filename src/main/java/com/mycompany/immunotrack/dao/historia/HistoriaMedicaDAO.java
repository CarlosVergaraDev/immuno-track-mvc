package com.mycompany.immunotrack.dao.historia;

import com.mycompany.immunotrack.conexion.ConexionDB;
import com.mycompany.immunotrack.modelo.historia.Alergia;
import com.mycompany.immunotrack.modelo.historia.AntecedenteFamiliar;
import com.mycompany.immunotrack.modelo.historia.AntecedentePersonal;
import com.mycompany.immunotrack.modelo.historia.AntecedenteQuirurgico;
import com.mycompany.immunotrack.modelo.historia.Comorbilidad;
import com.mycompany.immunotrack.modelo.historia.DiagnosticoBase;
import com.mycompany.immunotrack.modelo.historia.HabitoEstiloVida;
import com.mycompany.immunotrack.modelo.historia.HistoriaMedica;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import java.util.ArrayList;
import java.util.List;

/**
 * DAO encargado de gestionar la persistencia del módulo de Historia Médica.
 *
 * Esta clase concentra las operaciones SQL relacionadas con:
 * - historia médica principal del paciente;
 * - diagnóstico base;
 * - comorbilidades;
 * - alergias;
 * - antecedentes personales;
 * - antecedentes familiares;
 * - antecedentes quirúrgicos;
 * - hábitos y estilo de vida.
 *
 * La intención es mantener el acceso a datos separado de la lógica de negocio.
 * El Service validará reglas y el DAO se enfocará únicamente en consultar,
 * insertar, actualizar o eliminar información en MySQL.
 */
public class HistoriaMedicaDAO {

    /**
     * Busca una historia médica asociada a un paciente.
     *
     * @param pacienteId identificador del paciente.
     * @return historia médica encontrada o null si todavía no existe.
     */
    public HistoriaMedica buscarHistoriaPorPaciente(int pacienteId) {
        String sql = "SELECT id, paciente_id, created_at, updated_at "
                + "FROM historia_medica "
                + "WHERE paciente_id = ?";

        try (Connection con = ConexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, pacienteId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearHistoriaMedica(rs);
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error al buscar la historia médica del paciente.", e);
        }

        return null;
    }

    /**
     * Obtiene la historia médica de un paciente.
     *
     * Si todavía no existe, la crea automáticamente. Esto permite que al abrir
     * la pestaña Historia por primera vez ya exista una historia médica base
     * donde se puedan asociar diagnóstico, antecedentes y demás registros.
     *
     * @param pacienteId identificador del paciente.
     * @return historia médica existente o recién creada.
     */
    public HistoriaMedica obtenerOCrearHistoriaPorPaciente(int pacienteId) {
        HistoriaMedica historiaExistente = buscarHistoriaPorPaciente(pacienteId);

        if (historiaExistente != null) {
            return historiaExistente;
        }

        String sql = "INSERT INTO historia_medica (paciente_id) VALUES (?)";

        try (Connection con = ConexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, pacienteId);
            ps.executeUpdate();

            try (ResultSet generatedKeys = ps.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    int idGenerado = generatedKeys.getInt(1);
                    return buscarHistoriaPorId(idGenerado);
                }
            }

            throw new RuntimeException("No se pudo obtener el identificador de la historia médica creada.");

        } catch (SQLException e) {
            throw new RuntimeException("Error al crear la historia médica del paciente.", e);
        }
    }

    /**
     * Busca una historia médica por su identificador.
     *
     * @param historiaId identificador de la historia médica.
     * @return historia médica encontrada o null si no existe.
     */
    public HistoriaMedica buscarHistoriaPorId(int historiaId) {
        String sql = "SELECT id, paciente_id, created_at, updated_at "
                + "FROM historia_medica "
                + "WHERE id = ?";

        try (Connection con = ConexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, historiaId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearHistoriaMedica(rs);
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error al buscar la historia médica por identificador.", e);
        }

        return null;
    }

    /**
     * Guarda o actualiza el diagnóstico base de una historia médica.
     *
     * La tabla diagnostico_base tiene restricción única por historia_medica_id.
     * Por eso se usa ON DUPLICATE KEY UPDATE: si no existe, inserta; si existe,
     * actualiza el mismo registro.
     *
     * @param diagnostico diagnóstico base a guardar o actualizar.
     */
    public void guardarOActualizarDiagnosticoBase(DiagnosticoBase diagnostico) {
        String sql = "INSERT INTO diagnostico_base "
                + "(historia_medica_id, nombre_diagnostico, observaciones) "
                + "VALUES (?, ?, ?) "
                + "ON DUPLICATE KEY UPDATE "
                + "nombre_diagnostico = VALUES(nombre_diagnostico), "
                + "observaciones = VALUES(observaciones)";

        try (Connection con = ConexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, diagnostico.getHistoriaMedicaId());
            ps.setString(2, diagnostico.getNombreDiagnostico());
            ps.setString(3, diagnostico.getObservaciones());

            ps.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Error al guardar el diagnóstico base.", e);
        }
    }

    /**
     * Obtiene el diagnóstico base asociado a una historia médica.
     *
     * @param historiaMedicaId identificador de la historia médica.
     * @return diagnóstico base o null si aún no existe.
     */
    public DiagnosticoBase obtenerDiagnosticoBase(int historiaMedicaId) {
        String sql = "SELECT id, historia_medica_id, nombre_diagnostico, observaciones, created_at, updated_at "
                + "FROM diagnostico_base "
                + "WHERE historia_medica_id = ?";

        try (Connection con = ConexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, historiaMedicaId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearDiagnosticoBase(rs);
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error al obtener el diagnóstico base.", e);
        }

        return null;
    }

    
    /**
    * Elimina el diagnóstico base de una historia médica.
    *
    * Aunque el diagnóstico base es único, se permite eliminarlo para que el
    * doctor pueda corregir completamente el registro si fue creado por error.
    *
    * @param id identificador del diagnóstico base.
    */
   public void eliminarDiagnosticoBase(int id) {
       eliminarPorId("diagnostico_base", id, "Error al eliminar el diagnóstico base.");
   } 
    
   
    /**
     * Agrega una comorbilidad a una historia médica.
     *
     * @param comorbilidad comorbilidad a registrar.
     */
    public void agregarComorbilidad(Comorbilidad comorbilidad) {
        String sql = "INSERT INTO comorbilidad "
                + "(historia_medica_id, nombre_comorbilidad, observaciones) "
                + "VALUES (?, ?, ?)";

        try (Connection con = ConexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, comorbilidad.getHistoriaMedicaId());
            ps.setString(2, comorbilidad.getNombreComorbilidad());
            ps.setString(3, comorbilidad.getObservaciones());

            ps.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Error al agregar la comorbilidad.", e);
        }
    }

    /**
     * Lista las comorbilidades asociadas a una historia médica.
     *
     * @param historiaMedicaId identificador de la historia médica.
     * @return lista de comorbilidades.
     */
    public List<Comorbilidad> listarComorbilidades(int historiaMedicaId) {
        List<Comorbilidad> lista = new ArrayList<>();

        String sql = "SELECT id, historia_medica_id, nombre_comorbilidad, observaciones, created_at, updated_at "
                + "FROM comorbilidad "
                + "WHERE historia_medica_id = ? "
                + "ORDER BY id DESC";

        try (Connection con = ConexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, historiaMedicaId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearComorbilidad(rs));
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error al listar comorbilidades.", e);
        }

        return lista;
    }

    /**
     * Elimina una comorbilidad por identificador.
     *
     * @param id identificador del registro.
     */
    public void eliminarComorbilidad(int id) {
        eliminarPorId("comorbilidad", id, "Error al eliminar la comorbilidad.");
    }

    /**
     * Agrega una alergia a la historia médica.
     *
     * @param alergia alergia a registrar.
     */
    public void agregarAlergia(Alergia alergia) {
        String sql = "INSERT INTO alergia "
                + "(historia_medica_id, tipo_alergia, observaciones) "
                + "VALUES (?, ?, ?)";

        try (Connection con = ConexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, alergia.getHistoriaMedicaId());
            ps.setInt(2, alergia.getTipoAlergia());
            ps.setString(3, alergia.getObservaciones());

            ps.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Error al agregar la alergia.", e);
        }
    }

    /**
     * Lista las alergias de una historia médica.
     *
     * La consulta une alergia con cat_tipo_alergia para mostrar el nombre
     * legible del tipo seleccionado.
     *
     * @param historiaMedicaId identificador de la historia médica.
     * @return lista de alergias.
     */
    public List<Alergia> listarAlergias(int historiaMedicaId) {
        List<Alergia> lista = new ArrayList<>();

        String sql = "SELECT a.id, a.historia_medica_id, a.tipo_alergia, "
                + "c.nombre AS tipo_alergia_nombre, "
                + "a.observaciones, a.created_at, a.updated_at "
                + "FROM alergia a "
                + "INNER JOIN cat_tipo_alergia c ON c.codigo = a.tipo_alergia "
                + "WHERE a.historia_medica_id = ? "
                + "ORDER BY a.id DESC";

        try (Connection con = ConexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, historiaMedicaId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearAlergia(rs));
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error al listar alergias.", e);
        }

        return lista;
    }

    /**
     * Elimina una alergia por identificador.
     *
     * @param id identificador del registro.
     */
    public void eliminarAlergia(int id) {
        eliminarPorId("alergia", id, "Error al eliminar la alergia.");
    }

    /**
     * Agrega un antecedente personal a una historia médica.
     *
     * @param antecedente antecedente personal a registrar.
     */
    public void agregarAntecedentePersonal(AntecedentePersonal antecedente) {
        String sql = "INSERT INTO antecedente_personal "
                + "(historia_medica_id, tipo_antecedente, observaciones) "
                + "VALUES (?, ?, ?)";

        try (Connection con = ConexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, antecedente.getHistoriaMedicaId());
            ps.setInt(2, antecedente.getTipoAntecedente());
            ps.setString(3, antecedente.getObservaciones());

            ps.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Error al agregar el antecedente personal.", e);
        }
    }

    /**
     * Lista los antecedentes personales de una historia médica.
     *
     * @param historiaMedicaId identificador de la historia médica.
     * @return lista de antecedentes personales.
     */
    public List<AntecedentePersonal> listarAntecedentesPersonales(int historiaMedicaId) {
        List<AntecedentePersonal> lista = new ArrayList<>();

        String sql = "SELECT ap.id, ap.historia_medica_id, ap.tipo_antecedente, "
                + "c.nombre AS tipo_antecedente_nombre, "
                + "ap.observaciones, ap.created_at, ap.updated_at "
                + "FROM antecedente_personal ap "
                + "INNER JOIN cat_tipo_antecedente_personal c ON c.codigo = ap.tipo_antecedente "
                + "WHERE ap.historia_medica_id = ? "
                + "ORDER BY ap.id DESC";

        try (Connection con = ConexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, historiaMedicaId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearAntecedentePersonal(rs));
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error al listar antecedentes personales.", e);
        }

        return lista;
    }

    /**
     * Elimina un antecedente personal por identificador.
     *
     * @param id identificador del registro.
     */
    public void eliminarAntecedentePersonal(int id) {
        eliminarPorId("antecedente_personal", id, "Error al eliminar el antecedente personal.");
    }

    /**
     * Agrega un antecedente familiar a una historia médica.
     *
     * @param antecedente antecedente familiar a registrar.
     */
    public void agregarAntecedenteFamiliar(AntecedenteFamiliar antecedente) {
        String sql = "INSERT INTO antecedente_familiar "
                + "(historia_medica_id, vinculo_consanguineo, observaciones) "
                + "VALUES (?, ?, ?)";

        try (Connection con = ConexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, antecedente.getHistoriaMedicaId());
            ps.setString(2, antecedente.getVinculoConsanguineo());
            ps.setString(3, antecedente.getObservaciones());

            ps.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Error al agregar el antecedente familiar.", e);
        }
    }

    /**
     * Lista los antecedentes familiares de una historia médica.
     *
     * @param historiaMedicaId identificador de la historia médica.
     * @return lista de antecedentes familiares.
     */
    public List<AntecedenteFamiliar> listarAntecedentesFamiliares(int historiaMedicaId) {
        List<AntecedenteFamiliar> lista = new ArrayList<>();

        String sql = "SELECT id, historia_medica_id, vinculo_consanguineo, observaciones, created_at, updated_at "
                + "FROM antecedente_familiar "
                + "WHERE historia_medica_id = ? "
                + "ORDER BY id DESC";

        try (Connection con = ConexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, historiaMedicaId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearAntecedenteFamiliar(rs));
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error al listar antecedentes familiares.", e);
        }

        return lista;
    }

    /**
     * Elimina un antecedente familiar por identificador.
     *
     * @param id identificador del registro.
     */
    public void eliminarAntecedenteFamiliar(int id) {
        eliminarPorId("antecedente_familiar", id, "Error al eliminar el antecedente familiar.");
    }

    /**
     * Agrega un antecedente quirúrgico a una historia médica.
     *
     * @param antecedente antecedente quirúrgico a registrar.
     */
    public void agregarAntecedenteQuirurgico(AntecedenteQuirurgico antecedente) {
        String sql = "INSERT INTO antecedente_quirurgico "
                + "(historia_medica_id, tipo_procedimiento, observaciones) "
                + "VALUES (?, ?, ?)";

        try (Connection con = ConexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, antecedente.getHistoriaMedicaId());
            ps.setString(2, antecedente.getTipoProcedimiento());
            ps.setString(3, antecedente.getObservaciones());

            ps.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Error al agregar el antecedente quirúrgico.", e);
        }
    }

    /**
     * Lista los antecedentes quirúrgicos de una historia médica.
     *
     * @param historiaMedicaId identificador de la historia médica.
     * @return lista de antecedentes quirúrgicos.
     */
    public List<AntecedenteQuirurgico> listarAntecedentesQuirurgicos(int historiaMedicaId) {
        List<AntecedenteQuirurgico> lista = new ArrayList<>();

        String sql = "SELECT id, historia_medica_id, tipo_procedimiento, observaciones, created_at, updated_at "
                + "FROM antecedente_quirurgico "
                + "WHERE historia_medica_id = ? "
                + "ORDER BY id DESC";

        try (Connection con = ConexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, historiaMedicaId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearAntecedenteQuirurgico(rs));
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error al listar antecedentes quirúrgicos.", e);
        }

        return lista;
    }

    /**
     * Elimina un antecedente quirúrgico por identificador.
     *
     * @param id identificador del registro.
     */
    public void eliminarAntecedenteQuirurgico(int id) {
        eliminarPorId("antecedente_quirurgico", id, "Error al eliminar el antecedente quirúrgico.");
    }

    /**
     * Agrega un hábito o elemento de estilo de vida a una historia médica.
     *
     * @param habito hábito a registrar.
     */
    public void agregarHabitoEstiloVida(HabitoEstiloVida habito) {
        String sql = "INSERT INTO habito_estilo_vida "
                + "(historia_medica_id, tipo_habito, observaciones) "
                + "VALUES (?, ?, ?)";

        try (Connection con = ConexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, habito.getHistoriaMedicaId());
            ps.setInt(2, habito.getTipoHabito());
            ps.setString(3, habito.getObservaciones());

            ps.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Error al agregar el hábito o estilo de vida.", e);
        }
    }

    /**
     * Lista hábitos y estilos de vida de una historia médica.
     *
     * @param historiaMedicaId identificador de la historia médica.
     * @return lista de hábitos y estilos de vida.
     */
    public List<HabitoEstiloVida> listarHabitosEstiloVida(int historiaMedicaId) {
        List<HabitoEstiloVida> lista = new ArrayList<>();

        String sql = "SELECT h.id, h.historia_medica_id, h.tipo_habito, "
                + "c.nombre AS tipo_habito_nombre, "
                + "h.observaciones, h.created_at, h.updated_at "
                + "FROM habito_estilo_vida h "
                + "INNER JOIN cat_tipo_habito c ON c.codigo = h.tipo_habito "
                + "WHERE h.historia_medica_id = ? "
                + "ORDER BY h.id DESC";

        try (Connection con = ConexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, historiaMedicaId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearHabitoEstiloVida(rs));
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error al listar hábitos y estilos de vida.", e);
        }

        return lista;
    }

    /**
     * Elimina un hábito o estilo de vida por identificador.
     *
     * @param id identificador del registro.
     */
    public void eliminarHabitoEstiloVida(int id) {
        eliminarPorId("habito_estilo_vida", id, "Error al eliminar el hábito o estilo de vida.");
    }

    /**
     * Ejecuta una eliminación simple por id.
     *
     * El nombre de tabla no viene desde formularios ni desde el usuario,
     * sino desde métodos internos controlados, por eso se permite construir
     * esta sentencia con nombres de tablas fijos.
     *
     * @param tabla nombre de la tabla.
     * @param id identificador del registro.
     * @param mensajeError mensaje funcional para envolver errores SQL.
     */
    private void eliminarPorId(String tabla, int id, String mensajeError) {
        String sql = "DELETE FROM " + tabla + " WHERE id = ?";

        try (Connection con = ConexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException(mensajeError, e);
        }
    }

    /**
     * Convierte una fila SQL en objeto HistoriaMedica.
     */
    private HistoriaMedica mapearHistoriaMedica(ResultSet rs) throws SQLException {
        HistoriaMedica historia = new HistoriaMedica();

        historia.setId(rs.getInt("id"));
        historia.setPacienteId(rs.getInt("paciente_id"));
        historia.setCreatedAt(rs.getTimestamp("created_at"));
        historia.setUpdatedAt(rs.getTimestamp("updated_at"));

        return historia;
    }

    /**
     * Convierte una fila SQL en objeto DiagnosticoBase.
     */
    private DiagnosticoBase mapearDiagnosticoBase(ResultSet rs) throws SQLException {
        DiagnosticoBase diagnostico = new DiagnosticoBase();

        diagnostico.setId(rs.getInt("id"));
        diagnostico.setHistoriaMedicaId(rs.getInt("historia_medica_id"));
        diagnostico.setNombreDiagnostico(rs.getString("nombre_diagnostico"));
        diagnostico.setObservaciones(rs.getString("observaciones"));
        diagnostico.setCreatedAt(rs.getTimestamp("created_at"));
        diagnostico.setUpdatedAt(rs.getTimestamp("updated_at"));

        return diagnostico;
    }

    /**
     * Convierte una fila SQL en objeto Comorbilidad.
     */
    private Comorbilidad mapearComorbilidad(ResultSet rs) throws SQLException {
        Comorbilidad comorbilidad = new Comorbilidad();

        comorbilidad.setId(rs.getInt("id"));
        comorbilidad.setHistoriaMedicaId(rs.getInt("historia_medica_id"));
        comorbilidad.setNombreComorbilidad(rs.getString("nombre_comorbilidad"));
        comorbilidad.setObservaciones(rs.getString("observaciones"));
        comorbilidad.setCreatedAt(rs.getTimestamp("created_at"));
        comorbilidad.setUpdatedAt(rs.getTimestamp("updated_at"));

        return comorbilidad;
    }

    /**
     * Convierte una fila SQL en objeto Alergia.
     */
    private Alergia mapearAlergia(ResultSet rs) throws SQLException {
        Alergia alergia = new Alergia();

        alergia.setId(rs.getInt("id"));
        alergia.setHistoriaMedicaId(rs.getInt("historia_medica_id"));
        alergia.setTipoAlergia(rs.getInt("tipo_alergia"));
        alergia.setTipoAlergiaNombre(rs.getString("tipo_alergia_nombre"));
        alergia.setObservaciones(rs.getString("observaciones"));
        alergia.setCreatedAt(rs.getTimestamp("created_at"));
        alergia.setUpdatedAt(rs.getTimestamp("updated_at"));

        return alergia;
    }

    /**
     * Convierte una fila SQL en objeto AntecedentePersonal.
     */
    private AntecedentePersonal mapearAntecedentePersonal(ResultSet rs) throws SQLException {
        AntecedentePersonal antecedente = new AntecedentePersonal();

        antecedente.setId(rs.getInt("id"));
        antecedente.setHistoriaMedicaId(rs.getInt("historia_medica_id"));
        antecedente.setTipoAntecedente(rs.getInt("tipo_antecedente"));
        antecedente.setTipoAntecedenteNombre(rs.getString("tipo_antecedente_nombre"));
        antecedente.setObservaciones(rs.getString("observaciones"));
        antecedente.setCreatedAt(rs.getTimestamp("created_at"));
        antecedente.setUpdatedAt(rs.getTimestamp("updated_at"));

        return antecedente;
    }

    /**
     * Convierte una fila SQL en objeto AntecedenteFamiliar.
     */
    private AntecedenteFamiliar mapearAntecedenteFamiliar(ResultSet rs) throws SQLException {
        AntecedenteFamiliar antecedente = new AntecedenteFamiliar();

        antecedente.setId(rs.getInt("id"));
        antecedente.setHistoriaMedicaId(rs.getInt("historia_medica_id"));
        antecedente.setVinculoConsanguineo(rs.getString("vinculo_consanguineo"));
        antecedente.setObservaciones(rs.getString("observaciones"));
        antecedente.setCreatedAt(rs.getTimestamp("created_at"));
        antecedente.setUpdatedAt(rs.getTimestamp("updated_at"));

        return antecedente;
    }

    /**
     * Convierte una fila SQL en objeto AntecedenteQuirurgico.
     */
    private AntecedenteQuirurgico mapearAntecedenteQuirurgico(ResultSet rs) throws SQLException {
        AntecedenteQuirurgico antecedente = new AntecedenteQuirurgico();

        antecedente.setId(rs.getInt("id"));
        antecedente.setHistoriaMedicaId(rs.getInt("historia_medica_id"));
        antecedente.setTipoProcedimiento(rs.getString("tipo_procedimiento"));
        antecedente.setObservaciones(rs.getString("observaciones"));
        antecedente.setCreatedAt(rs.getTimestamp("created_at"));
        antecedente.setUpdatedAt(rs.getTimestamp("updated_at"));

        return antecedente;
    }

    /**
     * Convierte una fila SQL en objeto HabitoEstiloVida.
     */
    private HabitoEstiloVida mapearHabitoEstiloVida(ResultSet rs) throws SQLException {
        HabitoEstiloVida habito = new HabitoEstiloVida();

        habito.setId(rs.getInt("id"));
        habito.setHistoriaMedicaId(rs.getInt("historia_medica_id"));
        habito.setTipoHabito(rs.getInt("tipo_habito"));
        habito.setTipoHabitoNombre(rs.getString("tipo_habito_nombre"));
        habito.setObservaciones(rs.getString("observaciones"));
        habito.setCreatedAt(rs.getTimestamp("created_at"));
        habito.setUpdatedAt(rs.getTimestamp("updated_at"));

        return habito;
    }
}