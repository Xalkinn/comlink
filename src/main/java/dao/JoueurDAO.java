package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;

public class JoueurDAO {
    public void insertJoueur(String playerId, String allyCode, String nom, String guilde, long pg_perso) throws SQLException {
        String sql = "INSERT INTO joueur (player_id, ally_code, nom, guilde, pg_perso, dans_guilde, date_maj) VALUES (?, ?, ?, ?, ?, TRUE, ?) " +
                     "ON DUPLICATE KEY UPDATE ally_code = VALUES(ally_code), nom = VALUES(nom), guilde = VALUES(guilde), pg_perso = VALUES(pg_perso), dans_guilde = TRUE, date_maj = CURRENT_TIMESTAMP";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, playerId);
            stmt.setString(2, allyCode);
            stmt.setString(3, nom);
            stmt.setString(4, guilde);
            stmt.setLong(5, pg_perso);
            stmt.setTimestamp(6, Timestamp.valueOf(LocalDateTime.now()));
            stmt.executeUpdate();
        }
    }
    public void resetJoueursGuilde() throws SQLException {

        String sql = """
            UPDATE joueur
            SET dans_guilde = FALSE
            """;

        try (
            Connection conn = DatabaseManager.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql)
        ) {
            stmt.executeUpdate();
        }
    }
}
