package blocksworld;

import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import modelling.Variable;
import planning.Action;

/**
 * Monde des blocs vu comme un problème de planification (exercice 6) :
 * fournit toutes les actions de déplacement d'un bloc, ainsi qu'une méthode
 * construisant un but à partir d'une liste de piles. L'état initial est construit
 * avec makeInstance, héritée de BlocksWorld (exercice 1).
 *
 * Chaque action a trois préconditions et trois effets atomiques, et un coût de 1
 * (on cherche donc à minimiser le nombre de déplacements).
 */
public class ActionsMondeBlocs extends BlocksWorld {

    /** Coût de chaque déplacement de bloc. */
    public static final int COST = 1;

    /**
     * @param nbBlocks nombre de blocs
     * @param nbPiles nombre de piles
     */
    public ActionsMondeBlocs(int nbBlocks, int nbPiles) {
        super(nbBlocks, nbPiles);
    }

    /**
     * Construit toutes les actions, pour toutes les combinaisons de blocs et de piles.
     * Nombre d'actions : n(n-1)(n-2) + n(n-1)m + nm(n-1) + nm(m-1).
     * @return l'ensemble des actions (toujours dans le même ordre)
     */
    public Set<Action> getActions() {
        // LinkedHashSet : ordre d'itération fixe, donc résultats reproductibles (DFS surtout)
        Set<Action> actions = new LinkedHashSet<>();
        for (int b = 0; b < nbBlocks; b++) {
            for (int b1 = 0; b1 < nbBlocks; b1++) {
                if (b1 == b) {
                    continue;
                }
                // type 1 : b, du dessus de b1 vers le dessus de b2
                for (int b2 = 0; b2 < nbBlocks; b2++) {
                    if (b2 != b && b2 != b1) {
                        actions.add(moveFromBlockToBlock(b, b1, b2));
                    }
                }
                // type 2 : b, du dessus de b1 vers la pile vide p
                for (int p = 0; p < nbPiles; p++) {
                    actions.add(moveFromBlockToStack(b, b1, p));
                }
            }
            for (int p = 0; p < nbPiles; p++) {
                // type 3 : b, du dessous de la pile p vers le dessus de b1
                for (int b1 = 0; b1 < nbBlocks; b1++) {
                    if (b1 != b) {
                        actions.add(moveFromStackToBlock(b, p, b1));
                    }
                }
                // type 4 : b, du dessous de la pile p vers la pile vide p2
                for (int p2 = 0; p2 < nbPiles; p2++) {
                    if (p2 != p) {
                        actions.add(moveFromStackToStack(b, p, p2));
                    }
                }
            }
        }
        return actions;
    }

    /**
     * Type 1 : déplacer b du dessus de b1 vers le dessus de b2.
     * @param b le bloc déplacé
     * @param b1 le bloc sur lequel b est posé
     * @param b2 le bloc sur lequel on pose b
     * @return l'action correspondante
     */
    private Action moveFromBlockToBlock(int b, int b1, int b2) {
        Map<Variable, Object> pre = new HashMap<>();
        pre.put(on[b], b1);          // b est sur b1
        pre.put(fixed[b], false);    // b est déplaçable
        pre.put(fixed[b2], false);   // la destination b2 est libre
        Map<Variable, Object> eff = new HashMap<>();
        eff.put(on[b], b2);          // b est maintenant sur b2
        eff.put(fixed[b1], false);   // b1 est libéré
        eff.put(fixed[b2], true);    // b2 est maintenant couvert
        return new DeplacementBloc("déplacer " + b + " de " + b1 + " vers " + b2, pre, eff, COST);
    }

    /**
     * Type 2 : déplacer b du dessus de b1 vers la pile vide p.
     * @param b le bloc déplacé
     * @param b1 le bloc sur lequel b est posé
     * @param p la pile vide de destination
     * @return l'action correspondante
     */
    private Action moveFromBlockToStack(int b, int b1, int p) {
        Map<Variable, Object> pre = new HashMap<>();
        pre.put(on[b], b1);
        pre.put(fixed[b], false);
        pre.put(free[p], true);      // la pile p est vide
        Map<Variable, Object> eff = new HashMap<>();
        eff.put(on[b], pileCode(p));
        eff.put(fixed[b1], false);
        eff.put(free[p], false);     // la pile p n'est plus vide
        return new DeplacementBloc("déplacer " + b + " de " + b1 + " vers la pile " + p, pre, eff, COST);
    }

    /**
     * Type 3 : déplacer b du bas de la pile p vers le dessus de b1.
     * @param b le bloc déplacé (seul dans sa pile)
     * @param p la pile de départ
     * @param b1 le bloc sur lequel on pose b
     * @return l'action correspondante
     */
    private Action moveFromStackToBlock(int b, int p, int b1) {
        Map<Variable, Object> pre = new HashMap<>();
        pre.put(on[b], pileCode(p));
        pre.put(fixed[b], false);
        pre.put(fixed[b1], false);
        Map<Variable, Object> eff = new HashMap<>();
        eff.put(on[b], b1);
        eff.put(free[p], true);      // b était seul dans p : p devient vide
        eff.put(fixed[b1], true);
        return new DeplacementBloc("déplacer " + b + " de la pile " + p + " vers " + b1, pre, eff, COST);
    }

    /**
     * Type 4 : déplacer b du bas de la pile p vers la pile vide p2.
     * @param b le bloc déplacé (seul dans sa pile)
     * @param p la pile de départ
     * @param p2 la pile vide de destination
     * @return l'action correspondante
     */
    private Action moveFromStackToStack(int b, int p, int p2) {
        Map<Variable, Object> pre = new HashMap<>();
        pre.put(on[b], pileCode(p));
        pre.put(fixed[b], false);
        pre.put(free[p2], true);
        Map<Variable, Object> eff = new HashMap<>();
        eff.put(on[b], pileCode(p2));
        eff.put(free[p], true);
        eff.put(free[p2], false);
        return new DeplacementBloc("déplacer " + b + " de la pile " + p + " vers la pile " + p2, pre, eff, COST);
    }

    /**
     * Construit un but à partir d'une configuration complète, en ne gardant que les
     * variables on_b (les variables fixed_b et free_p s'en déduisent).
     * Réutilise makeInstance de BlocksWorld au lieu de refaire le même calcul.
     * @param stacks la pile p est stacks.get(p) ; l'indice 0 est le bloc du bas
     * @return l'instanciation des variables on_b de cette configuration
     */
    public Map<Variable, Object> getGoal(List<List<Integer>> stacks) {
        Map<Variable, Object> instance = makeInstance(stacks);
        Map<Variable, Object> goal = new HashMap<>();
        for (int b = 0; b < nbBlocks; b++) {
            goal.put(on[b], instance.get(on[b]));
        }
        return goal;
    }
}
