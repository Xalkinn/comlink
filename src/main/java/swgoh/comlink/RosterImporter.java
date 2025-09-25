package swgoh.comlink;

import dao.DatabaseManager;
import org.json.JSONArray;
import org.json.JSONObject;

import java.sql.Connection;
import java.sql.PreparedStatement;

public class RosterImporter {

    public static void insertRoster(JSONObject jsonPlayer, int joueurId) {
        try (Connection conn = DatabaseManager.getConnection()) {

            JSONArray roster = jsonPlayer.getJSONArray("rosterUnit");

            String sql = "INSERT INTO personnage (joueur_id, nom, base_id, etoiles, niveau, gear, relic) " +
                         "VALUES (?, ?, ?, ?, ?, ?, ?)";

            PreparedStatement ps = conn.prepareStatement(sql);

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
                ps.setInt(1, joueurId);
                ps.setString(2, baseId);
                ps.setString(3, nom); 
                ps.setInt(4, etoiles);
                ps.setInt(5, niveau);
                ps.setInt(6, gear);
                ps.setInt(7, relic);

                ps.addBatch(); // on ajoute au batch pour plus d'efficacité
            }

            ps.executeBatch();
            ps.close();

            System.out.println("✅ Roster inséré pour le joueur id=" + joueurId);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
