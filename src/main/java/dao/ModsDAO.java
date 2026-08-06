package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

import swgoh.comlink.Mods;

public class ModsDAO {
	public static void insert(Mods mod, Connection conn) throws SQLException {
        String sql = """
                INSERT INTO mods
                (
                    mod_id,
                    joueur_id,
                    personnage,
                    emplacement,
                    rarete,
                    type_mod,
                    vitesse
                )
                VALUES (?, ?, ?, ?, ?, ?, ?)

                ON DUPLICATE KEY UPDATE

                    personnage = VALUES(personnage),
                    emplacement = VALUES(emplacement),
                    rarete = VALUES(rarete),
                    type_mod = VALUES(type_mod),
                    vitesse = VALUES(vitesse),
                    date_maj = CURRENT_TIMESTAMP
                """;
        try (
            PreparedStatement ps = conn.prepareStatement(sql)
        ) {
            ps.setString(1, mod.getModId());
            ps.setInt(2, mod.getJoueurId());
            ps.setString(3, mod.getPersonnage());
            ps.setString(4, mod.getEmplacement());
            ps.setInt(5, mod.getRarete());
            ps.setString(6, mod.getTypeMod());
            ps.setDouble(7, mod.getVitesse());
            ps.executeUpdate();
        }
    }
}