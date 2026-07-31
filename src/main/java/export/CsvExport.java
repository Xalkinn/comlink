package export;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

import dao.OmicronDAO;
import dao.OmicronDAOImpl;
import swgoh.comlink.Omicron;

public class CsvExport {

    public void exporter() {

        OmicronDAO dao = new OmicronDAOImpl();
        List<Omicron> omicrons = dao.findAll();

        try (PrintWriter writer = new PrintWriter(new FileWriter("Omicrons.csv"))) {

            // En-tête
            writer.println("Nom Joueur;Personnage;Type capacité;Actif");

            // Données
            for (Omicron o : omicrons) {
                writer.printf("%s;%s;%s;%s%n",
                        o.getNomJoueur(),
                        o.getPersonnage(),
                        o.getTypeCapacite(),
                        o.isActif() ? "Oui" : "Non");
            }

            System.out.println("Export CSV terminé !");

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}