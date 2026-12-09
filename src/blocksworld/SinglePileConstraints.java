package blocksworld;

import modelling.Constraint;
import modelling.Implication;

import java.util.HashSet;
import java.util.Set;

/**
 * Contraintes optionnelles : configurations n'ayant qu'une seule pile non vide.
 *
 * Deux blocs ne peuvent pas être sur la table dans la même pile (contrainte de base de l'exercice 2).
 * Avoir une seule pile non vide revient donc à avoir au plus un bloc sur la table. Pour chaque couple (b, c), b != c :
 *     on_b ∈ {piles}  =>  on_c ∈ {blocs} \ {c}     (si b est sur la table, c est forcément sur un bloc)
 */
public class SinglePileConstraints {

    /** Le monde des blocs sur lequel portent les contraintes. */
    private final BlocksWorld world;

    /** @param world le monde des blocs (ses variables) */
    public SinglePileConstraints(BlocksWorld world) {
        this.world = world;
    }

    /** @return l'ensemble des contraintes « une seule pile » pour ce monde */
    public Set<Constraint> getConstraints() {
        int n = world.getNbBlocks();
        Set<Constraint> constraints = new HashSet<>();
        for (int b = 0; b < n; b++) {
            for (int c = 0; c < n; c++) {
                if (b != c) {
                    constraints.add(new Implication(world.getOn(b), world.pileCodes(),
                                                    world.getOn(c), world.blockCodes(c)));
                }
            }
        }
        return constraints;
    }
}
