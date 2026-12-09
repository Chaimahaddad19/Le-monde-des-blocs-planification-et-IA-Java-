package modelling;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Contrainte de la forme (v1 dans S1) -> (v2 dans S2) :
 * si v1 prend une valeur de S1, alors v2 doit prendre une valeur de S2.
 */
public class Implication implements Constraint {

    /** Variable de la condition. */
    private final Variable v1;
    /** Valeurs de v1 qui déclenchent la contrainte. */
    private final Set<Object> s1;
    /** Variable de la conclusion. */
    private final Variable v2;
    /** Valeurs autorisées pour v2 quand v1 est dans s1. */
    private final Set<Object> s2;

    /**
     * Crée la contrainte (v1 dans S1) -> (v2 dans S2).
     * @param v1 la variable de la condition
     * @param s1 les valeurs de v1 qui déclenchent la contrainte
     * @param v2 la variable de la conclusion
     * @param s2 les valeurs autorisées pour v2 dans ce cas
     */
    public Implication(Variable v1, Set<Object> s1,
                       Variable v2, Set<Object> s2) {
        this.v1 = v1;
        this.s1 = s1;
        this.v2 = v2;
        this.s2 = s2;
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
     * Vérifie l'implication : si v1 est dans S1, alors v2 doit être dans S2.
     * @param instanciation les valeurs des variables
     * @return vrai si la contrainte est respectée
     * @throws IllegalArgumentException si v1 ou v2 n'a pas de valeur
     */
    @Override
    public boolean isSatisfiedBy(Map<Variable, Object> instanciation) {
        if (!instanciation.containsKey(v1) || !instanciation.containsKey(v2)) {
            throw new IllegalArgumentException(
                    "Variable du scope non affectée : " + getScope());
        }

        // Si v1 n'est pas dans S1, l'implication est vraie
        if (!s1.contains(instanciation.get(v1))) {
            return true;
        }
        // Sinon, v2 doit être dans S2
        return s2.contains(instanciation.get(v2));
    }

    /** @return une description lisible de la contrainte, par exemple "(on0 in [1]) -> (fixed1 in [true])" */
    @Override
    public String toString() {
        return "(" + v1 + " in " + s1 + ") -> (" + v2 + " in " + s2 + ")";
    }
}
