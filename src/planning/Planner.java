package planning;

import java.util.List;
import java.util.Map;
import java.util.Set;

import modelling.Variable;

/** Planificateur dédié à un triplet (état initial, actions, but). */
public interface Planner {

    /**
     * Retourne l'état initial.
     * @return l'état initial
     */
    Map<Variable, Object> getInitialState();

    /**
     * Retourne l'ensemble des actions.
     * @return l'ensemble des actions
     */
    Set<Action> getActions();

    /**
     * Retourne le but.
     * @return le but
     */
    Goal getGoal();

    /**
     * Retourne un plan, ou null s'il n'y en a pas.
     * @return la liste des actions du plan, ou null s'il n'y en a pas
     */
    List<Action> plan();
}
