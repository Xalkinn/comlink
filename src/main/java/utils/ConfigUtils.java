package utils;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Configuration commune du client Java Comlink.
 *
 * Priorité :
 * 1. propriété JVM (-DCLE=...)
 * 2. variable d'environnement
 * 3. fichier .env
 * 4. valeur par défaut
 */
public final class ConfigUtils {

    private static final Map<String, String> DOT_ENV = chargerDotEnv();

    private ConfigUtils() {
    }

    public static String get(String cle, String valeurParDefaut) {
        String valeur = System.getProperty(cle);

        if (estVide(valeur)) {
            valeur = System.getenv(cle);
        }

        if (estVide(valeur)) {
            valeur = DOT_ENV.get(cle);
        }

        return estVide(valeur) ? valeurParDefaut : valeur;
    }

    public static int getInt(String cle, int valeurParDefaut) {
        String valeur = get(cle, null);

        if (estVide(valeur)) {
            return valeurParDefaut;
        }

        try {
            return Integer.parseInt(valeur.trim());
        } catch (NumberFormatException e) {
            return valeurParDefaut;
        }
    }

    public static String require(String cle) {
        String valeur = get(cle, null);

        if (estVide(valeur)) {
            throw new IllegalStateException(
                    "Configuration manquante : " + cle
                    + ". Utilise une variable d'environnement, -D"
                    + cle + "=... ou un fichier .env.");
        }

        return valeur.trim();
    }

    private static Map<String, String> chargerDotEnv() {
        Path fichier = Path.of(".env");

        if (!Files.isRegularFile(fichier)) {
            return Collections.emptyMap();
        }

        Map<String, String> valeurs = new HashMap<>();

        try {
            List<String> lignes = Files.readAllLines(fichier);

            for (String ligne : lignes) {
                String propre = ligne.trim();

                if (propre.isEmpty() || propre.startsWith("#")) {
                    continue;
                }

                int egal = propre.indexOf('=');
                if (egal <= 0) {
                    continue;
                }

                String cle = propre.substring(0, egal).trim();
                String valeur = propre.substring(egal + 1).trim();

                if ((valeur.startsWith("\"") && valeur.endsWith("\""))
                        || (valeur.startsWith("'") && valeur.endsWith("'"))) {
                    valeur = valeur.substring(1, valeur.length() - 1);
                }

                valeurs.put(cle, valeur);
            }

        } catch (IOException e) {
            // .env optionnel.
        }

        return Collections.unmodifiableMap(valeurs);
    }

    private static boolean estVide(String valeur) {
        return valeur == null || valeur.isBlank();
    }
}
