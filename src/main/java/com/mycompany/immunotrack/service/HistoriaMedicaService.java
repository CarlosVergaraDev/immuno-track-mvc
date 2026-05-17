package com.mycompany.immunotrack.service;

import com.mycompany.immunotrack.dao.historia.HistoriaMedicaDAO;
import com.mycompany.immunotrack.modelo.historia.Alergia;
import com.mycompany.immunotrack.modelo.historia.AntecedenteFamiliar;
import com.mycompany.immunotrack.modelo.historia.AntecedentePersonal;
import com.mycompany.immunotrack.modelo.historia.AntecedenteQuirurgico;
import com.mycompany.immunotrack.modelo.historia.Comorbilidad;
import com.mycompany.immunotrack.modelo.historia.DiagnosticoBase;
import com.mycompany.immunotrack.modelo.historia.HabitoEstiloVida;
import com.mycompany.immunotrack.modelo.historia.HistoriaMedica;

import java.util.List;

/**
 * Capa de servicio del módulo de Historia Médica.
 *
 * Responsabilidad principal:
 * - Validar los datos recibidos desde el Servlet.
 * - Crear o recuperar la historia médica del paciente.
 * - Construir los objetos del modelo antes de enviarlos al DAO.
 * - Mantener al Servlet libre de reglas de negocio y validaciones repetidas.
 *
 * Esta clase no ejecuta SQL directamente. Esa responsabilidad pertenece
 * a HistoriaMedicaDAO.
 */
public class HistoriaMedicaService {

    private final HistoriaMedicaDAO historiaDAO = new HistoriaMedicaDAO();

    /**
     * Obtiene la historia médica asociada a un paciente.
     *
     * Si todavía no existe, se crea automáticamente para permitir
     * que el doctor empiece a diligenciar la información clínica.
     *
     * @param pacienteId identificador del paciente.
     * @return historia médica existente o recién creada.
     */
    public HistoriaMedica obtenerOCrearHistoriaPorPaciente(int pacienteId) {
        validarId(pacienteId, "El identificador del paciente no es válido.");
        return historiaDAO.obtenerOCrearHistoriaPorPaciente(pacienteId);
    }

    /**
     * Obtiene el diagnóstico base de un paciente.
     *
     * @param pacienteId identificador del paciente.
     * @return diagnóstico base registrado o null si aún no existe.
     */
    public DiagnosticoBase obtenerDiagnosticoBasePorPaciente(int pacienteId) {
        HistoriaMedica historia = obtenerOCrearHistoriaPorPaciente(pacienteId);
        return historiaDAO.obtenerDiagnosticoBase(historia.getId());
    }

    /**
     * Guarda o actualiza el diagnóstico base del paciente.
     *
     * La historia médica solo debe tener un diagnóstico base principal.
     * Si ya existe, se actualiza; si no existe, se crea.
     *
     * @param pacienteId identificador del paciente.
     * @param nombreDiagnostico nombre del diagnóstico principal.
     * @param observaciones información adicional del diagnóstico.
     */
    public void guardarDiagnosticoBase(int pacienteId, String nombreDiagnostico, String observaciones) {
        HistoriaMedica historia = obtenerOCrearHistoriaPorPaciente(pacienteId);

        DiagnosticoBase diagnostico = new DiagnosticoBase();
        diagnostico.setHistoriaMedicaId(historia.getId());
        diagnostico.setNombreDiagnostico(validarTextoObligatorio(nombreDiagnostico, "El diagnóstico base"));
        diagnostico.setObservaciones(limpiarTextoOpcional(observaciones));

        historiaDAO.guardarOActualizarDiagnosticoBase(diagnostico);
    }

      
    
    /**
    * Elimina el diagnóstico base registrado.
    *
    * Esta operación deja nuevamente disponible el formulario para crear
    * un nuevo diagnóstico base en la historia médica del paciente.
    *
    * @param id identificador del diagnóstico base.
    */
   public void eliminarDiagnosticoBase(int id) {
       validarId(id, "El identificador del diagnóstico base no es válido.");
       historiaDAO.eliminarDiagnosticoBase(id);
   }
    
    
    /**
     * Lista las comorbilidades del paciente.
     *
     * @param pacienteId identificador del paciente.
     * @return lista de comorbilidades asociadas.
     */
    public List<Comorbilidad> listarComorbilidadesPorPaciente(int pacienteId) {
        HistoriaMedica historia = obtenerOCrearHistoriaPorPaciente(pacienteId);
        return historiaDAO.listarComorbilidades(historia.getId());
    }

