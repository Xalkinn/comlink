package dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

import swgoh.comlink.Omicron;


public class OmicronDAOImpl implements OmicronDAO {


    @Override
    public void insert(Omicron omicron) {

        String sql = """
                INSERT INTO omicron
                (joueur_id, nom_joueur, personnage, type_capacite, actif)
                VALUES (?, ?, ?, ?, ?)
                
                ON DUPLICATE KEY UPDATE
        		nom_joueur = VALUES(nom_joueur),
        		personnage = VALUES(personnage),
        		type_capacite = VALUES(type_capacite),
        		actif = VALUES(actif),
        		date_maj = CURRENT_TIMESTAMP
        """;
        
        
        try(Connection con = DatabaseManager.getConnection();
            PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, omicron.getPlayerId());
            ps.setString(2, omicron.getNomJoueur());
            ps.setString(3, omicron.getPersonnage());
            ps.setString(4, omicron.getTypeCapacite());
            ps.setBoolean(5, omicron.isActif());
            //Vérification des variables avant l'exécution de la requête
            System.out.println("PlayerId : " + omicron.getPlayerId());
            System.out.println("Nom joueur : " + omicron.getNomJoueur());
            System.out.println("Personnage : " + omicron.getPersonnage());
            System.out.println("Type : " + omicron.getTypeCapacite());
            ps.executeUpdate();


        } catch(SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void deleteByPlayer(String playerId) {


        String sql = """
                DELETE FROM omicron
                WHERE joueur_id = ?
                """;

        try(Connection con = DatabaseManager.getConnection();
            PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, playerId);
            ps.executeUpdate();

        } catch(SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public List<Omicron> findByPlayer(String playerId) {

        List<Omicron> liste = new ArrayList<>();

        String sql = """
                SELECT *
                FROM omicron
                WHERE joueur_id = ?
                """;

        try(Connection con = DatabaseManager.getConnection();
            PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, playerId);
            ResultSet rs = ps.executeQuery();

            while(rs.next()) {
                Omicron o = new Omicron();
                o.setId(rs.getInt("id"));
                o.setPlayerId(rs.getString("joueur_id"));
                o.setNomJoueur(rs.getString("nom_joueur"));
                o.setPersonnage(rs.getString("personnage"));
                o.setTypeCapacite(rs.getString("type_capacite"));
                o.setActif(rs.getBoolean("actif"));
                liste.add(o);
            }

        } catch(SQLException e) {
            e.printStackTrace();
        }
        return liste;
    }
    
    @Override
    public List<Omicron> findAll() {

        List<Omicron> liste = new ArrayList<>();

        String sql = """
                SELECT *
                FROM omicron
                ORDER BY nom_joueur, personnage
                """;

        try (Connection con = DatabaseManager.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Omicron o = new Omicron();

                o.setId(rs.getInt("id"));
                o.setPlayerId(rs.getString("joueur_id"));
                o.setNomJoueur(rs.getString("nom_joueur"));
                o.setPersonnage(rs.getString("personnage"));
                o.setTypeCapacite(rs.getString("type_capacite"));
                o.setActif(rs.getBoolean("actif"));

                liste.add(o);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return liste;
    }
    
    public void createTableIfNotExists() {
        String sql = """
            CREATE TABLE IF NOT EXISTS omicron (
                id INT AUTO_INCREMENT PRIMARY KEY,
                joueur_id VARCHAR(100) NOT NULL,
                nom_joueur VARCHAR(100),
                personnage VARCHAR(100),
                type_capacite ENUM('LEADER','UNIQUE','SPECIAL'),
                actif BOOLEAN,
                date_maj DATETIME DEFAULT CURRENT_TIMESTAMP,
                UNIQUE KEY uk_omicron (joueur_id, personnage, type_capacite)
            );
            """;

        try (Connection con = DatabaseManager.getConnection();
             Statement stmt = con.createStatement()) {

            stmt.execute(sql);

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

}