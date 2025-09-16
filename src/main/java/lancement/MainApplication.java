package lancement;

import java.util.Scanner;

public class MainApplication {

    public static void main(String[] args) throws Exception {
        Scanner sc = new Scanner(System.in);
        while (true) {
            System.out.println("=== Menu principal ===");
            System.out.println("1 - Comptage niveaux relique");
            System.out.println("2 - Comptage Omicrons");
            System.out.println("3 - Liste des membres de guilde");
            System.out.println("4 - Quitter");
            System.out.print("Votre choix : ");
            
            int choix = sc.nextInt();
            System.out.println();

            switch (choix) {
                case 1:
                    ComptageNiveauxRelique.main(args); 
                    break;
                case 2:
                	lancerMenuOmicrons(sc);
                    break;
                case 3:
                    ListeMembresGuilde.main(args);
                    break;
                case 4:
                    System.out.println("Au revoir !");
                    sc.close();
                    return;
                default:
                    System.out.println("Choix invalide, veuillez réessayer.");
            }
            System.out.println();
        }
    }
    
    private static void lancerMenuOmicrons(Scanner sc) throws Exception {
        while (true) {
            System.out.println("\n=== Menu Comptage Omicrons ===");
            System.out.println("1 - Comptage Omicrons (Liste 1)");
            System.out.println("2 - Comptage Omicrons (Liste 2)");
            System.out.println("3 - Retour au menu principal");
            System.out.print("Votre choix : ");

            int choix = sc.nextInt();
            sc.nextLine(); // vider le buffer

            switch (choix) {
                case 1:
                    ComptageOmicrons.main(null);
                    break;
                case 2:
                    ComptageOmicronListe2.main(null);
                    break;
                case 3:
                    return; // retour au menu principal
                default:
                    System.out.println("Choix invalide, veuillez réessayer.");
            }
        }
    }
}