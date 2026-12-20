package university.management.system;

import university.management.system.db.AppConfig;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * JDBC connection helper configured via config/db.properties (or UMS_DB_* env variables).
 * Used when db.mode=mysql.
 */
public class Conn implements AutoCloseable {
    public Connection connection;
    public Statement statement;

    public Conn() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException(
                    "MySQL JDBC driver not found. Add mysql-connector-j JAR to the classpath or set db.mode=local in config/db.properties.",
                    e
            );
        }
        connection = DriverManager.getConnection(
                AppConfig.getJdbcUrl(),
                AppConfig.getDbUser(),
                AppConfig.getDbPassword()
        );
        statement = connection.createStatement();
    }

    public static Connection openConnection() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException(
                    "MySQL JDBC driver not found. Add mysql-connector-j JAR to the classpath or set db.mode=local in config/db.properties.",
                    e
            );
        }
        return DriverManager.getConnection(
                AppConfig.getJdbcUrl(),
                AppConfig.getDbUser(),
                AppConfig.getDbPassword()
        );
    }

    @Override
    public void close() {
        if (statement != null) {
            try {
                statement.close();
            } catch (SQLException ignored) {
            }
        }
        if (connection != null) {
            try {
                connection.close();
            } catch (SQLException ignored) {
            }
        }
    }
}
