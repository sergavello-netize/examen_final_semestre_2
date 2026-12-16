package cl.duoc.afinarte.config;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class ConexionBD {
    public static Connection obtenerConexion() throws SQLException {
        Properties propiedades = new Properties();
        try (InputStream archivo = ConexionBD.class.getResourceAsStream("/database.properties")) {
            if (archivo == null) throw new SQLException("No se encontró database.properties.");
            propiedades.load(archivo);
            String driver = propiedades.getProperty("db.driver");
            String url = propiedades.getProperty("db.url");
            String usuario = propiedades.getProperty("db.user");
            String clave = propiedades.getProperty("db.password");
            if (driver == null || driver.isBlank() || url == null || url.isBlank()
                    || usuario == null || usuario.isBlank() || clave == null) {
                throw new SQLException("Completa las cuatro propiedades de database.properties.");
            }
            Class.forName(driver);
            return DriverManager.getConnection(url, usuario, clave);
        } catch (IOException | ClassNotFoundException e) {
            throw new SQLException("No se pudo cargar la configuración JDBC.", e);
        }
    }

    // Alternativa explícita; el DAO usa try-with-resources para cerrar automáticamente.
    public static void cerrarConexion(Connection conexion) throws SQLException {
        if (conexion != null && !conexion.isClosed()) conexion.close();
    }
}
