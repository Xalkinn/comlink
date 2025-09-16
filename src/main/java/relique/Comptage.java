package relique;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Comptage {
	// Exemple de table des coûts (fictifs, à remplacer par les vrais)
    private static final Map<Integer, Map<String, Integer>> relicCosts = new HashMap<>();
    
    static {
        // R0 à R1
        Map<String, Integer> r0ToR1 = new HashMap<>();
        r0ToR1.put(Label.CIRCUIT_IMPRIME_CARBONITE, 40);
        relicCosts.put(1, r0ToR1);

        // R1 à R2
        Map<String, Integer> r1ToR2 = new HashMap<>();
        r1ToR2.put(Label.CIRCUIT_IMPRIME_CARBONITE, 30);
        r1ToR2.put(Label.CABLAGE_BRONZIUM, 40);
        r1ToR2.put(Label.SignalData.I, 15);
        relicCosts.put(2, r1ToR2);

        // R2 à R3
        Map<String, Integer> r2ToR3 = new HashMap<>();
        r2ToR3.put(Label.CIRCUIT_IMPRIME_CARBONITE, 30);
        r2ToR3.put(Label.CABLAGE_BRONZIUM, 40);
        r2ToR3.put(Label.TRANSISTOR_CHRONIUM, 20);
        r2ToR3.put(Label.SignalData.I, 20);
        r2ToR3.put(Label.SignalData.II, 15);
        relicCosts.put(3, r2ToR3);
        
        // R3 à R4
        Map<String, Integer> r3ToR4 = new HashMap<>();
        r3ToR4.put(Label.CIRCUIT_IMPRIME_CARBONITE, 30);
        r3ToR4.put(Label.CABLAGE_BRONZIUM, 40);
        r3ToR4.put(Label.TRANSISTOR_CHRONIUM, 40);
        r3ToR4.put(Label.SignalData.I, 20);
        r3ToR4.put(Label.SignalData.II, 25);
        relicCosts.put(4, r3ToR4);
        
        // R4 à R5
        Map<String, Integer> r4ToR5 = new HashMap<>();
        r4ToR5.put(Label.CIRCUIT_IMPRIME_CARBONITE, 30);
        r4ToR5.put(Label.CABLAGE_BRONZIUM, 40);
        r4ToR5.put(Label.TRANSISTOR_CHRONIUM, 30);
        r4ToR5.put(Label.DISSIPATEUR_THERMIQUE_AURODIUM, 20);
        r4ToR5.put(Label.SignalData.I, 20);
        r4ToR5.put(Label.SignalData.II, 25);
        r4ToR5.put(Label.SignalData.III, 15);
        relicCosts.put(5, r4ToR5);
        
        // R5 à R6
        Map<String, Integer> r5ToR6 = new HashMap<>();
        r5ToR6.put(Label.CIRCUIT_IMPRIME_CARBONITE, 20);
        r5ToR6.put(Label.CABLAGE_BRONZIUM, 30);
        r5ToR6.put(Label.TRANSISTOR_CHRONIUM, 30);
        r5ToR6.put(Label.DISSIPATEUR_THERMIQUE_AURODIUM, 20);
        r5ToR6.put(Label.CONDUCTEUR_ELECTRUM, 20);
        r5ToR6.put(Label.SignalData.I, 20);
        r5ToR6.put(Label.SignalData.II, 25);
        r5ToR6.put(Label.SignalData.III, 25);
        relicCosts.put(6, r5ToR6);
        
        // R6 à R7
        Map<String, Integer> r6ToR7 = new HashMap<>();
        r6ToR7.put(Label.CIRCUIT_IMPRIME_CARBONITE, 20);
        r6ToR7.put(Label.CABLAGE_BRONZIUM, 30);
        r6ToR7.put(Label.TRANSISTOR_CHRONIUM, 20);
        r6ToR7.put(Label.DISSIPATEUR_THERMIQUE_AURODIUM, 20);
        r5ToR6.put(Label.CONDUCTEUR_ELECTRUM, 20);
        r5ToR6.put(Label.CARTE_ZINBIDDLE, 10);
        r6ToR7.put(Label.SignalData.I, 20);
        r6ToR7.put(Label.SignalData.II, 25);
        r6ToR7.put(Label.SignalData.III, 35);
        relicCosts.put(7, r6ToR7);
        
        // R7 à R8
        Map<String, Integer> r7ToR8 = new HashMap<>();
        r7ToR8.put(Label.TRANSISTOR_CHRONIUM, 20);
        r7ToR8.put(Label.DISSIPATEUR_THERMIQUE_AURODIUM, 20);
        r7ToR8.put(Label.CONDUCTEUR_ELECTRUM, 20);
        r7ToR8.put(Label.CARTE_ZINBIDDLE, 20);
        r7ToR8.put(Label.AEROAMPLIFICATEUR, 20);
        r7ToR8.put(Label.DETECTEUR_IMPULSIONS, 20);
        r7ToR8.put(Label.SignalData.I, 20);
        r7ToR8.put(Label.SignalData.II, 25);
        r7ToR8.put(Label.SignalData.III, 45);
        relicCosts.put(8, r7ToR8);
        
        // R8 à R9
        Map<String, Integer> r8ToR9 = new HashMap<>();
        r8ToR9.put(Label.TRANSISTOR_CHRONIUM, 20);
        r8ToR9.put(Label.DISSIPATEUR_THERMIQUE_AURODIUM, 20);
        r8ToR9.put(Label.CONDUCTEUR_ELECTRUM, 20);
        r8ToR9.put(Label.CARTE_ZINBIDDLE, 20);
        r8ToR9.put(Label.AEROAMPLIFICATEUR, 20);
        r8ToR9.put(Label.DETECTEUR_IMPULSIONS, 20);
        r8ToR9.put(Label.CLAVIER_GYRDA, 20);
        r8ToR9.put(Label.CERVEAU_DROIDE, 20);
        r8ToR9.put(Label.SignalData.I, 30);
        r8ToR9.put(Label.SignalData.II, 30);
        r8ToR9.put(Label.SignalData.III, 55);
        relicCosts.put(9, r8ToR9);
        
        
    }
    public static Map<String, Integer> calculateMaterials(int start, int end) {
        Map<String, Integer> total = new HashMap<>();

        for (int level = start + 1; level <= end; level++) {
            Map<String, Integer> costs = relicCosts.get(level);
            if (costs != null) {
                for (Map.Entry<String, Integer> entry : costs.entrySet()) {
                    total.merge(entry.getKey(), entry.getValue(), Integer::sum);
                }
            }
        }
        return total;
    }
    
 // Nouvelle méthode pour plusieurs personnages
    public static Map<String, Integer> calculateMaterialsForMultiple(List<int[]> personnages) {
        Map<String, Integer> total = new HashMap<>();
        for (int[] p : personnages) {
            int start = p[0];
            int end = p[1];
            Map<String, Integer> materialForOne = calculateMaterials(start, end);
            materialForOne.forEach((k, v) -> total.merge(k, v, Integer::sum));
        }
        return total;
    }
}
