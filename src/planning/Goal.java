package planning;

import java.util.Map;

import modelling.Variable;

/** But à atteindre dans un problème de planification. */
public interface Goal {

    /**
     * Indique si l'état donné satisfait le but.
     * @param state l'état à tester
     * @return vrai si l'état satisfait le but
     */
    boolean isSatisfiedBy(Map<Variable, Object> state);
}
