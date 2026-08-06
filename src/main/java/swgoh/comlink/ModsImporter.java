package swgoh.comlink;

import dao.ModsDAO;
import org.json.JSONArray;
import org.json.JSONObject;
import java.sql.Connection;

public class ModsImporter {

	public static void insertMods(JSONObject jsonPlayer, int joueurId, Connection conn) {
        JSONArray roster = jsonPlayer.getJSONArray("rosterUnit");
        System.out.println("Joueur " + joueurId);
        System.out.println("Nombre de personnages : " + roster.length());
        for (int i = 0; i < roster.length(); i++) {
            JSONObject perso = roster.getJSONObject(i);
            String definitionId = perso.getString("definitionId");
            String nom = definitionId.split(":")[0];
            System.out.println();
            System.out.println("====================================");
            System.out.println(nom);
            if (!perso.has("equippedStatMod")) {
                System.out.println("Aucun mod");
                continue;
            }
            JSONArray mods = perso.getJSONArray("equippedStatMod");
            System.out.println("Nombre de mods : " + mods.length());
            for (int j = 0; j < mods.length(); j++) {
                JSONObject modJson = mods.getJSONObject(j);
                int tier = modJson.getInt("tier");
                int xp = modJson.getInt("xp");
                System.out.println("------------------------------");
                System.out.println("Mod " + (j + 1));
                System.out.println("Couleur : " + getCouleur(tier));
                System.out.println("Type    : " + getTypeMod(xp));
                int vitesse = 0;
                if (modJson.has("secondaryStat")) {
                    JSONArray secondaryStats = modJson.getJSONArray("secondaryStat");
                    for (int k = 0; k < secondaryStats.length(); k++) {
                    	JSONObject statObject = secondaryStats.getJSONObject(k);
                        JSONObject stat = statObject.getJSONObject("stat");
                        if (stat.getInt("unitStatId") == 5) {
                            int valeur = stat.getInt("statValueDecimal");
                            vitesse = valeur / 10000;
                            System.out.println("Speed : " + vitesse);
                        }
                    }
                }
                if (vitesse == 0) {
                    System.out.println("Aucune vitesse secondaire");
                }
                try {
                    Mods mod = new Mods();
                    mod.setModId(
                            joueurId + "_" + nom + "_" + j
                    );
                    mod.setJoueurId(joueurId);
                    mod.setPersonnage(nom);
                    mod.setEmplacement(getEmplacement(j));
                    mod.setRarete(tier);
                    mod.setTypeMod(getTypeMod(xp));
                    mod.setVitesse(vitesse);
                    ModsDAO.insert(mod, conn);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }
    }

    private static String getCouleur(int tier) {
        return switch (tier) {
            case 1 -> "Blanc";
            case 2 -> "Vert";
            case 3 -> "Bleu";
            case 4 -> "Violet";
            case 5 -> "Jaune";

            default -> "Inconnu";
        };
    }

    private static String getTypeMod(int xp) {
        return switch (xp) {
            case 486000 -> "NORMAL";
            case 1105005 -> "OR";

            default -> "NORMAL";
        };
    }

    private static String getEmplacement(int index) {
        return switch (index) {

            case 0 -> "CARRE";
            case 1 -> "FLECHE";
            case 2 -> "LOSANGE";
            case 3 -> "TRIANGLE";
            case 4 -> "ROND";
            case 5 -> "CROIX";

            default -> "CARRE";
        };
    }
}