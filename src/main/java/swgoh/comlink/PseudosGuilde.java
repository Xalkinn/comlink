package swgoh.comlink;


import utils.ComlinkConfig;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import org.json.JSONArray;
import org.json.JSONObject;

import dao.JoueurDAO;
import utils.ProgressionJoueur;

public class PseudosGuilde {

    public static void main(String[] args) throws Exception {
        lancerSynchronisation(null);
    }

    public static void lancerSynchronisation(ProgressionJoueur listener) throws Exception {

        String idGuilde = ComlinkConfig.getGuildId();
        String urlGuild = ComlinkConfig.endpoint("/guild");
        String urlPlayer = ComlinkConfig.endpoint("/player");
        HttpClient client = HttpClient.newHttpClient();
        JoueurDAO listeJoueur = new JoueurDAO();
        listeJoueur.resetJoueursGuilde();
        // ==========================
        // Récupération guilde
        // ==========================
        JSONObject payloadGuild = new JSONObject();
        payloadGuild.put("guildId", idGuilde);
        payloadGuild.put("includeRecentGuildActivityInfo",true);
        JSONObject bodyGuild = new JSONObject();
        bodyGuild.put("payload", payloadGuild);

        HttpRequest requeteGuild = HttpRequest.newBuilder()
        		.uri(URI.create(urlGuild))
        		.header("Content-Type","application/json")
                .POST(HttpRequest.BodyPublishers.ofString(bodyGuild.toString()))
                .build();

        HttpResponse<String> reponseGuild = client.send(requeteGuild,HttpResponse.BodyHandlers.ofString());
        JSONObject jsonGuild = new JSONObject(reponseGuild.body());
        JSONArray membres = jsonGuild.getJSONObject("guild").getJSONArray("member");

        int totalJoueurs = membres.length();
        int courant = 0;

        if(listener != null) {
            listener.miseAJour("Récupération des membres",0,totalJoueurs);
        }
        System.out.println("Liste des pseudos de la guilde :");
        // ==========================
        // Récupération joueurs
        // ==========================
        for(int i = 0; i < membres.length(); i++) {
            JSONObject membre = membres.getJSONObject(i);
            if(membre.has("playerId")) {
                String playerId = membre.getString("playerId");
                JSONObject payloadPlayer = new JSONObject();
                payloadPlayer.put("playerId",playerId);
                JSONObject bodyPlayer =  new JSONObject();
                bodyPlayer.put("payload",payloadPlayer);

                HttpRequest requetePlayer = HttpRequest.newBuilder()
                        .uri(URI.create(urlPlayer))
                        .header("Content-Type","application/json")
                        .POST(HttpRequest.BodyPublishers.ofString(bodyPlayer.toString()))
                        .build();

                HttpResponse<String> reponsePlayer = client.send(requetePlayer,HttpResponse.BodyHandlers.ofString());
                JSONObject jsonPlayer = new JSONObject(reponsePlayer.body());
                if(jsonPlayer.has("name")) {

                    String pseudo = jsonPlayer.getString("name");
                    String playerIdComlink = jsonPlayer.getString("playerId");
                    String allyCode = jsonPlayer.optString("allyCode",null);
                    String guildName = jsonPlayer.optString("guildName",null);
                    long pgPerso = Long.parseLong(membre.getString("characterGalacticPower"));
                    
                    listeJoueur.insertJoueur(playerIdComlink,allyCode,pseudo,guildName,pgPerso);
                    courant++;

                    if(listener != null) {
                        listener.miseAJour("Synchronisation joueur : " + pseudo,courant,totalJoueurs);
                    }
                    System.out.println( "- " + pseudo + " (id: " + playerId + ") => PG : " + pgPerso);
                }
            }
        }
        if(listener != null) {
            listener.miseAJour("Synchronisation terminée",totalJoueurs,totalJoueurs);
        }
    }
}