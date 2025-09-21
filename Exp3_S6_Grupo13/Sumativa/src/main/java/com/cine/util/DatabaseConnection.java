package com.cine.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import javax.swing.JOptionPane;

/**
 * Clase Singleton para manejar la conexión a la base de datos MySQL
 */
public class DatabaseConnection {

    // Instancia única del Singleton
    private static DatabaseConnection instance;

    // Configuración de la base de datos
    private static final String DB_URL = "jdbc:mysql://localhost:3306/Cine_DB?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";
    private static final String DB_USERNAME = "user_app";
    private static final String DB_PASSWORD = "password_del_usuario";
    private static final String DB_DRIVER = "com.mysql.cj.jdbc.Driver";

    private boolean driverLoaded = false;

    private DatabaseConnection() {
       
    }

    public static synchronized DatabaseConnection getInstance() {
        if (instance == null) {
            instance = new DatabaseConnection();
        }
        return instance;
    }

    /**
     * Carga el driver JDBC de MySQL de forma lazy
     */
    private void loadDriver() throws ClassNotFoundException {
        if (!driverLoaded) {
            Class.forName(DB_DRIVER);
            driverLoaded = true;
        }
    }

    private Connection createConnection() throws SQLException {
        try {
            // Cargar el driver de forma lazy
            loadDriver();

            Connection connection = DriverManager.getConnection(DB_URL, DB_USERNAME, DB_PASSWORD);
            connection.setAutoCommit(false); // Para manejar transacciones manualmente
            return connection;
        } catch (ClassNotFoundException e) {
            throw new SQLException("Error al cargar el driver de MySQL: " + e.getMessage(), e);
        } catch (SQLException e) {
            System.err.println("Error al conectar con la base de datos: " + e.getMessage());
            throw e;
        }
    }


    private void closeConnectionInternal(Connection connection) {
        if (connection != null) {
            try {
                connection.close();
            } catch (SQLException e) {
                System.err.println("Error al cerrar la conexión: " + e.getMessage());
            }
        }
    }


    private void commitInternal(Connection connection) {
        if (connection != null) {
            try {
                connection.commit();
            } catch (SQLException e) {
                System.err.println("Error al hacer commit: " + e.getMessage());
            }
        }
    }

    /**
     * Realiza rollback en la transacción (método de instancia)
     * 
     * @param connection la conexión donde hacer rollback
     */
    private void rollbackInternal(Connection connection) {
        if (connection != null) {
            try {
                connection.rollback();
            } catch (SQLException e) {
                System.err.println("Error al hacer rollback: " + e.getMessage());
            }
        }
    }

    /**
     * Prueba la conexión a la base de datos (método de instancia)
     * 
     * @return true si la conexión es exitosa, false en caso contrario
     */
    private boolean testConnectionInternal() {
        try (Connection connection = createConnection()) {
            return connection != null && !connection.isClosed();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null,
                    "Error al conectar con la base de datos:\n" + e.getMessage(),
                    "Error de Conexión",
                    JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }

    /**
     * Obtiene la URL de la base de datos (método de instancia)
     * 
     * @return la URL de conexión
     */
    private String getUrlInternal() {
        return DB_URL;
    }

    /**
     * Obtiene el nombre de usuario de la base de datos (método de instancia)
     * 
     * @return el nombre de usuario
     */
    private String getUsernameInternal() {
        return DB_USERNAME;
    }

    // Métodos estáticos de conveniencia para mantener compatibilidad
    // con el código existente

    /**
     * Método estático de conveniencia para obtener una conexión
     */
    public static Connection getConnection() throws SQLException {
        return getInstance().createConnection();
    }

    /**
     * Método estático de conveniencia para cerrar conexión
     */
    public static void closeConnection(Connection connection) {
        getInstance().closeConnectionInternal(connection);
    }


    public static void commit(Connection connection) {
        getInstance().commitInternal(connection);
    }

 
    public static void rollback(Connection connection) {
        getInstance().rollbackInternal(connection);
    }

 
    public static boolean testConnection() {
        return getInstance().testConnectionInternal();
    }

    public static String getUrl() {
        return getInstance().getUrlInternal();
    }

    public static String getUsername() {
        return getInstance().getUsernameInternal();
    }
}