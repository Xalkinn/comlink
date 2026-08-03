package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class PersonnageDAO {
	public void insertPersonnage(
			int extractionId,
			int joueurId, 
			String baseId, 
			String nom, 
			int niveau, 
			int gear, 
			int relic, 
			int stars, 
			int puissance) throws SQLException {
	    String sql = "INSERT INTO personnage (extraction_id, joueur_id, base_id, nom, niveau, gear, relic, stars, puissance) " +
	                 "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?) ";
	    try (Connection conn = DatabaseManager.getConnection();
	         PreparedStatement stmt = conn.prepareStatement(sql)) {

	        stmt.setInt(1, joueurId);
	        stmt.setString(2, baseId);
	        stmt.setString(3, nom);
	        stmt.setInt(4, niveau);
	        stmt.setInt(5, gear);
	        stmt.setInt(6, relic);
	        stmt.setInt(7, stars);
	        stmt.setInt(8, puissance);

	        stmt.executeUpdate();
	    }
	}


}
