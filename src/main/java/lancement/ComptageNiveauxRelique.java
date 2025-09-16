package lancement;

import java.util.*;

import relique.Comptage;
import relique.Label;

public class ComptageNiveauxRelique {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        while (true) {
            System.out.print("Niveau de départ (0-9) : ");
            int start = sc.nextInt();

            System.out.print("Niveau d'arrivée (0-9) : ");
            int end = sc.nextInt();

            if (start < 0 || end > 9 || start >= end) {
                System.out.println("Entrée invalide !");
            } else {
                Map<String, Integer> result = Comptage.calculateMaterials(start, end);

                System.out.println();
                System.out.println("Matériel nécessaire pour passer de R" + start + " à R" + end + " :");
                System.out.println();

                // 🔹 Ordre prédéfini pour le matériel de base
                List<String> materielBase = Arrays.asList(
                    Label.CIRCUIT_IMPRIME_CARBONITE,
                    Label.CABLAGE_BRONZIUM,
                    Label.TRANSISTOR_CHRONIUM,
                    Label.DISSIPATEUR_THERMIQUE_AURODIUM,
                    Label.CONDUCTEUR_ELECTRUM,
                    Label.CARTE_ZINBIDDLE,
                    Label.DETECTEUR_IMPULSIONS,
                    Label.AEROAMPLIFICATEUR,
                    Label.CLAVIER_GYRDA,
                    Label.CERVEAU_DROIDE
                );

                // 🔹 Ordre prédéfini pour les Signal Data
                List<String> signalData = Arrays.asList(
                    Label.SignalData.I,
                    Label.SignalData.II,
                    Label.SignalData.III
                );

                // 🔹 Affichage formaté
                System.out.println("Matériel de base pour les reliques");
                for (String item : materielBase) {
                    if (result.containsKey(item)) {
                        System.out.println(item + " : " + result.get(item));
                    }
                }

                System.out.println();
                System.out.println("Données de signal");
                for (String item : signalData) {
                    if (result.containsKey(item)) {
                        System.out.println(item + " : " + result.get(item));
                    }
                }
            }

            // Demande si on continue
            System.out.println();
            System.out.print("Voulez-vous faire un autre calcul ? (o/n) : ");
            String choix = sc.next();

            if (!choix.equalsIgnoreCase("o")) {
                System.out.println("Fin du programme. À bientôt !");
                break; // sortie de la boucle
            }
            System.out.println(); // saut de ligne pour lisibilité
        }

        sc.close();
    }
}
