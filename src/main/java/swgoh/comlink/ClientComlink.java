package swgoh.comlink;


import utils.ComlinkConfig;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

public class ClientComlink {

    private final String urlBase;

    public ClientComlink(String urlBase) {
        this.urlBase = urlBase;
    }

    /**
     * Récupère et affiche les membres d'une guilde
     * @param idGuilde identifiant de la guilde
     */
    public void afficherMembresGuilde(String idGuilde) {
        try {
            String urlApi = urlBase + "/guild/" + idGuilde;
            URL url = new URL(urlApi);
            HttpURLConnection connexion = (HttpURLConnection) url.openConnection();
            connexion.setRequestMethod("GET");
            connexion.setRequestProperty("Accept", "application/json");

            if (connexion.getResponseCode() != 200) {
                throw new RuntimeException("Erreur HTTP : " + connexion.getResponseCode());
            }

            BufferedReader lecteur = new BufferedReader(new InputStreamReader(connexion.getInputStream()));
            StringBuilder reponse = new StringBuilder();
            String ligne;
            while ((ligne = lecteur.readLine()) != null) {
                reponse.append(ligne);
            }
            connexion.disconnect();

            // Parser le JSON
            JsonObject guildeJson = JsonParser.parseString(reponse.toString()).getAsJsonObject();
            JsonArray membres = guildeJson.getAsJsonArray("members");

            System.out.println("Membres de la guilde : " + guildeJson.get("name").getAsString());
            System.out.println("-------------------------------------");

            for (JsonElement membreElem : membres) {
                JsonObject membre = membreElem.getAsJsonObject();
                String nom = membre.get("name").getAsString();
                String codeAllie = membre.get("allyCode").getAsString();
                System.out.println(nom + " -> " + codeAllie);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        String urlComlink = ComlinkConfig.getBaseUrl(); // adresse de ton serveur Comlink local
        String idGuilde = ComlinkConfig.getGuildId();

        ClientComlink client = new ClientComlink(urlComlink);
        client.afficherMembresGuilde(idGuilde);
    }
}
