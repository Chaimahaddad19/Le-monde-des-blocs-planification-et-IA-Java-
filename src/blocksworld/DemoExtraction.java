package blocksworld;

import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.SortedSet;
import java.util.TreeSet;

import bwgeneratordemo.Demo;
import datamining.AbstractItemsetMiner;
import datamining.Apriori;
import datamining.AssociationRule;
import datamining.BooleanDatabase;
import datamining.BruteForceAssociationRuleMiner;
import datamining.Itemset;
import modelling.BooleanVariable;

/**
 * Démonstration de l'extraction de connaissances dans le monde des blocs
 * (exercice 12) : création d'une base de 10 000 états tirés au hasard,
 * extraction des motifs fréquents (Apriori) puis des règles d'association.
 *
 * Paramètres de l'énoncé : 5 blocs, 5 piles, fréquence minimale 2/3,
 * confiance minimale 95/100.
 */
public class DemoExtraction {

    /** Nombre d'états tirés au hasard dans la base. */
    private static final int NB_INSTANCES = 10000;
    /** Fréquence minimale des motifs et des règles (2/3). */
    private static final float MIN_FREQUENCY = 2f / 3;
    /** Confiance minimale des règles (95/100). */
    private static final float MIN_CONFIDENCE = 95f / 100;

    /**
     * Crée la base de 10 000 états, puis affiche les motifs fréquents et les règles d'association.
     * @param args non utilisés
     */
    public static void main(String[] args) {
        // Les états sont tirés par la bibliothèque bwgenerator (5 blocs, 5 piles)
        VariablesBooleennesBlocs bwVariables =
                new VariablesBooleennesBlocs(Demo.NB_BLOCKS, Demo.NB_STACKS);
        Random random = new Random(2026);   // graine fixe : résultats reproductibles

        // ---------- Création de la base (code de l'énoncé) ----------
        BooleanDatabase db = new BooleanDatabase(bwVariables.getVariables());
        for (int i = 0; i < NB_INSTANCES; i++) {
            // Drawing a state at random
            List<List<Integer>> state = Demo.getState(random);
            // Converting state to instance
            Set<BooleanVariable> instance = bwVariables.getInstance(state);
            // Adding state to database
            db.add(instance);
        }
        System.out.println("Base de données : " + db.getTransactions().size() + " transactions, "
                + db.getItems().size() + " items (" + Demo.NB_BLOCKS + " blocs, "
                + Demo.NB_STACKS + " piles)");
        System.out.println("Exemple de transaction : " + sorted(db.getTransactions().get(0)));

        // ---------- Motifs fréquents ----------
        long start = System.nanoTime();
        Set<Itemset> itemsets = new Apriori(db).extract(MIN_FREQUENCY);
        long end = System.nanoTime();
        System.out.println();
        System.out.println("Motifs de fréquence >= 2/3 : " + itemsets.size() + " motifs ("
                + (end - start) / 1000000 + " ms)");
        for (Itemset itemset : itemsets) {
            System.out.println("  " + sorted(itemset.getItems())
                    + "   fréquence " + itemset.getFrequency());
        }

        // ---------- Règles d'association ----------
        start = System.nanoTime();
        Set<AssociationRule> rules =
                new BruteForceAssociationRuleMiner(db).extract(MIN_FREQUENCY, MIN_CONFIDENCE);
        end = System.nanoTime();
        System.out.println();
        System.out.println("Règles de fréquence >= 2/3 et de confiance >= 95/100 : "
                + rules.size() + " règles (" + (end - start) / 1000000 + " ms)");
        for (AssociationRule rule : rules) {
            System.out.println("  " + sorted(rule.getPremise()) + " -> " + sorted(rule.getConclusion())
                    + "   (fréquence " + rule.getFrequency()
                    + ", confiance " + rule.getConfidence() + ")");
        }
    }

    /**
     * @return les items triés par nom (comparateur du TP), pour un affichage lisible
     * @param items un ensemble d'items
     */
    private static SortedSet<BooleanVariable> sorted(Set<BooleanVariable> items) {
        SortedSet<BooleanVariable> result = new TreeSet<>(AbstractItemsetMiner.COMPARATOR);
        result.addAll(items);
        return result;
    }
}
