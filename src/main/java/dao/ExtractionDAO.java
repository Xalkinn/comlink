package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class ExtractionDAO {


    /**
     * Création d'une nouvelle extraction
     * Retourne l'identifiant de l'extraction créée
     */
    public int startExtraction() throws SQLException {

        String sql = """
                INSERT INTO extraction (date_debut, statut, progression)
                VALUES (NOW(), 'EN_COURS', 0)
                """;
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(
                     sql,
                     PreparedStatement.RETURN_GENERATED_KEYS)) {
            stmt.executeUpdate();
            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }

        throw new SQLException("Impossible de créer l'extraction");
    }

    /**
     * Mise à jour de la progression
     */
    public void updateProgress(int extractionId, int progression) throws SQLException {

        String sql = """
                UPDATE extraction
                SET progression = ?
                WHERE id = ?
                """;
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, progression);
            stmt.setInt(2, extractionId);

            stmt.executeUpdate();
        }
    }
    /**
     * Fin d'une extraction
     */
    public void finishExtraction(int extractionId) throws SQLException {

        String sql = """
                UPDATE extraction
                SET date_fin = NOW(),
                    statut = 'TERMINE',
                    progression = 100
                WHERE id = ?
                """;
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, extractionId);
            stmt.executeUpdate();
        }
    }
    public void errorExtraction(int extractionId) throws SQLException {

        String sql = """
                UPDATE extraction
                SET statut='ERREUR'
                WHERE id=?
                """;

        try(Connection conn = DatabaseManager.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, extractionId);
            stmt.executeUpdate();
        }
    }
}