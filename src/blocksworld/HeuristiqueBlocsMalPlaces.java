package blocksworld;

import java.util.Map;

import modelling.Variable;
import planning.Heuristic;

/**
 * Heuristique h1 : nombre de blocs mal placés, c'est-à-dire de blocs b dont la
 * variable on_b est spécifiée dans le but et n'a pas la valeur demandée.
 *
 * Admissible : une action ne modifie la variable on que d'un seul bloc et coûte 1,
 * donc il faut au moins une action (coût au moins 1) par bloc mal placé.
 */
public class HeuristiqueBlocsMalPlaces implements Heuristic {

    /** Le monde des blocs (pour accéder aux variables on_b). */
    private final BlocksWorld world;
    /** Le but (instanciation partielle). */
    private final Map<Variable, Object> goal;

    /**
     * @param world le monde des blocs (pour accéder aux variables on_b)
     * @param goal le but (instanciation partielle)
     */
    public HeuristiqueBlocsMalPlaces(BlocksWorld world, Map<Variable, Object> goal) {
        this.world = world;
        this.goal = goal;
    }

    /**
     * Compte les blocs mal placés.
     * @param state l'état courant
     * @return le nombre de blocs mal placés
     */
    @Override
    public float estimate(Map<Variable, Object> state) {
        int count = 0;
        for (int b = 0; b < world.getNbBlocks(); b++) {
            if (isMisplaced(world, goal, state, b)) {
                count++;
            }
        }
        return count;
    }

    /**
     * @return vrai si on_b est spécifiée dans le but et diffère de sa valeur dans l'état
     * @param world le monde des blocs
     * @param goal le but
     * @param state l'état courant
     * @param b un numéro de bloc
     */
    static boolean isMisplaced(BlocksWorld world, Map<Variable, Object> goal,
                               Map<Variable, Object> state, int b) {
        Variable onB = world.getOn(b);
        return goal.containsKey(onB) && !goal.get(onB).equals(state.get(onB));
    }
}
