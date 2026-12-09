package modelling;

import java.util.Map;
import java.util.Set;

/** Contrainte portant sur un ensemble de variables. */
public interface Constraint {

    /**
     * Retourne l'ensemble des variables sur lesquelles porte la contrainte.
     * @return l'ensemble des variables de la contrainte
     */
    Set<Variable> getScope();

    /**
     * Indique si l'instanciation donnée satisfait la contrainte.
     * @throws IllegalArgumentException si une variable du scope n'est pas affectée
     * @param instanciation les valeurs des variables
     * @return vrai si la contrainte est satisfaite
     */
    boolean isSatisfiedBy(Map<Variable, Object> instanciation);
}
