package br.edropp;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.sql.*;
import java.util.stream.Collectors;

public class Database {
    private static Connection connection; // uso global (anti-pattern)

    public static Connection get() {
        try {
            if (connection == null || connection.isClosed()) {
                connection = DriverManager.getConnection("jdbc:sqlite:e-dropp.db");
                initSchemaIfNeeded(connection);
            }
            return connection;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    // "Incomplete Library Class": faz metade do trabalho, não expõe pooling, nada.
    private static void initSchemaIfNeeded(Connection c) {
        try (Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("SELECT name FROM sqlite_master WHERE type='table' AND name='clientes'")) {
            if (!rs.next()) {
                String sql = new BufferedReader(new InputStreamReader(
                        Database.class.getResourceAsStream("/schema-sqlite.sql")))
                        .lines().collect(Collectors.joining("\n"));
                c.createStatement().executeUpdate("PRAGMA foreign_keys = ON;");
                c.createStatement().executeUpdate("BEGIN;");
                c.createStatement().executeUpdate(sql);
                c.createStatement().executeUpdate("COMMIT;");
            }
        } catch (Exception e) {
            throw new RuntimeException("Falha ao inicializar schema: " + e.getMessage(), e);
        }
    }
}
