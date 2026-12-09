package datamining;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.SortedSet;
import java.util.TreeSet;

import modelling.BooleanVariable;

/**
 * Extraction d'itemsets fréquents selon l'algorithme Apriori
 * (parcours en largeur, niveau par niveau).
 */
public class Apriori extends AbstractItemsetMiner {

    /** @param database la base de données dans laquelle extraire les itemsets */
    public Apriori(BooleanDatabase database) {
        super(database);
    }

    /**
     * Itemsets de taille 1 dont la fréquence est au moins minFrequency.
     * @param minFrequency la fréquence minimale
     * @return les itemsets fréquents de taille 1
     */
    public Set<Itemset> frequentSingletons(float minFrequency) {
        Set<Itemset> result = new HashSet<>();
        for (BooleanVariable item : this.getDatabase().getItems()) {
            Set<BooleanVariable> singleton = new HashSet<>();
            singleton.add(item);
            float frequency = this.frequency(singleton);
            if (frequency >= minFrequency) {
                result.add(new Itemset(singleton, frequency));
            }
        }
        return result;
    }

    /**
     * Combine deux ensembles triés de taille k si ils ont les mêmes k-1
     * premiers items et des k-ièmes items différents ; sinon retourne null.
     * @param set1 le premier ensemble trié
     * @param set2 le deuxième ensemble trié
     * @return l'union des deux ensembles, ou null s'ils ne sont pas combinables
     */
    public static SortedSet<BooleanVariable> combine(
            SortedSet<BooleanVariable> set1, SortedSet<BooleanVariable> set2) {
        if (set1.isEmpty() || set1.size() != set2.size()) {
            return null;
        }
        List<BooleanVariable> list1 = new ArrayList<>(set1);
        List<BooleanVariable> list2 = new ArrayList<>(set2);
        int k = list1.size();
        for (int i = 0; i < k - 1; i++) {
            if (!list1.get(i).equals(list2.get(i))) {
                return null; // les k-1 premiers items diffèrent
            }
        }
        if (list1.get(k - 1).equals(list2.get(k - 1))) {
            return null; // les k-ièmes items sont identiques
        }
        SortedSet<BooleanVariable> result =
            new TreeSet<>(AbstractItemsetMiner.COMPARATOR);
        result.addAll(set1);
        result.addAll(set2);
        return result;
    }

    /**
     * Vrai si tous les sous-ensembles de items obtenus en retirant
     * exactement un élément appartiennent à la collection.
     * @param items l'ensemble à tester
     * @param collection les ensembles fréquents de taille inférieure
     * @return vrai si tous ces sous-ensembles sont dans la collection
     */
    public static boolean allSubsetsFrequent(
            Set<BooleanVariable> items,
            Collection<SortedSet<BooleanVariable>> collection) {
        for (BooleanVariable item : items) {
            SortedSet<BooleanVariable> subset =
                new TreeSet<>(AbstractItemsetMiner.COMPARATOR);
            subset.addAll(items);
            subset.remove(item);
            if (!collection.contains(subset)) {
                return false;
            }
        }
        return true;
    }

    /**
     * Algorithme Apriori : calcule les itemsets fréquents niveau par niveau
     * (taille 1, puis 2, puis 3...). Un candidat n'est gardé que si tous ses
     * sous-ensembles sont fréquents et si sa fréquence est suffisante.
     * @param minFrequency la fréquence minimale
     * @return tous les itemsets (non vides) de fréquence au moins minFrequency
     */
    @Override
    public Set<Itemset> extract(float minFrequency) {
        Set<Itemset> result = new HashSet<>();

        // Niveau 1
        Set<Itemset> singletons = this.frequentSingletons(minFrequency);
        result.addAll(singletons);
        List<SortedSet<BooleanVariable>> current = new ArrayList<>();
        for (Itemset singleton : singletons) {
            SortedSet<BooleanVariable> sorted =
                new TreeSet<>(AbstractItemsetMiner.COMPARATOR);
            sorted.addAll(singleton.getItems());
            current.add(sorted);
        }

        // Niveaux suivants : on s'arrête quand il n'y a plus de fréquents
        while (!current.isEmpty()) {
            List<SortedSet<BooleanVariable>> next = new ArrayList<>();
            for (int i = 0; i < current.size(); i++) {
                for (int j = i + 1; j < current.size(); j++) {
                    SortedSet<BooleanVariable> candidate =
                        combine(current.get(i), current.get(j));
                    if (candidate != null
                            && allSubsetsFrequent(candidate, current)) {
                        float frequency = this.frequency(candidate);
                        if (frequency >= minFrequency) {
                            next.add(candidate);
                            result.add(new Itemset(candidate, frequency));
                        }
                    }
                }
            }
            current = next;
        }
        return result;
    }
}
