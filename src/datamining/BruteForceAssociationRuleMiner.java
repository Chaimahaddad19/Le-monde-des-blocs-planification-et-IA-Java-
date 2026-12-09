package datamining;

import java.util.HashSet;
import java.util.Set;

import modelling.BooleanVariable;

/**
 * Extraction des règles d'association par force brute (diapo 28) :
 * pour chaque itemset fréquent, on essaie toutes les prémisses possibles.
 */
public class BruteForceAssociationRuleMiner extends AbstractAssociationRuleMiner {

    /** @param database la base de données sur laquelle extraire les règles */
    public BruteForceAssociationRuleMiner(BooleanDatabase database) {
        super(database);
    }

    /**
     * Retourne tous les sous-ensembles de "items", sauf l'ensemble vide et
     * "items" lui-même : ce sont les prémisses candidates.
     * Principe (diapo 29) : pour chaque item, on le prend ou on ne le prend pas.
     * @param items un ensemble d'items
     * @return toutes les prémisses candidates
     */
    public static Set<Set<BooleanVariable>> allCandidatePremises(Set<BooleanVariable> items) {
        // on part de l'ensemble contenant uniquement l'ensemble vide
        Set<Set<BooleanVariable>> subsets = new HashSet<>();
        subsets.add(new HashSet<BooleanVariable>());

        for (BooleanVariable item : items) {
            // les nouveaux sous-ensembles : les anciens avec l'item en plus
            // (les anciens restent : ce sont ceux sans l'item)
            Set<Set<BooleanVariable>> withItem = new HashSet<>();
            for (Set<BooleanVariable> subset : subsets) {
                Set<BooleanVariable> copy = new HashSet<>(subset);
                copy.add(item);
                withItem.add(copy);
            }
            subsets.addAll(withItem);
        }

        // on enlève l'ensemble vide et l'ensemble complet
        subsets.remove(new HashSet<BooleanVariable>());
        subsets.remove(items);
        return subsets;
    }

    /**
     * Retourne les règles de fréquence >= minFrequency et de confiance >= minConfidence.
     * On calcule d'abord les itemsets fréquents avec Apriori, puis pour chacun
     * on teste toutes les prémisses possibles.
     * @param minFrequency la fréquence minimale
     * @param minConfidence la confiance minimale
     * @return l'ensemble des règles trouvées
     */
    @Override
    public Set<AssociationRule> extract(float minFrequency, float minConfidence) {
        // étape 1 : les itemsets fréquents, avec Apriori
        Set<Itemset> frequent = new Apriori(getDatabase()).extract(minFrequency);

        // étape 2 : les règles issues de chaque itemset fréquent
        Set<AssociationRule> rules = new HashSet<>();
        for (Itemset itemset : frequent) {
            for (Set<BooleanVariable> premise : allCandidatePremises(itemset.getItems())) {
                // la conclusion : les items de l'itemset qui ne sont pas dans la prémisse
                Set<BooleanVariable> conclusion = new HashSet<>(itemset.getItems());
                conclusion.removeAll(premise);

                float confidence = confidence(premise, conclusion, frequent);
                if (confidence >= minConfidence) {
                    // la fréquence de la règle est celle de l'itemset (X U Y)
                    rules.add(new AssociationRule(premise, conclusion,
                                                  itemset.getFrequency(), confidence));
                }
            }
        }
        return rules;
    }
}
