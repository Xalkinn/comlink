package lancement;

import dao.DatabaseManager;
import org.json.JSONObject;
import swgoh.comlink.ModsImporter;
import utils.HttpUtils;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

public class UpdateMods {

    public static void main(String[] args) {

        try {

            try (
                Connection conn = DatabaseManager.getConnection();
                Statement stmt = conn.createStatement()) {
	                ResultSet rs = stmt.executeQuery("SELECT id, player_id FROM joueur ORDER BY id");
	                int compteur = 0;
	                while (rs.next()) {
	                    int joueurId = rs.getInt("id");
	                    String playerId = rs.getString("player_id");
	                    System.out.println();
	                    System.out.println("####################################");
	                    System.out.println("Import joueur : " + joueurId);
	                    System.out.println("####################################");
	                    JSONObject payloadPlayer = new JSONObject();
	                    payloadPlayer.put("playerId",playerId);
	                    JSONObject bodyPlayer = new JSONObject();
	                    bodyPlayer.put("payload",payloadPlayer);
	                    String urlPlayer = "http://localhost:3000/player";
	                    JSONObject jsonPlayer = HttpUtils.callComlink(urlPlayer,bodyPlayer);
	                    ModsImporter.insertMods(jsonPlayer,joueurId,conn);
	                    compteur++;
	                }
	                System.out.println();
	                System.out.println(
	                    "Import terminé pour "
	                    + compteur
	                    + " joueurs."
	                );
	            }
	        } catch (Exception e) {
	        	e.printStackTrace();
        }
    }
}