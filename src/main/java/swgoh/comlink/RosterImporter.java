package swgoh.comlink;

import dao.DatabaseManager;
import org.json.JSONArray;
import org.json.JSONObject;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class RosterImporter {

    public static void insertRoster(JSONObject jsonPlayer, int joueurId, int extractionId) throws SQLException {
        try (Connection conn = DatabaseManager.getConnection()) {
        	System.out.println("BDD utilisée : " + conn.getCatalog());
        	// Permet de gérer la transaction manuellement pour éviter les insertions partielles en cas d'erreur
        	conn.setAutoCommit(false);
        	
            JSONArray roster = jsonPlayer.getJSONArray("rosterUnit");
            System.out.println(
            	    "Nombre de personnages trouvés : " + roster.length()
            	);

            String sql = "INSERT INTO personnage (extraction_id, joueur_id, nom, base_id, etoiles, niveau, gear, relic) " +
                         "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
	            for (int i = 0; i < roster.length(); i++) {
	                JSONObject perso = roster.getJSONObject(i);
	
	                // Extraire les champs
	                String definitionId = perso.getString("definitionId");
	                String nom = definitionId.split(":")[0]; // ex: "DISGUISEDCLONETROOPER"
	                String baseId = definitionId;
	                int etoiles = perso.getInt("currentRarity");
	                int niveau = perso.getInt("currentLevel");  // ⚠️ c'est bien le level
	                int gear = perso.getInt("currentTier");
	
	                int relic = 0;
	                if (gear == 13 && perso.has("relic") && !perso.isNull("relic")) {
	                    relic = perso.getJSONObject("relic").getInt("currentTier") - 2;
	                    if (relic < 0) relic = 0; // sécurité pour ne pas avoir de valeur négative
	                }
	
	                // Préparer l'insert
	                ps.setInt(1, extractionId);
	                ps.setInt(2, joueurId);
	                ps.setString(3, nom); 
	                ps.setString(4, baseId);
	                ps.setInt(5, etoiles);
	                ps.setInt(6, niveau);
	                ps.setInt(7, gear);
	                ps.setInt(8, relic);
	                //System.out.println(
	                //	    "Ajout batch personnage : " + nom
	                //	);
	                // on ajoute au batch pour plus d'efficacité
	                ps.addBatch(); 
	            }
	
	            int[] result = ps.executeBatch();
	            // Valider la transaction après l'exécution du batch
	            conn.commit(); 
	         
	            System.out.println(
	                "✅ Joueur " + joueurId +
	                " : " + result.length +
	                " personnages insérés"
	            );
	            //ps.close();
	        } catch (Exception e) {
	        	try {
	                conn.rollback();
	            } catch (SQLException rollbackException) {
	                rollbackException.printStackTrace();
	            }

	            throw new SQLException(
	                "Erreur insertion roster joueur " + joueurId,
	                e
	            );
	        }
        }
    }
}
