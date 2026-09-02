package lancement;


import utils.ComlinkConfig;
import dao.DatabaseManager;
import dao.ExtractionDAO;
import swgoh.comlink.RosterImporter;
import utils.HttpUtils;

import org.json.JSONObject;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class UpdateAllRosters {
	
	public static void lancer() throws Exception {

	    ExtractionDAO extractionDAO = new ExtractionDAO();

	    int extractionIdProcess = extractionDAO.startExtraction();

	    System.out.println(
	        "🚀 Extraction roster démarrée : "
	        + extractionIdProcess
	    );

	    try {
            // Création de l'extraction
            int extractionId = extractionDAO.startExtraction();
            System.out.println("🚀 Extraction démarrée : " + extractionId);
            List<Integer> joueursId = new ArrayList<>();
            List<String> playersId = new ArrayList<>();
            // Récupération des joueurs
            try (Connection conn = DatabaseManager.getConnection();
                 Statement stmt = conn.createStatement()) {
                ResultSet rs = stmt.executeQuery(
                        "SELECT id, player_id FROM joueur ORDER BY id"
                );
                while (rs.next()) {

                    joueursId.add(rs.getInt("id"));
                    playersId.add(rs.getString("player_id"));
                }
            }
            System.out.println("Nombre de joueurs à traiter : " + joueursId.size());
            // Traitement des rosters
            for (int i = 0; i < joueursId.size(); i++) {
                int joueurId = joueursId.get(i);
                String playerId = playersId.get(i);
                System.out.println(
                    "Traitement joueur " + (i + 1) +
                    "/" + joueursId.size() +
                    " : " + playerId
                );
                // Préparation appel Comlink
                JSONObject payloadPlayer = new JSONObject();
                payloadPlayer.put("playerId", playerId);

                JSONObject bodyPlayer = new JSONObject();
                bodyPlayer.put("payload", payloadPlayer);

                String urlPlayer = ComlinkConfig.endpoint("/player");

                JSONObject jsonPlayer =
                        HttpUtils.callComlink(urlPlayer, bodyPlayer);
                // Insertion roster avec l'extraction associée
                System.out.println(
                	    "Roster reçu pour " + playerId +
                	    " : " +
                	    jsonPlayer.has("rosterUnit")
                	);
                RosterImporter.insertRoster(
                        jsonPlayer,
                        joueurId,
                        extractionId
                );
            }
            // Fin extraction
            extractionDAO.finishExtraction(extractionId);
            System.out.println("✅ Extraction terminée");
        } catch (Exception e) {
            e.printStackTrace();
        }

	    extractionDAO.finishExtraction(extractionIdProcess);
	}

    public static void main(String[] args) {
    	try {
            lancer();

        } catch(Exception e) {
            e.printStackTrace();
        }
        
    }
}