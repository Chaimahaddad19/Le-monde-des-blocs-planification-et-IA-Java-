package modelling;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/** Contrainte de la forme v dans S : la variable doit prendre une des valeurs de S. */
public class UnaryConstraint implements Constraint {

    /** La variable concernée. */
    private final Variable variable;
    /** Les valeurs autorisées. */
    private final Set<Object> valeurs;

    /**
     * Crée la contrainte v dans S.
     * @param variable la variable concernée
     * @param valeurs les valeurs autorisées
     */
    public UnaryConstraint(Variable variable, Set<Object> valeurs) {
        this.variable = variable;
        this.valeurs = valeurs;
    }

    /** @return l'ensemble des variables concernées par la contrainte */
    @Override
    public Set<Variable> getScope() {
        Set<Variable> scope = new HashSet<>();
        scope.add(variable);
        return scope;
    }

    /**
     * Vérifie que la variable a une valeur autorisée.
     * @param instanciation les valeurs des variables
     * @return vrai si la valeur de la variable est dans S
     * @throws IllegalArgumentException si la variable n'a pas de valeur
     */
    @Override
    public boolean isSatisfiedBy(Map<Variable, Object> instanciation) {
        if (!instanciation.containsKey(variable)) {
            throw new IllegalArgumentException(
                    "Variable du scope non affectée : " + variable);
        }
        return valeurs.contains(instanciation.get(variable));
    }

    /** @return une description lisible de la contrainte, par exemple "on0 in [-1, -2]" */
    @Override
    public String toString() {
        return variable + " in " + valeurs;
    }
}
