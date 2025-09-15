package lancement;

import personnageOmicron.AbilitiesBossNass;
import personnageOmicron.AbilitiesCalKestis;
import personnageOmicron.AbilitiesDroideka;
import personnageOmicron.AbilitiesFulcrum;
import personnageOmicron.AbilitiesGreatMothers;
import personnageOmicron.AbilitiesJuhani;
import personnageOmicron.AbilitiesKelleranBeq;
import personnageOmicron.AbilitiesMaraJade;
import personnageOmicron.AbilitiesMasterQuiGon;
import personnageOmicron.AbilitiesSabine;
import personnageOmicron.AbilitiesSyndulla;

/**
 * Hello world!
 */
public class ComptageOmicrons {
    public static void main(String[] args) throws Exception {
        //JoueursGuilde.main(args);
        //PseudosGuilde.main(args);
    	System.out.println("______________________________________________________________________");
        System.out.println("===== Check des omicrons sur Padawan Sabine Wren : =====");
        AbilitiesSabine.main(args);
        System.out.println("______________________________________________________________________");
        System.out.println("===== Check des omicrons sur General Syndulla : =====");
        AbilitiesSyndulla.main(args);
        System.out.println("______________________________________________________________________");
        System.out.println("===== Check des omicrons sur Ahsoka Tano (Fulcrum) : =====");
        AbilitiesFulcrum.main(args);
        System.out.println("______________________________________________________________________");
        System.out.println("===== Check des omicrons sur Cal Kestis : =====");
        AbilitiesCalKestis.main(args);
        System.out.println("______________________________________________________________________");
        System.out.println("===== Check des omicrons sur Master Qui-Gon : =====");
        AbilitiesMasterQuiGon.main(args);
        System.out.println("______________________________________________________________________");
        System.out.println("===== Check des omicrons sur BOSS NASS : =====");
        AbilitiesBossNass.main(args);
        System.out.println("______________________________________________________________________");
        System.out.println("===== Check des omicrons sur Kelleran Beq : =====");
        AbilitiesKelleranBeq.main(args);
        System.out.println("______________________________________________________________________");
        System.out.println("===== Check des omicrons sur Mara Jade, The Emperor's Hand : =====");
        AbilitiesMaraJade.main(args);
        System.out.println("______________________________________________________________________");
        System.out.println("===== Check des omicrons sur Juhani : =====");
        AbilitiesJuhani.main(args);
        System.out.println("______________________________________________________________________");
        System.out.println("===== Check des omicrons sur Droideka : =====");
        AbilitiesDroideka.main(args);
        System.out.println("______________________________________________________________________");
    	System.out.println("===== Check des omicrons sur Great Mothers : =====");
        AbilitiesGreatMothers.main(args);
        
    }
}