    /**
     * Agrega una comorbilidad a la historia médica.
     *
     * @param pacienteId identificador del paciente.
     * @param nombreComorbilidad nombre de la comorbilidad.
     * @param observaciones información adicional.
     */
    public void agregarComorbilidad(int pacienteId, String nombreComorbilidad, String observaciones) {
        HistoriaMedica historia = obtenerOCrearHistoriaPorPaciente(pacienteId);

        Comorbilidad comorbilidad = new Comorbilidad();
        comorbilidad.setHistoriaMedicaId(historia.getId());
        comorbilidad.setNombreComorbilidad(validarTextoObligatorio(nombreComorbilidad, "La comorbilidad"));
        comorbilidad.setObservaciones(limpiarTextoOpcional(observaciones));

        historiaDAO.agregarComorbilidad(comorbilidad);
    }

    public void eliminarComorbilidad(int id) {
        validarId(id, "El identificador de la comorbilidad no es válido.");
        historiaDAO.eliminarComorbilidad(id);
    }

    /**
     * Lista las alergias registradas para el paciente.
     *
     * @param pacienteId identificador del paciente.
     * @return lista de alergias.
     */
    public List<Alergia> listarAlergiasPorPaciente(int pacienteId) {
        HistoriaMedica historia = obtenerOCrearHistoriaPorPaciente(pacienteId);
        return historiaDAO.listarAlergias(historia.getId());
    }

    /**
     * Agrega una alergia a la historia médica.
     *
     * @param pacienteId identificador del paciente.
     * @param tipoAlergia código del catálogo de tipo de alergia.
     * @param observaciones información adicional.
     */
    public void agregarAlergia(int pacienteId, int tipoAlergia, String observaciones) {
        HistoriaMedica historia = obtenerOCrearHistoriaPorPaciente(pacienteId);

        Alergia alergia = new Alergia();
        alergia.setHistoriaMedicaId(historia.getId());
        alergia.setTipoAlergia(validarCodigoCatalogo(tipoAlergia, "Debe seleccionar un tipo de alergia."));
        alergia.setObservaciones(validarTextoObligatorio(observaciones, "La información de la alergia"));

        historiaDAO.agregarAlergia(alergia);
    }

    public void eliminarAlergia(int id) {
        validarId(id, "El identificador de la alergia no es válido.");
        historiaDAO.eliminarAlergia(id);
    }

    /**
     * Lista los antecedentes personales del paciente.
     *
     * @param pacienteId identificador del paciente.
     * @return lista de antecedentes personales.
     */
    public List<AntecedentePersonal> listarAntecedentesPersonalesPorPaciente(int pacienteId) {
        HistoriaMedica historia = obtenerOCrearHistoriaPorPaciente(pacienteId);
        return historiaDAO.listarAntecedentesPersonales(historia.getId());
    }

    /**
     * Agrega un antecedente personal a la historia médica.
     *
     * @param pacienteId identificador del paciente.
     * @param tipoAntecedente código del catálogo de antecedente personal.
     * @param observaciones información adicional.
     */
    public void agregarAntecedentePersonal(int pacienteId, int tipoAntecedente, String observaciones) {
        HistoriaMedica historia = obtenerOCrearHistoriaPorPaciente(pacienteId);

        AntecedentePersonal antecedente = new AntecedentePersonal();
        antecedente.setHistoriaMedicaId(historia.getId());
        antecedente.setTipoAntecedente(validarCodigoCatalogo(tipoAntecedente, "Debe seleccionar un tipo de antecedente personal."));
        antecedente.setObservaciones(validarTextoObligatorio(observaciones, "La información del antecedente personal"));

        historiaDAO.agregarAntecedentePersonal(antecedente);
    }

    public void eliminarAntecedentePersonal(int id) {
        validarId(id, "El identificador del antecedente personal no es válido.");
        historiaDAO.eliminarAntecedentePersonal(id);
    }

    /**
     * Lista los antecedentes familiares del paciente.
     *
     * @param pacienteId identificador del paciente.
     * @return lista de antecedentes familiares.
     */
    public List<AntecedenteFamiliar> listarAntecedentesFamiliaresPorPaciente(int pacienteId) {
        HistoriaMedica historia = obtenerOCrearHistoriaPorPaciente(pacienteId);
        return historiaDAO.listarAntecedentesFamiliares(historia.getId());
    }

    /**
     * Agrega un antecedente familiar.
     *
     * @param pacienteId identificador del paciente.
     * @param vinculoConsanguineo vínculo familiar.
     * @param observaciones información clínica del antecedente.
     */
    public void agregarAntecedenteFamiliar(int pacienteId, String vinculoConsanguineo, String observaciones) {
        HistoriaMedica historia = obtenerOCrearHistoriaPorPaciente(pacienteId);

        AntecedenteFamiliar antecedente = new AntecedenteFamiliar();
        antecedente.setHistoriaMedicaId(historia.getId());
        antecedente.setVinculoConsanguineo(validarTextoObligatorio(vinculoConsanguineo, "El vínculo consanguíneo"));
        antecedente.setObservaciones(validarTextoObligatorio(observaciones, "La información del antecedente familiar"));

        historiaDAO.agregarAntecedenteFamiliar(antecedente);
    }

