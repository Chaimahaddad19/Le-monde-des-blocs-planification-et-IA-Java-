package datamining;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import modelling.BooleanVariable;

/**
 * Base de données transactionnelle : chaque transaction est un ensemble
 * d'items (les items présents, donc "vrais").
 */
public class BooleanDatabase {

    /** Ensemble de tous les items de la base. */
    private Set<BooleanVariable> items;
    /** Liste des transactions : chacune est l'ensemble des items présents. */
    private List<Set<BooleanVariable>> transactions;

    /**
     * Construit une base vide à partir de l'ensemble de tous les items.
     * @param items l'ensemble de tous les items
     */
    public BooleanDatabase(Set<BooleanVariable> items) {
        this.items = items;
        this.transactions = new ArrayList<>();
    }

    /**
     * Ajoute une transaction à la base.
     * @param transaction l'ensemble des items présents dans la transaction
     */
    public void add(Set<BooleanVariable> transaction) {
        this.transactions.add(transaction);
    }

    /** @return l'ensemble de tous les items de la base */
    public Set<BooleanVariable> getItems() {
        return this.items;
    }

    /** @return la liste des transactions (chaque transaction est un ensemble d'items) */
    public List<Set<BooleanVariable>> getTransactions() {
        return this.transactions;
    }
}
