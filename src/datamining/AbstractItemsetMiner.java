package datamining;

import java.util.Comparator;
import java.util.Set;

import modelling.BooleanVariable;

/**
 * Squelette commun aux extracteurs d'itemsets : stocke la base et sait
 * calculer la fréquence d'un ensemble d'items.
 */
public abstract class AbstractItemsetMiner implements ItemsetMiner {

    /** Comparateur d'items (par nom), utilisé pour les SortedSet. */
    public static final Comparator<BooleanVariable> COMPARATOR =
        (var1, var2) -> var1.getName().compareTo(var2.getName());

    /** La base de données dans laquelle on extrait les itemsets. */
    private BooleanDatabase database;

    /** @param database la base de données dans laquelle extraire les itemsets */
    public AbstractItemsetMiner(BooleanDatabase database) {
        this.database = database;
    }

    /** @return la base de données */
    @Override
    public BooleanDatabase getDatabase() {
        return this.database;
    }

    /**
     * Fréquence de l'ensemble d'items : proportion de transactions qui
     * contiennent tous ces items.
     * @param items un ensemble d'items
     * @return la proportion de transactions qui contiennent tous ces items
     */
    public float frequency(Set<BooleanVariable> items) {
        int total = this.database.getTransactions().size();
        if (total == 0) {
            return 0.0f; // évite la division par zéro
        }
        int count = 0;
        for (Set<BooleanVariable> transaction : this.database.getTransactions()) {
            if (transaction.containsAll(items)) {
                count++;
            }
        }
        return (float) count / total;
    }
}
