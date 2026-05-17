package com.mycompany.immunotrack.service;

import com.mycompany.immunotrack.dao.medicamento.MedicamentoDAO;
import com.mycompany.immunotrack.modelo.catalogo.CatalogoItem;
import com.mycompany.immunotrack.modelo.medicamento.Medicamento;

import java.math.BigDecimal;
import java.util.List;

/**
 * Capa de servicio del módulo de Medicamentos.
 *
 * Responsabilidad principal:
 * - Validar los datos recibidos desde el Servlet.
 * - Construir objetos Medicamento correctamente formados.
 * - Evitar que el Servlet contenga lógica de negocio.
 * - Delegar la persistencia al DAO.
 *
 * Esta clase no ejecuta SQL directamente. Su función es preparar y validar
 * la información antes de enviarla a MedicamentoDAO.
 */
public class MedicamentoService {

    private final MedicamentoDAO medicamentoDAO = new MedicamentoDAO();

    /**
     * Lista los medicamentos asociados a un paciente.
     *
     * @param pacienteId identificador del paciente.
     * @return lista de medicamentos registrados.
     */
    public List<Medicamento> listarMedicamentosPorPaciente(int pacienteId) {
        validarId(pacienteId, "El identificador del paciente no es válido.");
        return medicamentoDAO.listarPorPaciente(pacienteId);
    }

    /**
     * Busca un medicamento específico dentro del paciente seleccionado.
     *
     * @param medicamentoId identificador del medicamento.
     * @param pacienteId identificador del paciente.
     * @return medicamento encontrado.
     */
    public Medicamento obtenerMedicamentoPorId(int medicamentoId, int pacienteId) {
        validarId(medicamentoId, "El identificador del medicamento no es válido.");
        validarId(pacienteId, "El identificador del paciente no es válido.");

        Medicamento medicamento = medicamentoDAO.buscarPorIdYPaciente(medicamentoId, pacienteId);

        if (medicamento == null) {
            throw new IllegalArgumentException("No se encontró el medicamento solicitado.");
        }

        return medicamento;
    }

    /**
     * Registra un nuevo medicamento para un paciente.
     *
     * @param pacienteId identificador del paciente.
     * @param nombreMedicamento nombre del medicamento.
     * @param presentacionTexto código de presentación.
     * @param concentracionValorTexto valor de concentración.
     * @param concentracionUnidadTexto código de unidad de concentración.
     * @param cantidadPrincipalTexto cantidad principal de toma.
     * @param frecuenciaValorTexto intervalo numérico de frecuencia.
     * @param frecuenciaUnidadTexto unidad de frecuencia.
     * @param observaciones información adicional.
     */
    public void registrarMedicamento(int pacienteId,
                                     String nombreMedicamento,
                                     String presentacionTexto,
                                     String concentracionValorTexto,
                                     String concentracionUnidadTexto,
                                     String cantidadPrincipalTexto,
                                     String frecuenciaValorTexto,
                                     String frecuenciaUnidadTexto,
                                     String observaciones) {

        validarId(pacienteId, "El identificador del paciente no es válido.");

        Medicamento medicamento = construirMedicamentoValidado(
                pacienteId,
                0,
                nombreMedicamento,
                presentacionTexto,
                concentracionValorTexto,
                concentracionUnidadTexto,
                cantidadPrincipalTexto,
                frecuenciaValorTexto,
                frecuenciaUnidadTexto,
                observaciones,
                "ACTIVO"
        );

        medicamentoDAO.insertar(medicamento);
    }

    /**
     * Actualiza un medicamento existente.
     *
     * @param medicamentoId identificador del medicamento.
     * @param pacienteId identificador del paciente.
     * @param nombreMedicamento nombre del medicamento.
     * @param presentacionTexto código de presentación.
     * @param concentracionValorTexto valor de concentración.
     * @param concentracionUnidadTexto código de unidad de concentración.
     * @param cantidadPrincipalTexto cantidad principal de toma.
     * @param frecuenciaValorTexto intervalo numérico de frecuencia.
     * @param frecuenciaUnidadTexto unidad de frecuencia.
     * @param observaciones información adicional.
     * @param estado estado del tratamiento.
     */
    public void actualizarMedicamento(int medicamentoId,
                                      int pacienteId,
                                      String nombreMedicamento,
                                      String presentacionTexto,
                                      String concentracionValorTexto,
                                      String concentracionUnidadTexto,
                                      String cantidadPrincipalTexto,
                                      String frecuenciaValorTexto,
                                      String frecuenciaUnidadTexto,
                                      String observaciones,
                                      String estado) {

        validarId(medicamentoId, "El identificador del medicamento no es válido.");
        validarId(pacienteId, "El identificador del paciente no es válido.");

        /*
            Se valida primero que el medicamento exista dentro del paciente actual.
            Esto evita actualizar registros que no pertenecen al contexto clínico abierto.
        */
        obtenerMedicamentoPorId(medicamentoId, pacienteId);

        Medicamento medicamento = construirMedicamentoValidado(
                pacienteId,
                medicamentoId,
                nombreMedicamento,
                presentacionTexto,
                concentracionValorTexto,
                concentracionUnidadTexto,
                cantidadPrincipalTexto,
                frecuenciaValorTexto,
                frecuenciaUnidadTexto,
                observaciones,
                estado
        );

        medicamentoDAO.actualizar(medicamento);
    }

