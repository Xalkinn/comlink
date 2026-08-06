package swgoh.comlink;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import org.json.JSONArray;
import org.json.JSONObject;

public class JoueursGuilde {
    public static void main(String[] args) {
        String idGuilde = "PzZXMmXISCG8tP9Blinblw"; // Remplacer par l'ID de ta guilde
        String url = "http://localhost:3000/guild";

        try {
            // Construire le corps de la requête
            JSONObject payload = new JSONObject();
            payload.put("guildId", idGuilde);

            JSONObject corpsRequete = new JSONObject();
            corpsRequete.put("payload", payload);

            // Créer la requête POST
            HttpRequest requete = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(corpsRequete.toString()))
                    .build();

            // Envoyer la requête
            HttpClient client = HttpClient.newHttpClient();
            HttpResponse<String> reponse = client.send(requete, HttpResponse.BodyHandlers.ofString());

            // Afficher la réponse brute pour vérifier
            System.out.println("Réponse brute du serveur :");
            System.out.println(reponse.body());

            // Parser la réponse JSON
            JSONObject jsonReponse = new JSONObject(reponse.body());
            JSONObject guilde = jsonReponse.getJSONObject("guild");
            JSONArray membres = guilde.getJSONArray("member");

            // Extraire et afficher les playerId
            System.out.println("\nListe des playerId de la guilde :");
            for (int i = 0; i < membres.length(); i++) {
                JSONObject membre = membres.getJSONObject(i);
                if (membre.has("playerId")) {
                	String playerId = membre.getString("playerId");
                	long characterGp = membre.getLong("characterGalacticPower");
                	System.out.println(playerId + " -> " + characterGp);
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
