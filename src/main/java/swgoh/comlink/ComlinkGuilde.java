package swgoh.comlink;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

public class ComlinkGuilde {

    // Ally code de la guilde (ou d'un joueur de la guilde)
    private static final String ALLY_CODE_GUILDE = "599225682";

    public static void main(String[] args) throws Exception {
        HttpClient client = HttpClient.newHttpClient();
        ObjectMapper mapper = new ObjectMapper();

        // 1️⃣ Construire la requête vers Comlink
        String url = "http://localhost:3000/guild/" + ALLY_CODE_GUILDE;

        HttpRequest requete = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .GET()
                .build();

        // 2️⃣ Envoyer la requête
        HttpResponse<String> reponse = client.send(requete, HttpResponse.BodyHandlers.ofString());

        // 3️⃣ Parser le JSON
        JsonNode json = mapper.readTree(reponse.body());
        JsonNode membres = json.get("roster");

        // 4️⃣ Afficher les membres
        System.out.println("=== Membres de la guilde ===");
        System.out.println(reponse.body());
        for (JsonNode membre : membres) {
            System.out.println(
                membre.get("name").asText() +
                " - Niveau " + membre.get("level").asInt() +
                " - AllyCode: " + membre.get("allyCode").asText()
            );
        }
    }
}
