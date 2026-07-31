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
                    () -> AbilitiesBossNass.main(args)),

            new BatchStep("Sabine",
                    () -> AbilitiesSabine.main(args)),

            new BatchStep("Syndulla",
                    () -> AbilitiesSyndulla.main(args)),

            new BatchStep("Fulcrum",
                    () -> AbilitiesFulcrum.main(args)),

            new BatchStep("Cal Kestis",
                    () -> AbilitiesCalKestis.main(args)),

            new BatchStep("Master Qui-Gon",
                    () -> AbilitiesMasterQuiGon.main(args)),

            new BatchStep("Kelleran Beq",
                    () -> AbilitiesKelleranBeq.main(args)),

            new BatchStep("Mara Jade",
                    () -> AbilitiesMaraJade.main(args)),

            new BatchStep("Juhani",
                    () -> AbilitiesJuhani.main(args)),

            new BatchStep("Droideka",
                    () -> AbilitiesDroideka.main(args)),

            new BatchStep("Grande Matriarches",
                    () -> AbilitiesGreatMothers.main(args)),

            new BatchStep("Trench",
                    () -> AbilitiesTrench.main(args)),

            new BatchStep("Grand Inquisiteur",
                    () -> AbilitiesGrandInquisitor.main(args)),

            new BatchStep("Mace",
                    () -> AbilitiesMace.main(args)),

            new BatchStep("Hera",
                    () -> AbilitiesHera.main(args)),

            new BatchStep("Shin",
                    () -> AbilitiesShin.main(args)),

            new BatchStep("DCT",
                    () -> AbilitiesDCT.main(args)),

            new BatchStep("DTMG",
                    () -> AbilitiesDTMG.main(args)),

            new BatchStep("Brutus",
                    () -> AbilitiesBrutus.main(args)),

            new BatchStep("Embo",
                    () -> AbilitiesEmbo.main(args)),

            new BatchStep("SM-33",
                    () -> AbilitiesSM33.main(args)),

            new BatchStep("Spider Maul",
                    () -> AbilitiesSpiderMaul.main(args)),

            new BatchStep("Kix",
                    () -> AbilitiesKix.main(args)),

            new BatchStep("Ithano",
                    () -> AbilitiesIthano.main(args)),

            new BatchStep("Wampa",
                    () -> AbilitiesWampa.main(args))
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


        System.out.println();
        System.out.println("Appuyez sur Entrée pour fermer...");

        try {
            System.in.read();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}