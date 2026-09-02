package dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

import utils.ConfigUtils;

/**
 * Connexion MySQL sans identifiants codés en dur.
 */
public class DatabaseManager {

    private DatabaseManager() {
    }

    public static Connection getConnection() throws SQLException {
        String host = ConfigUtils.get("DB_HOST", "localhost");
        int port = ConfigUtils.getInt("DB_PORT", 3306);
        String database = ConfigUtils.get("DB_NAME", "swgoh");
        String user = ConfigUtils.get("DB_USER", "root");
        String password = ConfigUtils.get("DB_PASSWORD", "root");
        String timezone = ConfigUtils.get("APP_TIMEZONE", "Europe/Paris");

        String url = String.format(
                "jdbc:mysql://%s:%d/%s?serverTimezone=%s&useSSL=false&allowPublicKeyRetrieval=true",
                host, port, database, timezone);

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("Driver MySQL non trouvé.", e);
        }

        return DriverManager.getConnection(url, user, password);
    }

    public static void main(String[] args) {
        try (Connection conn = getConnection()) {
            if (conn != null && !conn.isClosed()) {
                System.out.println("✅ Connexion MySQL réussie.");
            }
        } catch (SQLException e) {
            System.err.println("❌ Échec de la connexion MySQL.");
            e.printStackTrace();
        }
    }
}
