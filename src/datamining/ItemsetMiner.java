package datamining;

import java.util.Set;

/**
 * Extracteur d'itemsets fréquents dans une base de données.
 */
public interface ItemsetMiner {

    /**
     * La base dans laquelle on extrait.
     * @return la base de données
     */
    BooleanDatabase getDatabase();

    /**
     * Retourne les itemsets (non vides) dont la fréquence est au moins
     * minFrequency.
     * @param minFrequency la fréquence minimale
     * @return les itemsets fréquents
     */
    Set<Itemset> extract(float minFrequency);
}
