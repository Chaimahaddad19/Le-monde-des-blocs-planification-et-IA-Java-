package modelling;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/** Contrainte de la forme v1 != v2 : les deux variables doivent avoir des valeurs différentes. */
public class DifferenceConstraint implements Constraint {

    /** Première variable. */
    private final Variable v1;
    /** Deuxième variable. */
    private final Variable v2;

    /**
     * Crée la contrainte v1 != v2.
     * @param v1 la première variable
     * @param v2 la deuxième variable
     */
    public DifferenceConstraint(Variable v1, Variable v2) {
        this.v1 = v1;
        this.v2 = v2;
    }

    /** @return l'ensemble des variables concernées par la contrainte */
    @Override
    public Set<Variable> getScope() {
        Set<Variable> scope = new HashSet<>();
        scope.add(v1);
        scope.add(v2);
        return scope;
    }

    /**
     * Vérifie que v1 et v2 ont des valeurs différentes.
     * @param instanciation les valeurs des variables
     * @return vrai si la valeur de v1 est différente de celle de v2
     * @throws IllegalArgumentException si v1 ou v2 n'a pas de valeur
     */
    @Override
    public boolean isSatisfiedBy(Map<Variable, Object> instanciation) {
        if (!instanciation.containsKey(v1) || !instanciation.containsKey(v2)) {
            throw new IllegalArgumentException(
                    "Variable du scope non affectée : " + getScope());
        }
        return !instanciation.get(v1).equals(instanciation.get(v2));
    }

    /** @return une description lisible de la contrainte, par exemple "on0 != on1" */
    @Override
    public String toString() {
        return v1 + " != " + v2;
    }
}
