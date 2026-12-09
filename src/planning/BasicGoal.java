package planning;

import java.util.Map;

import modelling.Variable;

/** But spécifié par une instanciation partielle des variables. */
public class BasicGoal implements Goal {

    /** Valeurs que doivent avoir certaines variables pour que le but soit atteint. */
    private final Map<Variable, Object> instantiation;

    /**
     * Crée un but.
     * @param partialInstantiation les valeurs que doivent avoir certaines variables
     */
    public BasicGoal(Map<Variable, Object> partialInstantiation) {
        this.instantiation = partialInstantiation;
    }

    /**
     * Le but est atteint si chaque variable du but a la valeur demandée dans l'état.
     * @param state l'état à tester
     * @return vrai si l'état satisfait le but
     */
    @Override
    public boolean isSatisfiedBy(Map<Variable, Object> state) {
        for (Variable variable : instantiation.keySet()) {
            if (!state.containsKey(variable)
                    || !state.get(variable).equals(instantiation.get(variable))) {
                return false;
            }
        }
        return true;
    }

    /** @return une description lisible du but, par exemple "Goal{on0=1, fixed1=true}" */
    @Override
    public String toString() {
        return "Goal" + instantiation;
    }
}