    public void eliminarAntecedenteFamiliar(int id) {
        validarId(id, "El identificador del antecedente familiar no es válido.");
        historiaDAO.eliminarAntecedenteFamiliar(id);
    }

    /**
     * Lista los antecedentes quirúrgicos del paciente.
     *
     * @param pacienteId identificador del paciente.
     * @return lista de antecedentes quirúrgicos.
     */
    public List<AntecedenteQuirurgico> listarAntecedentesQuirurgicosPorPaciente(int pacienteId) {
        HistoriaMedica historia = obtenerOCrearHistoriaPorPaciente(pacienteId);
        return historiaDAO.listarAntecedentesQuirurgicos(historia.getId());
    }

    /**
     * Agrega un antecedente quirúrgico.
     *
     * @param pacienteId identificador del paciente.
     * @param tipoProcedimiento tipo de procedimiento realizado.
     * @param observaciones información adicional.
     */
    public void agregarAntecedenteQuirurgico(int pacienteId, String tipoProcedimiento, String observaciones) {
        HistoriaMedica historia = obtenerOCrearHistoriaPorPaciente(pacienteId);

        AntecedenteQuirurgico antecedente = new AntecedenteQuirurgico();
        antecedente.setHistoriaMedicaId(historia.getId());
        antecedente.setTipoProcedimiento(validarTextoObligatorio(tipoProcedimiento, "El tipo de procedimiento"));
        antecedente.setObservaciones(validarTextoObligatorio(observaciones, "La información del antecedente quirúrgico"));

        historiaDAO.agregarAntecedenteQuirurgico(antecedente);
    }

    public void eliminarAntecedenteQuirurgico(int id) {
        validarId(id, "El identificador del antecedente quirúrgico no es válido.");
        historiaDAO.eliminarAntecedenteQuirurgico(id);
    }

    /**
     * Lista los hábitos y estilos de vida del paciente.
     *
     * @param pacienteId identificador del paciente.
     * @return lista de hábitos.
     */
    public List<HabitoEstiloVida> listarHabitosEstiloVidaPorPaciente(int pacienteId) {
        HistoriaMedica historia = obtenerOCrearHistoriaPorPaciente(pacienteId);
        return historiaDAO.listarHabitosEstiloVida(historia.getId());
    }

    /**
     * Agrega un hábito o aspecto de estilo de vida.
     *
     * @param pacienteId identificador del paciente.
     * @param tipoHabito código del catálogo de hábitos.
     * @param observaciones información adicional.
     */
    public void agregarHabitoEstiloVida(int pacienteId, int tipoHabito, String observaciones) {
        HistoriaMedica historia = obtenerOCrearHistoriaPorPaciente(pacienteId);

        HabitoEstiloVida habito = new HabitoEstiloVida();
        habito.setHistoriaMedicaId(historia.getId());
        habito.setTipoHabito(validarCodigoCatalogo(tipoHabito, "Debe seleccionar un tipo de hábito."));
        habito.setObservaciones(validarTextoObligatorio(observaciones, "La información del hábito"));

        historiaDAO.agregarHabitoEstiloVida(habito);
    }

    public void eliminarHabitoEstiloVida(int id) {
        validarId(id, "El identificador del hábito no es válido.");
        historiaDAO.eliminarHabitoEstiloVida(id);
    }

    /**
     * Valida identificadores numéricos.
     *
     * @param id identificador recibido.
     * @param mensaje mensaje en caso de error.
     */
    private void validarId(int id, String mensaje) {
        if (id <= 0) {
            throw new IllegalArgumentException(mensaje);
        }
    }

    /**
     * Valida códigos provenientes de catálogos.
     *
     * @param codigo código recibido desde un select.
     * @param mensaje mensaje en caso de error.
     * @return código validado.
     */
    private int validarCodigoCatalogo(int codigo, String mensaje) {
        if (codigo <= 0) {
            throw new IllegalArgumentException(mensaje);
        }

        return codigo;
    }

    /**
     * Valida que un texto obligatorio tenga contenido real.
     *
     * @param valor valor recibido.
     * @param nombreCampo nombre funcional del campo.
     * @return texto limpio.
     */
    private String validarTextoObligatorio(String valor, String nombreCampo) {
        if (valor == null || valor.trim().isEmpty()) {
            throw new IllegalArgumentException(nombreCampo + " es obligatorio.");
        }

        return valor.trim();
    }

    /**
     * Limpia textos opcionales.
     *
     * Si el usuario no escribe nada, se guarda una cadena vacía para evitar
     * valores null innecesarios en la vista.
     *
     * @param valor valor recibido.
     * @return texto limpio o cadena vacía.
     */
    private String limpiarTextoOpcional(String valor) {
        if (valor == null) {
            return "";
        }

        return valor.trim();
    }
}