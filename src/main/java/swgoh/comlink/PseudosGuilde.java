package swgoh.comlink;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import org.json.JSONArray;
import org.json.JSONObject;

import dao.JoueurDAO;

public class PseudosGuilde {
    public static void main(String[] args) {
        String idGuilde = "PzZXMmXISCG8tP9Blinblw"; // iD de la guilde => Ici les baguettes enflamees
        String urlGuild = "http://localhost:3000/guild";
        String urlPlayer = "http://localhost:3000/player";

        try {
            HttpClient client = HttpClient.newHttpClient();
            JoueurDAO listeJoueur = new JoueurDAO();
            listeJoueur.resetJoueursGuilde();

            // Étape 1 : récupérer les membres de la guilde
            JSONObject payloadGuild = new JSONObject();
            payloadGuild.put("guildId", idGuilde);
            payloadGuild.put("includeRecentGuildActivityInfo", true);

            JSONObject bodyGuild = new JSONObject();
            bodyGuild.put("payload", payloadGuild);
            bodyGuild.put("payload", payloadGuild);

            HttpRequest requeteGuild = HttpRequest.newBuilder()
                    .uri(URI.create(urlGuild))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(bodyGuild.toString()))
                    .build();

            HttpResponse<String> reponseGuild = client.send(requeteGuild, HttpResponse.BodyHandlers.ofString());

            JSONObject jsonGuild = new JSONObject(reponseGuild.body());
            JSONArray membres = jsonGuild.getJSONObject("guild").getJSONArray("member");

            // Étape 2 : pour chaque playerId, récupérer le pseudo via /player
            System.out.println("Liste des pseudos de la guilde :");
            for (int i = 0; i < membres.length(); i++) {
                JSONObject membre = membres.getJSONObject(i);
                if (membre.has("playerId")) {
                    String playerId = membre.getString("playerId");

                    // Construire la requête /player
                    JSONObject payloadPlayer = new JSONObject();
                    payloadPlayer.put("playerId", playerId);

                    JSONObject bodyPlayer = new JSONObject();
                    bodyPlayer.put("payload", payloadPlayer);

                    HttpRequest requetePlayer = HttpRequest.newBuilder()
                            .uri(URI.create(urlPlayer))
                            .header("Content-Type", "application/json")
                            .POST(HttpRequest.BodyPublishers.ofString(bodyPlayer.toString()))
                            .build();

                    HttpResponse<String> reponsePlayer = client.send(requetePlayer, HttpResponse.BodyHandlers.ofString());
                    JSONObject jsonPlayer = new JSONObject(reponsePlayer.body());

                    // Extraire et afficher le pseudo
                    if (jsonPlayer.has("name")) {
                        String pseudo = jsonPlayer.getString("name");
                        String playerIdComlink = jsonPlayer.getString("playerId");
                        String allyCode = jsonPlayer.optString("allyCode", null);
                        String guildName = jsonPlayer.optString("guildName", null);
                        //System.out.println(membre.toString(2));
                        long pgPerso = Long.parseLong(membre.getString("characterGalacticPower"));
                        listeJoueur.insertJoueur(playerIdComlink, allyCode, pseudo, guildName, pgPerso);
                        
                        System.out.println("- " + pseudo + " (id: " + playerId + ") => PG : " + pgPerso);
                    }
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
