package planning;

import java.util.HashMap;
import java.util.Map;

import modelling.Variable;

/** Action dont la précondition et l'effet sont des instanciations partielles. */
public class BasicAction implements Action {

    /** Valeurs que doivent avoir certaines variables pour appliquer l'action. */
    private final Map<Variable, Object> precondition;
    /** Nouvelles valeurs données aux variables par l'action. */
    private final Map<Variable, Object> effect;
    /** Coût de l'action. */
    private final int cost;

    /**
     * Crée une action.
     * @param precondition les valeurs que doivent avoir certaines variables pour que l'action soit applicable
     * @param effect les nouvelles valeurs données aux variables par l'action
     * @param cost le coût de l'action
     */
    public BasicAction(Map<Variable, Object> precondition,
                       Map<Variable, Object> effect,
                       int cost) {
        this.precondition = precondition;
        this.effect = effect;
        this.cost = cost;
    }

    /**
     * L'action est applicable si chaque variable de la précondition a la valeur demandée.
     * @param state l'état courant
     * @return vrai si l'action est applicable dans cet état
     */
    @Override
    public boolean isApplicable(Map<Variable, Object> state) {
        for (Variable variable : precondition.keySet()) {
            if (!state.containsKey(variable)
                    || !state.get(variable).equals(precondition.get(variable))) {
                return false;
            }
        }
        return true;
    }

    /**
     * Applique l'action : copie l'état, puis remplace les valeurs des variables de l'effet.
     * @param state l'état courant (il n'est pas modifié)
     * @return le nouvel état obtenu
     */
    @Override
    public Map<Variable, Object> successor(Map<Variable, Object> state) {
        Map<Variable, Object> successor = new HashMap<>(state);
        successor.putAll(effect);
        return successor;
    }

    /** @return le coût de l'action */
    @Override
    public int getCost() {
        return cost;
    }
}