    /**
     * Elimina un medicamento del paciente.
     *
     * @param medicamentoId identificador del medicamento.
     * @param pacienteId identificador del paciente.
     */
    public void eliminarMedicamento(int medicamentoId, int pacienteId) {
        validarId(medicamentoId, "El identificador del medicamento no es válido.");
        validarId(pacienteId, "El identificador del paciente no es válido.");

        /*
            Se confirma que el medicamento exista dentro del paciente antes de eliminar.
        */
        obtenerMedicamentoPorId(medicamentoId, pacienteId);

        medicamentoDAO.eliminar(medicamentoId, pacienteId);
    }

    /**
     * Lista las presentaciones disponibles para medicamentos.
     *
     * @return catálogo de presentaciones.
     */
    public List<CatalogoItem> listarPresentaciones() {
        return medicamentoDAO.listarPresentaciones();
    }

    /**
     * Lista unidades de concentración disponibles.
     *
     * @return catálogo de unidades de concentración.
     */
    public List<CatalogoItem> listarUnidadesConcentracion() {
        return medicamentoDAO.listarUnidadesConcentracion();
    }

    /**
     * Lista unidades de frecuencia disponibles.
     *
     * @return catálogo de unidades de frecuencia.
     */
    public List<CatalogoItem> listarUnidadesFrecuencia() {
        return medicamentoDAO.listarUnidadesFrecuencia();
    }

    /**
     * Construye un objeto Medicamento con todos sus datos validados.
     *
     * Este método centraliza la validación para evitar repetir la misma lógica
     * entre registro y actualización.
     */
    private Medicamento construirMedicamentoValidado(int pacienteId,
                                                     int medicamentoId,
                                                     String nombreMedicamento,
                                                     String presentacionTexto,
                                                     String concentracionValorTexto,
                                                     String concentracionUnidadTexto,
                                                     String cantidadPrincipalTexto,
                                                     String frecuenciaValorTexto,
                                                     String frecuenciaUnidadTexto,
                                                     String observaciones,
                                                     String estado) {

        Medicamento medicamento = new Medicamento();

        medicamento.setId(medicamentoId);
        medicamento.setPacienteId(pacienteId);

        medicamento.setNombreMedicamento(validarTextoObligatorio(nombreMedicamento, "El nombre del medicamento"));

        medicamento.setPresentacion(
                convertirEnteroPositivo(presentacionTexto, "Debe seleccionar una presentación.")
        );

        medicamento.setConcentracionValor(
                convertirDecimalPositivo(concentracionValorTexto, "La concentración debe ser un número mayor que cero.")
        );

        medicamento.setConcentracionUnidad(
                convertirEnteroPositivo(concentracionUnidadTexto, "Debe seleccionar una unidad de concentración.")
        );

        medicamento.setCantidadPrincipal(
                convertirDecimalPositivo(cantidadPrincipalTexto, "La cantidad principal debe ser un número mayor que cero.")
        );

        medicamento.setFrecuenciaValor(
                convertirEnteroPositivo(frecuenciaValorTexto, "La frecuencia debe ser un número mayor que cero.")
        );

        medicamento.setFrecuenciaUnidad(
                convertirEnteroPositivo(frecuenciaUnidadTexto, "Debe seleccionar una unidad de frecuencia.")
        );

        medicamento.setObservaciones(limpiarTextoOpcional(observaciones));
        medicamento.setEstado(validarEstado(estado));

        return medicamento;
    }

    /**
     * Valida identificadores numéricos.
     */
    private void validarId(int id, String mensaje) {
        if (id <= 0) {
            throw new IllegalArgumentException(mensaje);
        }
    }

    /**
     * Valida un texto obligatorio y elimina espacios sobrantes.
     */
    private String validarTextoObligatorio(String valor, String nombreCampo) {
        if (valor == null || valor.trim().isEmpty()) {
            throw new IllegalArgumentException(nombreCampo + " es obligatorio.");
        }

        return valor.trim();
    }

    /**
     * Convierte un valor de texto a entero positivo.
     *
     * Se usa para códigos de catálogo y frecuencia.
     */
    private int convertirEnteroPositivo(String valor, String mensajeError) {
        try {
            int numero = Integer.parseInt(valor);

            if (numero <= 0) {
                throw new IllegalArgumentException(mensajeError);
            }

            return numero;

        } catch (NumberFormatException | NullPointerException e) {
            throw new IllegalArgumentException(mensajeError);
        }
    }

    /**
     * Convierte un valor de texto a BigDecimal positivo.
     *
     * Se usa para concentración y cantidad principal.
     */
    private BigDecimal convertirDecimalPositivo(String valor, String mensajeError) {
        try {
            BigDecimal numero = new BigDecimal(valor.trim());

            if (numero.compareTo(BigDecimal.ZERO) <= 0) {
                throw new IllegalArgumentException(mensajeError);
            }

            return numero;

        } catch (NumberFormatException | NullPointerException e) {
            throw new IllegalArgumentException(mensajeError);
        }
    }

    /**
     * Limpia textos opcionales.
     *
     * Si el campo llega vacío, se guarda como cadena vacía para simplificar
     * la visualización posterior en JSP.
     */
    private String limpiarTextoOpcional(String valor) {
        if (valor == null) {
            return "";
        }

        return valor.trim();
    }

    /**
     * Valida el estado del medicamento.
     *
     * Para esta versión se manejan estados simples:
     * - ACTIVO
     * - SUSPENDIDO
     * - FINALIZADO
     */
    private String validarEstado(String estado) {
        if (estado == null || estado.trim().isEmpty()) {
            return "ACTIVO";
        }

        String estadoLimpio = estado.trim().toUpperCase();

        if (!estadoLimpio.equals("ACTIVO")
                && !estadoLimpio.equals("SUSPENDIDO")
                && !estadoLimpio.equals("FINALIZADO")) {
            throw new IllegalArgumentException("El estado del medicamento no es válido.");
        }

        return estadoLimpio;
    }
}