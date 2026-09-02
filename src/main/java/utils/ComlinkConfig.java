package utils;

/**
 * Configuration des appels au serveur swgoh-comlink.
 */
public final class ComlinkConfig {

    private ComlinkConfig() {
    }

    public static String getGuildId() {
        return ConfigUtils.require("SWGOH_GUILD_ID");
    }

    public static String getBaseUrl() {
        String base = ConfigUtils.get("COMLINK_URL", "http://localhost:3000").trim();

        while (base.endsWith("/")) {
            base = base.substring(0, base.length() - 1);
        }

        return base;
    }

    public static String endpoint(String chemin) {
        if (chemin == null || chemin.isBlank()) {
            return getBaseUrl();
        }

        return getBaseUrl() + (chemin.startsWith("/") ? chemin : "/" + chemin);
    }
}
