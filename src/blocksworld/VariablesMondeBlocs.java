package blocksworld;

import java.util.HashSet;
import java.util.Set;

import modelling.BooleanVariable;
import modelling.Variable;

/**
 * Variables d'un monde des blocs à n blocs et m piles (exercice 1).
 * <ul>
 *   <li>on_b : position du bloc b ; une valeur b' &gt;= 0 signifie « b est sur
 *       le bloc b' », une valeur -(p+1) signifie « b est sur la table dans la
 *       pile p » ;</li>
 *   <li>fixed_b : vrai si le bloc b est indéplaçable (un bloc est posé dessus) ;</li>
 *   <li>free_p : vrai si la pile p est libre (vide).</li>
 * </ul>
 * Les blocs sont numérotés de 0 à n-1 et les piles de 0 à m-1.
 */
public class VariablesMondeBlocs {

    protected final int nbBlocks;
    protected final int nbStacks;

    // on[b], fixed[b] et free[p] : tableaux, car l'accès se fait par numéro
    protected final Variable[] on;
    protected final BooleanVariable[] fixed;
    protected final BooleanVariable[] free;

    /**
     * Crée les variables d'un monde des blocs.
     * @param nbBlocks nombre de blocs n
     * @param nbStacks nombre de piles m
     */
    public VariablesMondeBlocs(int nbBlocks, int nbStacks) {
        this.nbBlocks = nbBlocks;
        this.nbStacks = nbStacks;
        this.on = new Variable[nbBlocks];
        this.fixed = new BooleanVariable[nbBlocks];
        this.free = new BooleanVariable[nbStacks];

        for (int b = 0; b < nbBlocks; b++) {
            // domaine de on_b : {-m, ..., -1, 0, ..., n-1} \ {b}
            Set<Object> domain = new HashSet<>();
            for (int v = -nbStacks; v < nbBlocks; v++) {
                if (v != b) {
                    domain.add(v);
                }
            }
            on[b] = new Variable("on" + b, domain);
            fixed[b] = new BooleanVariable("fixed" + b);
        }
        for (int p = 0; p < nbStacks; p++) {
            free[p] = new BooleanVariable("free" + p);
        }
    }

    /** @return l'ensemble de toutes les variables (on_b, fixed_b, free_p) */
    public Set<Variable> getVariables() {
        Set<Variable> variables = new HashSet<>();
        for (int b = 0; b < nbBlocks; b++) {
            variables.add(on[b]);
            variables.add(fixed[b]);
        }
        for (int p = 0; p < nbStacks; p++) {
            variables.add(free[p]);
        }
        return variables;
    }

    public Variable getOnVariable(int b) {
        return on[b];
    }

    public BooleanVariable getFixedVariable(int b) {
        return fixed[b];
    }

    public BooleanVariable getFreeVariable(int p) {
        return free[p];
    }

    public int getNbBlocks() {
        return nbBlocks;
    }

    public int getNbStacks() {
        return nbStacks;
    }

    /**
     * Valeur de la variable on_b représentant la pile p.
     * @param p numéro de pile
     * @return -(p+1)
     */
    public static int stackValue(int p) {
        return -(p + 1);
    }
}
