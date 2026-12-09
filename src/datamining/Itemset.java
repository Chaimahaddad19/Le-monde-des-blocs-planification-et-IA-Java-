package datamining;

import java.util.Set;

import modelling.BooleanVariable;

/**
 * Un motif (ensemble d'items) accompagné de sa fréquence dans la base
 * (entre 0.0 et 1.0).
 */
public class Itemset {

    /** L'ensemble d'items. */
    private Set<BooleanVariable> items;
    /** Sa fréquence dans la base. */
    private float frequency;

    /**
     * Crée un itemset.
     * @param items l'ensemble d'items
     * @param frequency sa fréquence dans la base
     */
    public Itemset(Set<BooleanVariable> items, float frequency) {
        this.items = items;
        this.frequency = frequency;
    }

    /** @return l'ensemble d'items */
    public Set<BooleanVariable> getItems() {
        return this.items;
    }

    /** @return la fréquence de l'itemset dans la base */
    public float getFrequency() {
        return this.frequency;
    }

    /** @return une description lisible, par exemple "[free1, fixed0] (fréquence 0.75)" */
    @Override
    public String toString() {
        return items + " (fréquence " + frequency + ")";
    }
}
