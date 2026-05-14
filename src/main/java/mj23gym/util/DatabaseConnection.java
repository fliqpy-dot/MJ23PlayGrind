package mj23gym.util;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Properties;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

/**
 * Database Connection Utility for MySQL 8.x
 * Uses HikariCP for efficient connection pooling
 */
public class DatabaseConnection {
    
    private static HikariDataSource dataSource;

    private static String DB_HOST = "localhost";
    private static int DB_PORT = 3306;
    private static String DB_NAME = "mj23gym";
    private static String DB_USER = "root";
    private static String DB_PASSWORD = ""; // Change to your MySQL password

    private static final String CONFIG_RESOURCE = "/db.properties";
    private static final String ENV_PREFIX = "MJ23_GYM_DB_";

    /**
     * Initialize the database connection pool
     * Call this once at application startup
     */
    public static void initialize() {
        try {
            if (dataSource != null && !dataSource.isClosed()) {
                return;
            }

            loadConfig();

            HikariConfig config = new HikariConfig();
            config.setDriverClassName("com.mysql.cj.jdbc.Driver");
            config.setJdbcUrl(String.format(
                "jdbc:mysql://%s:%d/%s?allowPublicKeyRetrieval=true&useSSL=false&serverTimezone=UTC",
                DB_HOST, DB_PORT, DB_NAME
            ));
            config.setUsername(DB_USER);
            config.setPassword(DB_PASSWORD);
            config.setMaximumPoolSize(10);
            config.setMinimumIdle(2);
            config.setConnectionTimeout(30000);
            config.setIdleTimeout(600000);
            config.setMaxLifetime(1800000);
            config.setAutoCommit(true);
            config.setInitializationFailTimeout(5000);

            dataSource = new HikariDataSource(config);
            System.out.println("[DB] Connection pool initialized successfully!");
        } catch (Exception e) {
            System.err.println("[DB ERROR] Failed to initialize database connection pool: " + e.getMessage());
            dataSource = null;
        }
    }
    
    private static void loadConfig() {
        Properties props = new Properties();
        try (InputStream in = DatabaseConnection.class.getResourceAsStream(CONFIG_RESOURCE)) {
            if (in != null) {
                props.load(in);
            }
        } catch (IOException e) {
            System.err.println("[DB] Could not read config " + CONFIG_RESOURCE + ": " + e.getMessage());
        }

        DB_HOST = getProperty("db.host", "HOST", DB_HOST, props);
        DB_PORT = getIntProperty("db.port", "PORT", DB_PORT, props);
        DB_NAME = getProperty("db.name", "NAME", DB_NAME, props);
        DB_USER = getProperty("db.user", "USER", DB_USER, props);
        DB_PASSWORD = getProperty("db.password", "PASSWORD", DB_PASSWORD, props);
    }

    private static String getProperty(String key, String envSuffix, String defaultValue, Properties props) {
        String value = System.getProperty(key);
        if (value == null || value.isBlank()) {
            value = System.getenv(ENV_PREFIX + envSuffix);
        }
        if (value == null || value.isBlank()) {
            value = props.getProperty(key);
        }
        return value != null && !value.isBlank() ? value : defaultValue;
    }

    private static int getIntProperty(String key, String envSuffix, int defaultValue, Properties props) {
        String value = getProperty(key, envSuffix, String.valueOf(defaultValue), props);
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException ex) {
            return defaultValue;
        }
    }

    /**
     * Get a connection from the pool
     * @return A connection from the HikariCP pool
     * @throws SQLException if connection cannot be obtained
     */
    public static Connection getConnection() throws SQLException {
        if (dataSource == null) {
            initialize();
        }
        if (dataSource == null) {
            throw new SQLException("Database connection pool is not available.");
        }
        return dataSource.getConnection();
    }
    
    /**
     * Close a connection (returns it to the pool)
     * @param connection The connection to close
     */
    public static void closeConnection(Connection connection) {
        if (connection != null) {
            try {
                connection.close();
            } catch (SQLException e) {
                System.err.println("[DB ERROR] Error closing connection: " + e.getMessage());
            }
        }
    }
    
    /**
     * Shutdown the connection pool
     * Call this at application shutdown
     */
    public static void shutdown() {
        if (dataSource != null && !dataSource.isClosed()) {
            dataSource.close();
            System.out.println("[DB] Connection pool closed!");
        }
    }
    
    /**
     * Check if database is connected
     * @return true if connection is available, false otherwise
     */
    public static boolean isConnected() {
        try (Connection conn = getConnection()) {
            return conn != null && !conn.isClosed();
        } catch (SQLException e) {
            System.err.println("[DB ERROR] Connection check failed: " + e.getMessage());
            return false;
        }
    }

    /**
     * Check if the configured database can be reached.
     * @return true if the database connection is available and responding
     */
    public static boolean testConnection() {
        return isConnected();
    }

    public static String getConnectionInfo() {
        if (dataSource == null) {
            loadConfig();
        }
        return String.format("%s@%s:%d/%s", DB_USER, DB_HOST, DB_PORT, DB_NAME);
    }
    
    /**
     * Update database credentials
     * @param host Database host
     * @param port Database port
     * @param database Database name
     * @param username Database username
     * @param password Database password
     */
    public static void updateCredentials(String host, int port, String database, String username, String password) {
        shutdown();
        DB_HOST = host != null && !host.isBlank() ? host : DB_HOST;
        DB_PORT = port > 0 ? port : DB_PORT;
        DB_NAME = database != null && !database.isBlank() ? database : DB_NAME;
        DB_USER = username != null && !username.isBlank() ? username : DB_USER;
        DB_PASSWORD = password != null ? password : DB_PASSWORD;
        System.out.println("[DB] Credentials updated. Reinitializing connection pool...");
        initialize();
    }

    public static void main(String[] args) {
        initialize();

        try (Connection connection = getConnection()) {
            String databaseName = connection.getCatalog();
            String databaseProduct = connection.getMetaData().getDatabaseProductName();
            String databaseVersion = connection.getMetaData().getDatabaseProductVersion();
            System.out.println("[DB] Connected to " + databaseProduct + " " + databaseVersion);
            System.out.println("[DB] Active database: " + databaseName);
            System.out.println("[DB] Connection info: " + getConnectionInfo());
        } catch (SQLException e) {
            System.err.println("[DB ERROR] Connection test failed: " + e.getMessage());
            System.exit(1);
        } finally {
            shutdown();
        }
    }
}
