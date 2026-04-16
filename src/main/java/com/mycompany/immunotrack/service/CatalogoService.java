package com.mycompany.immunotrack.service;

import com.mycompany.immunotrack.dao.catalogo.CiudadDAO;
import com.mycompany.immunotrack.dao.catalogo.DepartamentoDAO;
import com.mycompany.immunotrack.dao.catalogo.EpsAseguradoraDAO;
import com.mycompany.immunotrack.dao.catalogo.EspecialidadMedicaDAO;
import com.mycompany.immunotrack.dao.catalogo.EstadoCivilDAO;
import com.mycompany.immunotrack.dao.catalogo.GeneroDAO;
import com.mycompany.immunotrack.dao.catalogo.TipoDocumentoDAO;
import com.mycompany.immunotrack.modelo.catalogo.Ciudad;
import com.mycompany.immunotrack.modelo.catalogo.Departamento;
import com.mycompany.immunotrack.modelo.catalogo.EpsAseguradora;
import com.mycompany.immunotrack.modelo.catalogo.EspecialidadMedica;
import com.mycompany.immunotrack.modelo.catalogo.EstadoCivil;
import com.mycompany.immunotrack.modelo.catalogo.Genero;
import com.mycompany.immunotrack.modelo.catalogo.TipoDocumento;

import java.util.List;

/**
 * Service de catálogos del sistema.
 *
 * Responsabilidad:
 * - centralizar la lectura de catálogos reutilizables
 * - evitar que los Servlets llamen directamente a múltiples DAO de catálogos
 *
 * Ventaja:
 * - deja una sola puerta de acceso para cargar los combos del sistema
 * - simplifica bastante el Servlet del paciente y del registro del doctor
 */
public class CatalogoService {

    private final EspecialidadMedicaDAO especialidadMedicaDAO = new EspecialidadMedicaDAO();
    private final TipoDocumentoDAO tipoDocumentoDAO = new TipoDocumentoDAO();
    private final GeneroDAO generoDAO = new GeneroDAO();
    private final DepartamentoDAO departamentoDAO = new DepartamentoDAO();
    private final CiudadDAO ciudadDAO = new CiudadDAO();
    private final EstadoCivilDAO estadoCivilDAO = new EstadoCivilDAO();
    private final EpsAseguradoraDAO epsAseguradoraDAO = new EpsAseguradoraDAO();

    /**
     * Lista las especialidades médicas.
     *
     * @return lista de especialidades
     */
    public List<EspecialidadMedica> listarEspecialidades() {
        return especialidadMedicaDAO.listar();
    }

    /**
     * Lista tipos de documento.
     *
     * @return lista de tipos de documento
     */
    public List<TipoDocumento> listarTiposDocumento() {
        return tipoDocumentoDAO.listar();
    }

    /**
     * Lista géneros.
     *
     * @return lista de géneros
     */
    public List<Genero> listarGeneros() {
        return generoDAO.listar();
    }

    /**
     * Lista departamentos.
     *
     * @return lista de departamentos
     */
    public List<Departamento> listarDepartamentos() {
        return departamentoDAO.listar();
    }

    /**
     * Lista ciudades de todo el catálogo.
     *
     * @return lista total de ciudades
     */
    public List<Ciudad> listarCiudades() {
        return ciudadDAO.listar();
    }

    /**
     * Lista ciudades de un departamento específico.
     *
     * @param departamentoCodigo código del departamento
     * @return lista de ciudades del departamento
     */
    public List<Ciudad> listarCiudadesPorDepartamento(int departamentoCodigo) {
        return ciudadDAO.listarPorDepartamento(departamentoCodigo);
    }

    /**
     * Lista estados civiles.
     *
     * @return lista de estados civiles
     */
    public List<EstadoCivil> listarEstadosCiviles() {
        return estadoCivilDAO.listar();
    }

    /**
     * Lista EPS o aseguradoras.
     *
     * @return lista de EPS/aseguradoras
     */
    public List<EpsAseguradora> listarEpsAseguradoras() {
        return epsAseguradoraDAO.listar();
    }
}