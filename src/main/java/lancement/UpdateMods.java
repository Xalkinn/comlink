package lancement;


import utils.ComlinkConfig;
import dao.DatabaseManager;
import org.json.JSONObject;
import swgoh.comlink.ModsImporter;
import utils.HttpUtils;
import utils.ProgressionJoueur;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;


public class UpdateMods {


    public static void main(String[] args) {

        lancerMiseAJour(null);

    }


    public static void lancerMiseAJour(ProgressionJoueur listener) {


        try {
            try (
                Connection conn = DatabaseManager.getConnection();
                Statement stmt = conn.createStatement()) {
            	
	            	ResultSet rs = stmt.executeQuery(
	                    "SELECT id, player_id FROM joueur WHERE dans_guilde = 1 ORDER BY id");
	                List<Integer> joueursId = new ArrayList<>();
	                List<String> playersId = new ArrayList<>();
	                while(rs.next()) {
	                    joueursId.add(rs.getInt("id"));
	                    playersId.add(rs.getString("player_id"));
	                }
	                int total = joueursId.size();
	                int compteur = 0;
	                for(int i = 0; i < total; i++) {
	                	
	                    int joueurId = joueursId.get(i);
	                    String playerId = playersId.get(i);
	
	                    if(listener != null){
	                        listener.miseAJour("Import mods joueur : " + joueurId,compteur,total);
	                    }
	
	                    System.out.println();
	                    System.out.println("####################################");
	                    System.out.println("Import joueur : " + joueurId);
	                    System.out.println("####################################");
	
	                    JSONObject payloadPlayer = new JSONObject();
	                    payloadPlayer.put("playerId",playerId);
	
	                    JSONObject bodyPlayer = new JSONObject();
	                    bodyPlayer.put("payload",payloadPlayer);
	                    
	                    String urlPlayer = ComlinkConfig.endpoint("/player");
	
	                    JSONObject jsonPlayer = HttpUtils.callComlink(urlPlayer,bodyPlayer);
	                    
	                    ModsImporter.insertMods(jsonPlayer,joueurId,conn);
	                    compteur++;
	                    if(listener != null){
	                        listener.miseAJour("Mods importés joueur : " + joueurId,compteur,total);
	                    }
	                }
	                if(listener != null){
	                    listener.miseAJour("Import terminé",total,total);
	                }
	                System.out.println();
	                System.out.println("Import terminé pour " + compteur + " joueurs.");
	            }
        	} catch (Exception e) {
        		e.printStackTrace();
        }
    }
}