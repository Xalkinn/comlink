package swgoh.comlink;

import java.time.LocalDateTime;

public class Omicron {

    private int id;
    private String playerId;
    private String personnage;
    private boolean actif;
    private LocalDateTime dateMaj;
	private String nomJoueur;
	private String typecapacite;
	public enum TypeCapacite {
	    LEADER,
	    UNIQUE,
	    SPECIALE,
	    BASIQUE,
	    SPECIALE_1,
	    SPECIALE_2
	}


    public Omicron() {
    }


    public Omicron(String playerId, String nomJoueur, String personnage, String typeCapacite, boolean actif) {
        this.playerId = playerId;
        this.nomJoueur = nomJoueur;
        this.personnage = personnage;
        this.typecapacite= typeCapacite;
        this.actif = actif;
    }


    public int getId() {
        return id;
    }


    public void setId(int id) {
        this.id = id;
    }


    public String getPlayerId() {
        return playerId;
    }


    public void setPlayerId(String playerId) {
        this.playerId = playerId;
    }


    public String getPersonnage() {
        return personnage;
    }


    public void setPersonnage(String personnage) {
        this.personnage = personnage;
    }


    public boolean isActif() {
        return actif;
    }


    public void setActif(boolean actif) {
        this.actif = actif;
    }


    public LocalDateTime getDateMaj() {
        return dateMaj;
    }


    public void setDateMaj(LocalDateTime dateMaj) {
        this.dateMaj = dateMaj;
    }


	public String getNomJoueur() {
		return nomJoueur;
	}


	public void setNomJoueur(String nomJoueur) {
		this.nomJoueur = nomJoueur;
	}

	public String getTypeCapacite() {
	    return typecapacite;
	}

	public void setTypeCapacite(String typeCapacite) {
	    this.typecapacite = typeCapacite;
	}
}