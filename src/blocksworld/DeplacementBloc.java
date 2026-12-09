package blocksworld;

import java.util.Map;

import modelling.Variable;
import planning.BasicAction;

/**
 * Action du monde des blocs : une action de base (préconditions, effets,
 * coût) à laquelle on ajoute seulement un nom lisible, pour afficher les plans.
 */
public class DeplacementBloc extends BasicAction {

    /** Nom lisible de l'action. */
    private final String name;

    /**
     * @param name nom lisible de l'action (par exemple « déplacer 2 de 1 vers 4 »)
     * @param precondition préconditions de l'action
     * @param effect effets de l'action
     * @param cost coût de l'action
     */
    public DeplacementBloc(String name, Map<Variable, Object> precondition,
                             Map<Variable, Object> effect, int cost) {
        super(precondition, effect, cost);
        this.name = name;
    }

    /** @return le nom lisible de l'action, par exemple « déplacer 2 de 1 vers 4 » */
    @Override
    public String toString() {
        return name;
    }
}
