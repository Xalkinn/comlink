package utils;


import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import org.json.JSONObject;

public class HttpUtils {

    private static final HttpClient client = HttpClient.newHttpClient();

    /**
     * Appelle l’API Comlink et retourne la réponse JSON
     *
     * @param url    endpoint (ex: ComlinkConfig.endpoint("/player"))
     * @param body   payload JSON
     * @return JSONObject réponse de Comlink
     */
    public static JSONObject callComlink(String url, JSONObject body) throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body.toString()))
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        return new JSONObject(response.body());
    }
}
