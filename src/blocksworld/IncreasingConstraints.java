package blocksworld;

import modelling.Constraint;
import modelling.UnaryConstraint;

import java.util.HashSet;
import java.util.Set;

/**
 * Exercice 4 : contraintes imposant une configuration croissante :
 * un bloc b ne peut être posé que sur la table ou sur un bloc de numéro plus petit.
 * Pour chaque bloc b : on_b ∈ {piles} ∪ {0, ..., b-1}.
 */
public class IncreasingConstraints {

    /** Le monde des blocs sur lequel portent les contraintes. */
    private final BlocksWorld world;

    /** @param world le monde des blocs (ses variables) */
    public IncreasingConstraints(BlocksWorld world) {
        this.world = world;
    }

    /** @return l'ensemble des contraintes de croissance pour ce monde */
    public Set<Constraint> getConstraints() {
        Set<Constraint> constraints = new HashSet<>();
        for (int b = 0; b < world.getNbBlocks(); b++) {
            Set<Object> allowed = world.pileCodes();
            for (int under = 0; under < b; under++) {
                allowed.add(under);
            }
            constraints.add(new UnaryConstraint(world.getOn(b), allowed));
        }
        return constraints;
    }
}
