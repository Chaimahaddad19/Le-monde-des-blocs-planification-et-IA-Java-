package blocksworld;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import modelling.BooleanVariable;

/**
 * Variables booléennes du monde des blocs, issues de la « propositionnalisation »
 * des variables on_b, fixed_b et free_p (exercice 11) :
 * <ul>
 *   <li>on(b,b') : vrai si le bloc b est directement sur le bloc b' (b != b') ;</li>
 *   <li>on-table(b,p) : vrai si le bloc b est sur la table dans la pile p ;</li>
 *   <li>fixed(b) : vrai si un bloc est posé sur b ;</li>
 *   <li>free(p) : vrai si la pile p est vide.</li>
 * </ul>
 * Un état (liste de piles) est traduit en une instance : l'ensemble des
 * variables qui valent vrai dans cet état.
 */
public class VariablesBooleennesBlocs {

    /** Nombre de blocs n (numérotés de 0 à n-1). */
    private final int nbBlocks;
    /** Nombre de piles m (numérotées de 0 à m-1). */
    private final int nbPiles;

    /** on[b][b2] est la variable on(b,b2) : vrai si le bloc b est directement sur le bloc b2 (la case on[b][b] reste vide). */
    private final BooleanVariable[][] on;
    /** onTable[b][p] est la variable on-table(b,p) : vrai si le bloc b est en bas de la pile p. */
    private final BooleanVariable[][] onTable;
    /** fixed[b] est la variable fixed(b) : vrai si un bloc est posé sur le bloc b. */
    private final BooleanVariable[] fixed;
    /** free[p] est la variable free(p) : vrai si la pile p est vide. */
    private final BooleanVariable[] free;

    /**
     * Crée toutes les variables booléennes.
     * @param nbBlocks nombre de blocs n
     * @param nbPiles nombre de piles m
     */
    public VariablesBooleennesBlocs(int nbBlocks, int nbPiles) {
        this.nbBlocks = nbBlocks;
        this.nbPiles = nbPiles;
        this.on = new BooleanVariable[nbBlocks][nbBlocks];
        this.onTable = new BooleanVariable[nbBlocks][nbPiles];
        this.fixed = new BooleanVariable[nbBlocks];
        this.free = new BooleanVariable[nbPiles];

        for (int b = 0; b < nbBlocks; b++) {
            for (int b2 = 0; b2 < nbBlocks; b2++) {
                if (b != b2) {   // un bloc ne peut pas être sur lui-même
                    on[b][b2] = new BooleanVariable("on(" + b + "," + b2 + ")");
                }
            }
            for (int p = 0; p < nbPiles; p++) {
                onTable[b][p] = new BooleanVariable("on-table(" + b + "," + p + ")");
            }
            fixed[b] = new BooleanVariable("fixed(" + b + ")");
        }
        for (int p = 0; p < nbPiles; p++) {
            free[p] = new BooleanVariable("free(" + p + ")");
        }
    }

    /**
     * @return l'ensemble de toutes les variables booléennes :
     *         n(n-1) + nm + n + m variables
     */
    public Set<BooleanVariable> getVariables() {
        Set<BooleanVariable> variables = new HashSet<>();
        for (int b = 0; b < nbBlocks; b++) {
            for (int b2 = 0; b2 < nbBlocks; b2++) {
                if (b != b2) {
                    variables.add(on[b][b2]);
                }
            }
            for (int p = 0; p < nbPiles; p++) {
                variables.add(onTable[b][p]);
            }
            variables.add(fixed[b]);
        }
        for (int p = 0; p < nbPiles; p++) {
            variables.add(free[p]);
        }
        return variables;
    }

    /**
     * Traduit un état en instance, avec la signification intuitive de fixed et free :
     * fixed(b) est vrai pour tous les blocs sauf ceux en haut d'une pile, et free(p)
     * est vrai exactement pour les piles vides.
     * @param state la pile p est state.get(p) ; l'indice 0 est le bloc du bas
     * @return l'ensemble des variables qui valent vrai dans cet état
     */
    public Set<BooleanVariable> getInstance(List<List<Integer>> state) {
        Set<BooleanVariable> instance = new HashSet<>();
        for (int p = 0; p < state.size(); p++) {
            List<Integer> stack = state.get(p);
            if (stack.isEmpty()) {
                instance.add(free[p]);
            }
            for (int i = 0; i < stack.size(); i++) {
                int b = stack.get(i);
                if (i == 0) {
                    instance.add(onTable[b][p]);               // bloc du bas de la pile p
                } else {
                    instance.add(on[b][stack.get(i - 1)]);     // sur le bloc précédent
                }
                if (i < stack.size() - 1) {
                    instance.add(fixed[b]);                    // un bloc est posé sur b
                }
            }
        }
        return instance;
    }
}
