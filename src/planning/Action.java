package planning;

import java.util.Map;

import modelling.Variable;

/** Action applicable dans un état, produisant un nouvel état. */
public interface Action {

    /**
     * Indique si l'action est applicable dans l'état donné.
     * @param state l'état courant
     * @return vrai si l'action est applicable
     */
    boolean isApplicable(Map<Variable, Object> state);

    /**
     * Retourne le nouvel état (nouvelle instance) obtenu en appliquant l'action.
     * @param state l'état courant (il n'est pas modifié)
     * @return le nouvel état
     */
    Map<Variable, Object> successor(Map<Variable, Object> state);

    /**
     * Retourne le coût de l'action.
     * @return le coût de l'action
     */
    int getCost();
}
