package com.salinas.demo.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionDB {
    private static final String URL = leer("TIENDA_DB_URL", "jdbc:oracle:thin:@localhost:1522/FREEPDB1");
    private static final String USER = leer("TIENDA_DB_USER", "system");
    private static final String PASSWORD = leer("TIENDA_DB_PASSWORD", "TuPassword123");

    private static String leer(String variable, String porDefecto) {
        String valor = System.getenv(variable);
        return (valor == null || valor.isBlank()) ? porDefecto : valor;
    }

    public static Connection obtenerConexion() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    public static void main(String[] args) {
        System.out.println("Java: " + System.getProperty("java.version"));
        System.out.println("URL: " + URL);
        try {
            Class.forName("oracle.jdbc.OracleDriver");
            System.out.println("Driver cargado OK");
        } catch (Throwable t) {
            System.out.println("Fallo al cargar el driver: " + t);
        }
        try (Connection conn = obtenerConexion()) {
            System.out.println("Conectado con éxito");
        } catch (SQLException ex) {
            System.out.println("Error al conectar: " + ex.getMessage());
        }
    }
}
