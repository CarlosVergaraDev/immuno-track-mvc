package com.mycompany.immunotrack.conexion;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Gestiona la conexión JDBC con la base de datos MySQL del sistema.
 *
 * Esta clase centraliza los datos de conexión para que los DAO no repitan
 * la configuración de URL, usuario y contraseña en cada operación.
 *
 * En esta etapa del proyecto se utiliza DriverManager por simplicidad,
 * ya que resulta suficiente para un entorno académico y de desarrollo local.
 */
public class ConexionDB {

    /**
     * Cadena de conexión hacia la base de datos immuno_track.
     *
     * - useSSL=false evita requerimientos de configuración SSL en ambiente local.
     * - serverTimezone=UTC ayuda a prevenir inconsistencias relacionadas
     *   con la zona horaria al trabajar con fechas y horas.
     */
    private static final String URL =
            "jdbc:mysql://localhost:3306/immuno_track?useSSL=false&serverTimezone=UTC";

    /**
     * Usuario configurado para acceder a MySQL.
     */
    private static final String USER = "root";

    /**
     * Contraseña correspondiente al usuario de base de datos.
     *
     * Debe ser reemplazada por la credencial real del entorno local.
     */
    private static final String PASSWORD = "TU_PASSWORD_AQUI";

    /**
     * Carga explícitamente el driver JDBC de MySQL al iniciar la clase.
     *
     * Aunque en algunos entornos modernos el driver puede registrarse
     * automáticamente, esta inicialización evita errores de reconocimiento
     * del conector al desplegar el proyecto en Tomcat.
     */
    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new RuntimeException("No fue posible cargar el driver JDBC de MySQL.", e);
        }
    }

    /**
     * Constructor privado para impedir instanciación.
     *
     * La clase se utiliza únicamente como punto de acceso estático
     * a la conexión de base de datos.
     */
    private ConexionDB() {
    }

    /**
     * Retorna una conexión activa hacia la base de datos.
     *
     * Cada DAO invoca este método cuando necesita ejecutar consultas
     * o actualizaciones sobre MySQL.
     *
     * @return conexión JDBC lista para ser utilizada
     * @throws SQLException si ocurre un error al establecer la conexión
     */
    public static Connection obtenerConexion() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}