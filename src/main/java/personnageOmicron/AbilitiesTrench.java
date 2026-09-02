package personnageOmicron;


import utils.ComlinkConfig;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import org.json.JSONArray;
import org.json.JSONObject;

import dao.OmicronDAO;
import dao.OmicronDAOImpl;
import swgoh.comlink.Omicron;

public class AbilitiesTrench {
	public static void main(String[] args) {
        String idGuilde = ComlinkConfig.getGuildId();
        String urlGuild = ComlinkConfig.endpoint("/guild");
        String urlPlayer = ComlinkConfig.endpoint("/player");

        try {
            HttpClient client = HttpClient.newHttpClient();

            // ---- Étape 1 : récupérer les membres de la guilde ----
            JSONObject payloadGuild = new JSONObject().put("guildId", idGuilde);
            JSONObject bodyGuild = new JSONObject().put("payload", payloadGuild);

            HttpRequest requeteGuild = HttpRequest.newBuilder()
                    .uri(URI.create(urlGuild))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(bodyGuild.toString()))
                    .build();

            HttpResponse<String> reponseGuild = client.send(requeteGuild, HttpResponse.BodyHandlers.ofString());
            JSONObject jsonGuild = new JSONObject(reponseGuild.body());

            JSONArray membres;
            if (jsonGuild.has("guild")) {
                membres = jsonGuild.getJSONObject("guild").getJSONArray("member");
            } else if (jsonGuild.has("member")) {
                membres = jsonGuild.getJSONArray("member");
            } else {
                System.err.println("Impossible de trouver 'guild' ou 'member'");
                return;
            }

            // ---- Étape 2 : exécution en parallèle ----
            ExecutorService pool = Executors.newFixedThreadPool(10); // 10 threads en parallèle
            for (int i = 0; i < membres.length(); i++) {
                JSONObject membre = membres.getJSONObject(i);
                if (!membre.has("playerId")) continue;

                String playerId = membre.getString("playerId");

                pool.submit(() -> {
                    try {
                        // Requête /player
                        JSONObject payloadPlayer = new JSONObject().put("playerId", playerId);
                        JSONObject bodyPlayer = new JSONObject().put("payload", payloadPlayer);

                        HttpRequest requetePlayer = HttpRequest.newBuilder()
                                .uri(URI.create(urlPlayer))
                                .header("Content-Type", "application/json")
                                .POST(HttpRequest.BodyPublishers.ofString(bodyPlayer.toString()))
                                .build();

                        HttpResponse<String> reponsePlayer = client.send(requetePlayer, HttpResponse.BodyHandlers.ofString());
                        JSONObject jsonPlayer = new JSONObject(reponsePlayer.body());

                        String pseudo = jsonPlayer.optString("name", "(inconnu)");
                        JSONArray roster = jsonPlayer.optJSONArray("rosterUnit");
                        if (roster == null) return;

                        for (int j = 0; j < roster.length(); j++) {
                            JSONObject unit = roster.getJSONObject(j);
                            String definitionId = unit.optString("definitionId", "");
                            if (definitionId.contains("TRENCH")) {
                                JSONArray skills = unit.optJSONArray("skill");
                                if (skills == null) return;

                                boolean leaderTier6 = false;
                                boolean uniqueTier6 = false;
                                boolean basiqueuniqueTier6 = false;

                                for (int k = 0; k < skills.length(); k++) {
                                    JSONObject skill = skills.getJSONObject(k);
                                    String skillId = skill.optString("id");
                                    int tier = skill.optInt("tier", -1);

                                    if (skillId.equals("leaderskill_TRENCH")) {
                                        leaderTier6 = (tier == 6);
                                        OmicronDAO dao = new OmicronDAOImpl();
                                        String typeCapacite = "LEADER";                	
                                        Omicron resultat = new Omicron(
                                        		playerId,
                                        		pseudo,
                                        		definitionId.split(":")[0],
                                        		typeCapacite,
                                        		tier == 6);
                                        dao.insert(resultat);
                                    } else if (skillId.equals("uniqueskill_TRENCH01")) {
                                    	OmicronDAO dao = new OmicronDAOImpl();
                                        String typeCapacite = "UNIQUE";
                                        Omicron resultat = new Omicron(
                                        		playerId,
                                        		pseudo,
                                        		definitionId.split(":")[0],
                                        		typeCapacite,
                                        		tier == 6);
                                        dao.insert(resultat);
                                    	uniqueTier6 = (tier == 6);
                                    } else if (skillId.equals("basicskill_TRENCH")) {
                                    	OmicronDAO dao = new OmicronDAOImpl();
                                        String typeCapacite = "BASIQUE";
                                        Omicron resultat = new Omicron(
                                        		playerId,
                                        		pseudo,
                                        		definitionId.split(":")[0],
                                        		typeCapacite,
                                        		tier == 6);
                                        dao.insert(resultat);
                                    	basiqueuniqueTier6 = (tier == 6);
                                    }
                                    // ---- Filtrer uniquement different de 6 ----
                                    if (skillId.equals("basicskill_TRENCH") && tier != 6) {
                                    	System.out.println(pseudo + " n'a pas l'omicron sur la basique");
                                    }
                                    if (skillId.equals("leaderskill_TRENCH") && tier != 6) {
                                        System.out.println(pseudo + " n'a pas l'omicron sur le lead");
                                    }
                                    if (skillId.equals("uniqueskill_TRENCH01") && tier != 6) {
                                        System.out.println(pseudo + " n'a pas l'omicron sur l'unique");
                                    }
                                }
                                System.out.println();

                                // Affichage des résultats
//                                System.out.println("Leader : " + leaderTier6 + "❌");
//                                System.out.println("Unique : " + uniqueTier6 + "❌");
                            }
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                });
            }

            pool.shutdown();
            pool.awaitTermination(5, TimeUnit.MINUTES);

        } catch (Exception e) {
            e.printStackTrace();
        }
	}
}