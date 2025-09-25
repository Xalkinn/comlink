package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class JoueurDAO {
    public void insertJoueur(String playerId, String allyCode, String nom, String guilde) throws SQLException {
        String sql = "INSERT INTO joueur (player_id, ally_code, nom, guilde) VALUES (?, ?, ?, ?) " +
                     "ON DUPLICATE KEY UPDATE ally_code = VALUES(ally_code), nom = VALUES(nom), guilde = VALUES(guilde)";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, playerId);
            stmt.setString(2, allyCode);
            stmt.setString(3, nom);
            stmt.setString(4, guilde);

            stmt.executeUpdate();
        }
    }
}
