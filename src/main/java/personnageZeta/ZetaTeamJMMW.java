package personnageZeta;


import utils.ComlinkConfig;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.HashMap;
import java.util.Map;
import org.json.JSONArray;
import org.json.JSONObject;

public class ZetaTeamJMMW {

    public static void main(String[] args) {
        String idGuilde = ComlinkConfig.getGuildId();
        String urlGuild = ComlinkConfig.endpoint("/guild");
        String urlPlayer = ComlinkConfig.endpoint("/player");

        // ---- Mapping nom lisible des personnages ----
        Map<String, String> nomLisible = new HashMap<>();
        nomLisible.put("JEDIMASTERMACEWINDU", "Windu");
        nomLisible.put("AAYLASECURA", "Aayla");
        nomLisible.put("DEPABILLABA", "Depa");
        nomLisible.put("VANGUARDTEMPLEGUARD", "Garde du temple");
        nomLisible.put("JOCASTANU", "Jocasta");

        // ---- Définir les skills et tiers attendus par personnage ----
        Map<String, Map<String, Integer>> personnagesSkills = new HashMap<>();

        Map<String, Integer> winduSkills = new HashMap<>();
        winduSkills.put("specialskill_JEDIMASTERMACEWINDU02", 5);
        winduSkills.put("leaderskill_JEDIMASTERMACEWINDU", 5);
        winduSkills.put("uniqueskill_JEDIMASTERMACEWINDU01", 5);
        personnagesSkills.put("JEDIMASTERMACEWINDU", winduSkills);

        Map<String, Integer> aaylaSkills = new HashMap<>();
        aaylaSkills.put("uniqueskill_AAYLASECURA02", 6);
        personnagesSkills.put("AAYLASECURA", aaylaSkills);

        Map<String, Integer> depaSkills = new HashMap<>();
        depaSkills.put("uniqueskill_DEPABILLABA01", 5);
        depaSkills.put("specialskill_DEPABILLABA02", 6);
        personnagesSkills.put("DEPABILLABA", depaSkills);

        Map<String, Integer> gardeSkills = new HashMap<>();
        gardeSkills.put("uniqueskill_VANGUARDTEMPLEGUARD01", 5);
        personnagesSkills.put("VANGUARDTEMPLEGUARD", gardeSkills);

        Map<String, Integer> jocastaSkills = new HashMap<>();
        jocastaSkills.put("basicskill_JOCASTANU", 5);
        jocastaSkills.put("specialskill_JOCASTANU01", 5);
        jocastaSkills.put("uniqueskill_JOCASTANU01", 5);
        personnagesSkills.put("JOCASTANU", jocastaSkills);

        try {
            HttpClient client = HttpClient.newHttpClient();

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

            ExecutorService pool = Executors.newFixedThreadPool(10);
            for (int i = 0; i < membres.length(); i++) {
                JSONObject membre = membres.getJSONObject(i);
                if (!membre.has("playerId")) continue;

                String playerId = membre.getString("playerId");

                pool.submit(() -> {
                    try {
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

                        for (String perso : personnagesSkills.keySet()) {
                            boolean persoPresent = false;
                            Map<String, Integer> expectedSkills = personnagesSkills.get(perso);
                            String nomPerso = nomLisible.getOrDefault(perso, perso);

                            for (int j = 0; j < roster.length(); j++) {
                                JSONObject unit = roster.getJSONObject(j);
                                String definitionId = unit.optString("definitionId", "");

                                if (definitionId.contains(perso)) {
                                    persoPresent = true;
                                    JSONArray skills = unit.optJSONArray("skill");
                                    if (skills == null) continue;

                                    for (Map.Entry<String, Integer> entry : expectedSkills.entrySet()) {
                                        String skillId = entry.getKey();
                                        int expectedTier = entry.getValue();

                                        boolean skillFound = false;
                                        for (int k = 0; k < skills.length(); k++) {
                                            JSONObject skill = skills.getJSONObject(k);
                                            if (skill.optString("id").equals(skillId)) {
                                                skillFound = true;
                                                int tier = skill.optInt("tier", -1);
                                                if (tier < expectedTier) {
                                                    // ---- Nouveau format de message ----
                                                    String typeSkill = "";
                                                    if (skillId.startsWith("uniqueskill")) typeSkill = "l'unique";
                                                    else if (skillId.startsWith("leaderskill")) typeSkill = "le lead";
                                                    else if (skillId.startsWith("basicskill")) typeSkill = "le basique";
                                                    else if (skillId.startsWith("specialskill")) typeSkill = "le spécial";

                                                    System.out.println(pseudo + " n'a pas " + typeSkill + " sur " + nomPerso);
                                                }
                                                break;
                                            }
                                        }

                                        if (!skillFound) {
                                            // Si le skill n’est pas trouvé, on affiche aussi de manière lisible
                                            String typeSkill = "";
                                            if (skillId.startsWith("uniqueskill")) typeSkill = "l'unique";
                                            else if (skillId.startsWith("leaderskill")) typeSkill = "le lead";
                                            else if (skillId.startsWith("basicskill")) typeSkill = "le basique";
                                            else if (skillId.startsWith("specialskill")) typeSkill = "le spécial";

                                            System.out.println(pseudo + " n'a pas " + typeSkill + " sur " + nomPerso);
                                        }
                                    }
                                    break;
                                }
                            }

                            if (!persoPresent) {
                                System.out.println("x - " + pseudo + " n'a pas " + nomPerso + " dans son roster");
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
