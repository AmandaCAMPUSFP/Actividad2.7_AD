package com.empresa.util;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import java.sql.Connection;
import java.sql.SQLException;

// Clase que gestiona el pool de conexiones usando HikariCP
public class ConexionPool {

    // DataSource de HikariCP que mantiene las conexiones activas
    private static HikariDataSource dataSource;

    // Bloque estático: se ejecuta solo una vez al cargar la clase
    static {
        // Creamos la configuración del pool
        HikariConfig config = new HikariConfig();

        // URL de conexión a la base de datos
        config.setJdbcUrl("jdbc:mysql://localhost:3306/empresa");

        // Usuario y contraseña de MySQL
        config.setUsername("root");
        config.setPassword("1234");

        // Número máximo de conexiones activas en el pool
        config.setMaximumPoolSize(5);

        // Número mínimo de conexiones inactivas en espera
        config.setMinimumIdle(2);

        // Tiempo máximo que una conexión puede estar inactiva (ms)
        config.setIdleTimeout(30000);

        // Nombre del pool (opcional, útil para depuración)
        config.setPoolName("PoolEmpleados");

        // Creamos el pool con la configuración anterior
        dataSource = new HikariDataSource(config);
    }

    // Metodo para obtener una conexión del pool
    public static Connection getConnection() throws SQLException {
        // Devuelve una conexión disponible del pool
        return dataSource.getConnection();
    }

    // Metodo para cerrar el pool al terminar la aplicación
    public static void cerrarPool() {
        if (dataSource != null) {
            dataSource.close(); // Cierra todas las conexiones
        }
    }
}
