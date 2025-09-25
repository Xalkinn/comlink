package lancement;

import dao.DatabaseManager;
import swgoh.comlink.RosterImporter;
import utils.HttpUtils;

import org.json.JSONObject;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

public class UpdateAllRosters {

    public static void main(String[] args) {
        try (Connection conn = DatabaseManager.getConnection();
             Statement stmt = conn.createStatement()) {

            ResultSet rs = stmt.executeQuery("SELECT id, player_id FROM joueur");

            while (rs.next()) {
                int joueurId = rs.getInt("id");
                String playerId = rs.getString("player_id");

                // Appel API Comlink pour ce player
                JSONObject payloadPlayer = new JSONObject();
                payloadPlayer.put("playerId", playerId);

                JSONObject bodyPlayer = new JSONObject();
                bodyPlayer.put("payload", payloadPlayer);

                // faire ton appel HTTP comme tu l'as déjà codé
                String urlPlayer = "http://localhost:3000/player";
                JSONObject jsonPlayer = HttpUtils.callComlink(urlPlayer, bodyPlayer);

                // Mettre à jour le roster
                RosterImporter.insertRoster(jsonPlayer, joueurId);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
