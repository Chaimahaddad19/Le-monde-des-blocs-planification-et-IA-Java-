package blocksworld;

import modelling.Constraint;
import modelling.DifferenceConstraint;
import modelling.Implication;

import java.util.HashSet;
import java.util.Set;

/**
 * Exercice 2 : le monde des blocs avec ses contraintes de base (toutes binaires).
 * Hérite de BlocksWorld (variables) : on l'instancie avec un nombre de blocs et de piles.
 */
public class BlocksWorldConstraints extends BlocksWorld {

    /**
     * Crée le monde des blocs et ses variables.
     * @param nbBlocks le nombre de blocs
     * @param nbPiles le nombre de piles
     */
    public BlocksWorldConstraints(int nbBlocks, int nbPiles) {
        super(nbBlocks, nbPiles);
    }

    /**
     * Ensemble de toutes les contraintes de base d'une configuration valide.
     * @return l'ensemble de ces contraintes
     */
    public Set<Constraint> getConstraints() {
        Set<Constraint> constraints = new HashSet<>();
        constraints.addAll(differentPositions());
        constraints.addAll(blockOnFixes());
        constraints.addAll(pileNotFree());
        return constraints;
    }

    /**
     * Pour chaque couple {b, b'} : on_b != on_b' (pas deux blocs sur le même bloc / dans la même pile).
     * @return l'ensemble de ces contraintes
     */
    private Set<Constraint> differentPositions() {
        Set<Constraint> constraints = new HashSet<>();
        for (int b = 0; b < nbBlocks; b++) {
            for (int other = b + 1; other < nbBlocks; other++) {
                constraints.add(new DifferenceConstraint(on[b], on[other]));
            }
        }
        return constraints;
    }

    /**
     * Pour chaque couple (b, b') : on_b = b'  =>  fixed_b' = true.
     * @return l'ensemble de ces contraintes
     */
    private Set<Constraint> blockOnFixes() {
        Set<Constraint> constraints = new HashSet<>();
        for (int b = 0; b < nbBlocks; b++) {
            for (int under = 0; under < nbBlocks; under++) {
                if (under != b) {
                    constraints.add(new Implication(on[b], Set.of(under), fixed[under], Set.of(true)));
                }
            }
        }
        return constraints;
    }

    /**
     * Pour chaque bloc b et pile p : on_b = -(p+1)  =>  free_p = false.
     * @return l'ensemble de ces contraintes
     */
    private Set<Constraint> pileNotFree() {
        Set<Constraint> constraints = new HashSet<>();
        for (int b = 0; b < nbBlocks; b++) {
            for (int p = 0; p < nbPiles; p++) {
                constraints.add(new Implication(on[b], Set.of(pileCode(p)), free[p], Set.of(false)));
            }
        }
        return constraints;
    }
}
