package blocksworld;

import java.util.Map;

import modelling.Variable;
import planning.Heuristic;

/**
 * Heuristique h2 : nombre de blocs qui devront forcément être déplacés au moins
 * une fois. Un bloc b doit être déplacé s'il est mal placé, ou s'il est posé
 * (directement ou non) sur un bloc mal placé : pour déplacer un bloc, il faut
 * d'abord enlever tout ce qui est au-dessus.
 *
 * Admissible : chaque action déplace un seul bloc et coûte 1.
 * Plus informée que h1 : tout bloc mal placé est compté
 */
public class HeuristiqueBlocsADeplacer implements Heuristic {

    /** Le monde des blocs (pour accéder aux variables on_b). */
    private final BlocksWorld world;
    /** Le but (instanciation partielle). */
    private final Map<Variable, Object> goal;

    /**
     * @param world le monde des blocs (pour accéder aux variables on_b)
     * @param goal le but (instanciation partielle)
     */
    public HeuristiqueBlocsADeplacer(BlocksWorld world, Map<Variable, Object> goal) {
        this.world = world;
        this.goal = goal;
    }

    /**
     * Compte les blocs qui devront bouger au moins une fois.
     * @param state l'état courant
     * @return le nombre de blocs à déplacer
     */
    @Override
    public float estimate(Map<Variable, Object> state) {
        int count = 0;
        for (int b = 0; b < world.getNbBlocks(); b++) {
            if (mustMove(state, b)) {
                count++;
            }
        }
        return count;
    }

    /**
     * On descend la pile depuis le bloc b jusqu'à la table : si on rencontre un
     * bloc mal placé (b lui-même compris), alors b devra être déplacé.
     * @param state l'état courant
     * @param b un numéro de bloc
     * @return vrai si le bloc b devra être déplacé
     */
    private boolean mustMove(Map<Variable, Object> state, int b) {
        int current = b;
        while (current >= 0) {   // une valeur négative représente une pile (la table)
            if (HeuristiqueBlocsMalPlaces.isMisplaced(world, goal, state, current)) {
                return true;
            }
            current = (Integer) state.get(world.getOn(current));   // bloc juste en dessous
        }
        return false;
    }
}
