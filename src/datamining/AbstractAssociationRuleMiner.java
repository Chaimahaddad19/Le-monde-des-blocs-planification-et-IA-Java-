package datamining;

import java.util.HashSet;
import java.util.Set;

import modelling.BooleanVariable;

/**
 * Partie commune à tous les extracteurs de règles d'association.
 * La méthode extract n'est pas écrite ici : c'est aux sous-classes de le faire.
 */
public abstract class AbstractAssociationRuleMiner implements AssociationRuleMiner {

    /** La base de données sur laquelle on extrait les règles. */
    private BooleanDatabase database;

    /** @param database la base de données sur laquelle extraire les règles */
    public AbstractAssociationRuleMiner(BooleanDatabase database) {
        this.database = database;
    }

    /** @return la base de données */
    @Override
    public BooleanDatabase getDatabase() {
        return database;
    }

    /**
     * Retourne la fréquence de "items" telle qu'elle est stockée dans "frequent"
     * (l'ensemble des itemsets fréquents déjà calculé).
     * Si "items" n'y est pas, on lève une exception (le retour est un float,
     * on ne peut pas retourner null). Ce cas ne doit pas arriver : les sous-ensembles
     * d'un itemset fréquent sont fréquents (diapo 27).
     * @param items un ensemble d'items
     * @param frequent les itemsets fréquents déjà calculés
     * @return la fréquence de items
     */
    public static float frequency(Set<BooleanVariable> items, Set<Itemset> frequent) {
        for (Itemset itemset : frequent) {
            if (itemset.getItems().equals(items)) {
                return itemset.getFrequency();
            }
        }
        throw new IllegalArgumentException("Itemset absent des itemsets fréquents : " + items);
    }

    /**
     * Retourne la confiance de la règle premise -> conclusion :
     * conf(X -> Y) = F(X U Y) / F(X) (diapos 6 et 27).
     * @param premise la prémisse X
     * @param conclusion la conclusion Y
     * @param frequent les itemsets fréquents déjà calculés
     * @return la confiance de la règle X -> Y
     */
    public static float confidence(Set<BooleanVariable> premise,
                                   Set<BooleanVariable> conclusion,
                                   Set<Itemset> frequent) {
        // X U Y
        Set<BooleanVariable> union = new HashSet<>(premise);
        union.addAll(conclusion);
        return frequency(union, frequent) / frequency(premise, frequent);
    }
}
