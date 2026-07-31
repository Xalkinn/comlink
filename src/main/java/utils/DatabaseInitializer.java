package utils;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

import dao.DatabaseManager;

public class DatabaseInitializer {

    public static void initialiser() {

        String sql = """
            CREATE TABLE IF NOT EXISTS omicron (
                id INT AUTO_INCREMENT PRIMARY KEY,
                joueur_id VARCHAR(100) NOT NULL,
                nom_joueur VARCHAR(100),
                personnage VARCHAR(100),
                type_capacite ENUM('LEADER','UNIQUE','SPECIALE','SPECIALE_1','SPECIALE_2'),
                actif BOOLEAN,
                date_maj DATETIME DEFAULT CURRENT_TIMESTAMP,
                UNIQUE KEY uk_omicron (joueur_id, personnage, type_capacite)
            );
            """;

        try (Connection con = DatabaseManager.getConnection();
             Statement stmt = con.createStatement()) {

            stmt.execute(sql);

            System.out.println("Table 'omicron' vérifiée.");

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}