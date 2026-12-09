package blocksworld;

import modelling.Constraint;
import modelling.Implication;

import java.util.HashSet;
import java.util.Set;

/**
 * Exercice 3 : contraintes (Implication) imposant une configuration régulière,
 * c'est-à-dire un écart constant entre blocs consécutifs d'une même pile.
 *
 * Idée : l'écart est constant sur toute la pile ssi il est le même pour chaque triplet de blocs
 * consécutifs (a, b, c) (c sur b, b sur a) : b - a = c - b, soit a = 2b - c.
 * Pour rester binaire, on exprime la contrainte sur le couple (on_c, on_b) :
 *     on_c = b  =>  on_b ∈ {piles} ∪ {2b - c}   (si 2b - c est un bloc valide)
 * Si b est sur la table, il n'y a pas de bloc a en dessous et rien à vérifier.
 */
public class RegularConstraints {

    /** Le monde des blocs sur lequel portent les contraintes. */
    private final BlocksWorld world;

    /** @param world le monde des blocs (ses variables) */
    public RegularConstraints(BlocksWorld world) {
        this.world = world;
    }

    /** @return l'ensemble des contraintes de régularité pour ce monde */
    public Set<Constraint> getConstraints() {
        int n = world.getNbBlocks();
        Set<Constraint> constraints = new HashSet<>();
        for (int c = 0; c < n; c++) {
            for (int b = 0; b < n; b++) {
                if (b == c) {
                    continue;
                }
                Set<Object> allowedUnderB = world.pileCodes();   // b sur la table : OK
                int a = 2 * b - c;                               // seul bloc qui respecte l'écart
                if (a >= 0 && a < n) {
                    allowedUnderB.add(a);
                }
                constraints.add(new Implication(world.getOn(c), Set.of(b), world.getOn(b), allowedUnderB));
            }
        }
        return constraints;
    }
}
