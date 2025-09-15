package lancement;

import personnageOmicron.AbilitiesBossNass;
import personnageOmicron.AbilitiesCalKestis;
import personnageOmicron.AbilitiesDCT;
import personnageOmicron.AbilitiesDTMG;
import personnageOmicron.AbilitiesDroideka;
import personnageOmicron.AbilitiesFulcrum;
import personnageOmicron.AbilitiesGrandInquisitor;
import personnageOmicron.AbilitiesGreatMothers;
import personnageOmicron.AbilitiesHera;
import personnageOmicron.AbilitiesJuhani;
import personnageOmicron.AbilitiesKelleranBeq;
import personnageOmicron.AbilitiesMace;
import personnageOmicron.AbilitiesMaraJade;
import personnageOmicron.AbilitiesMasterQuiGon;
import personnageOmicron.AbilitiesSabine;
import personnageOmicron.AbilitiesShin;
import personnageOmicron.AbilitiesSyndulla;
import personnageOmicron.AbilitiesTrench;

/**
 * Hello world!
 */
public class ComptageOmicronListe2 {
    public static void main(String[] args) throws Exception {
        //JoueursGuilde.main(args);
        //PseudosGuilde.main(args);
    	System.out.println("______________________________________________________________________");
        System.out.println("===== Check des omicrons sur Trench : =====");
        AbilitiesTrench.main(args);
        System.out.println("______________________________________________________________________");
        System.out.println("===== Check des omicrons sur Grand inquisiteur (spé 2 seulement) : =====");
        AbilitiesGrandInquisitor.main(args);
        System.out.println("______________________________________________________________________");
        System.out.println("===== Check des omicrons sur Mace Windu : =====");
        AbilitiesMace.main(args);
        System.out.println("______________________________________________________________________");
        System.out.println("===== Check des omicrons sur Hera Syndulla : =====");
        AbilitiesHera.main(args);
        System.out.println("______________________________________________________________________");
        System.out.println("===== Check des omicrons sur Shin Hati : =====");
        AbilitiesShin.main(args);
        System.out.println("______________________________________________________________________");
        System.out.println("===== Check des omicrons sur Soldat Clone Deguise : =====");
        AbilitiesDCT.main(args);
        System.out.println("______________________________________________________________________");
        System.out.println("===== Check des omicrons sur DTMG : =====");
        AbilitiesDTMG.main(args);

        
        
    }
}
