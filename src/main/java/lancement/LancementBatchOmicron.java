package lancement;

import java.util.List;

import dao.OmicronDAO;
import export.CsvExport;
import personnageOmicron.AbilitiesBossNass;
import personnageOmicron.AbilitiesBrutus;
import personnageOmicron.AbilitiesCalKestis;
import personnageOmicron.AbilitiesDCT;
import personnageOmicron.AbilitiesDTMG;
import personnageOmicron.AbilitiesDroideka;
import personnageOmicron.AbilitiesEmbo;
import personnageOmicron.AbilitiesFulcrum;
import personnageOmicron.AbilitiesGrandInquisitor;
import personnageOmicron.AbilitiesGreatMothers;
import personnageOmicron.AbilitiesHera;
import personnageOmicron.AbilitiesIthano;
import personnageOmicron.AbilitiesJuhani;
import personnageOmicron.AbilitiesKelleranBeq;
import personnageOmicron.AbilitiesKix;
import personnageOmicron.AbilitiesMace;
import personnageOmicron.AbilitiesMaraJade;
import personnageOmicron.AbilitiesMasterQuiGon;
import personnageOmicron.AbilitiesSM33;
import personnageOmicron.AbilitiesSabine;
import personnageOmicron.AbilitiesShin;
import personnageOmicron.AbilitiesSpiderMaul;
import personnageOmicron.AbilitiesSyndulla;
import personnageOmicron.AbilitiesTrench;
import personnageOmicron.AbilitiesWampa;
import utils.BatchStep;
import utils.ConsoleUtils;
import utils.DatabaseInitializer;

public class LancementBatchOmicron {
	
	public static void main(String[] args) {
        new LancementBatchOmicron().executer();
    }

    public void executer() {

        System.out.println("================================");
        System.out.println("        Batch Omicron");
        System.out.println("================================");
        System.out.println();
        System.out.println("Vérification de la base de données...");
        DatabaseInitializer.initialiser();
        System.out.println("Base de données prête.");
        System.out.println("Connexion à Comlink...");
        System.out.println("Récupération des données de la guilde...");
        System.out.println("Obtention des omicrons en cours...");
        System.out.println();


        List<BatchStep> omicrons = List.of(

            new BatchStep("Boss Nass",
                    () -> AbilitiesBossNass.main(null)),

            new BatchStep("Sabine",
                    () -> AbilitiesSabine.main(null)),

            new BatchStep("Syndulla",
                    () -> AbilitiesSyndulla.main(null)),

            new BatchStep("Fulcrum",
                    () -> AbilitiesFulcrum.main(null)),

            new BatchStep("Cal Kestis",
                    () -> AbilitiesCalKestis.main(null)),

            new BatchStep("Master Qui-Gon",
                    () -> AbilitiesMasterQuiGon.main(null)),

            new BatchStep("Kelleran Beq",
                    () -> AbilitiesKelleranBeq.main(null)),

            new BatchStep("Mara Jade",
                    () -> AbilitiesMaraJade.main(null)),

            new BatchStep("Juhani",
                    () -> AbilitiesJuhani.main(null)),

            new BatchStep("Droideka",
                    () -> AbilitiesDroideka.main(null)),

            new BatchStep("Grande Matriarches",
                    () -> AbilitiesGreatMothers.main(null)),

            new BatchStep("Trench",
                    () -> AbilitiesTrench.main(null)),

            new BatchStep("Grand Inquisiteur",
                    () -> AbilitiesGrandInquisitor.main(null)),

            new BatchStep("Mace",
                    () -> AbilitiesMace.main(null)),

            new BatchStep("Hera",
                    () -> AbilitiesHera.main(null)),

            new BatchStep("Shin",
                    () -> AbilitiesShin.main(null)),

            new BatchStep("DCT",
                    () -> AbilitiesDCT.main(null)),

            new BatchStep("DTMG",
                    () -> AbilitiesDTMG.main(null)),

            new BatchStep("Brutus",
                    () -> AbilitiesBrutus.main(null)),

            new BatchStep("Embo",
                    () -> AbilitiesEmbo.main(null)),

            new BatchStep("SM-33",
                    () -> AbilitiesSM33.main(null)),

            new BatchStep("Spider Maul",
                    () -> AbilitiesSpiderMaul.main(null)),

            new BatchStep("Kix",
                    () -> AbilitiesKix.main(null)),

            new BatchStep("Ithano",
                    () -> AbilitiesIthano.main(null)),

            new BatchStep("Wampa",
                    () -> AbilitiesWampa.main(null))
        );


        int total = omicrons.size();
        int compteur = 1;

        for (BatchStep step : omicrons) {

            ConsoleUtils.executerBatchStep(
                    step,
                    compteur,
                    total
            );

            compteur++;
        }


        System.out.println("Batch Omicron terminé.");
        System.out.println();


        System.out.println("Export du CSV...");

        CsvExport exporter = new CsvExport();
        exporter.exporter();


        System.out.println();
        System.out.println("================================");
        System.out.println("        Batch terminé !");
        System.out.println(" Le fichier Omicrons.csv a été créé.");
        System.out.println("================================");

// Mise en commentaire pour éviter que le programme ne se bloque à la fin du batch
//        System.out.println();
//        System.out.println("Appuyez sur Entrée pour fermer...");
//
//        try {
//            System.in.read();
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
    }
}