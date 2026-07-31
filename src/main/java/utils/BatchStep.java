package utils;

public class BatchStep {

    private final String nom;
    private final Runnable action;

    public BatchStep(String nom, Runnable action) {
        this.nom = nom;
        this.action = action;
    }

    public String getNom() {
        return nom;
    }

    public Runnable getAction() {
        return action;
    }
}