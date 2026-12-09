package blocksworld;

import modelling.Constraint;
import modelling.UnaryConstraint;

import java.util.HashSet;
import java.util.Set;

/**
 * Contraintes optionnelles : les piles alternent entre non vides et vides, en commençant par une non vide
 * (piles 0, 2, 4... non vides ; piles 1, 3, 5... vides).
 *
 * Avec nos variables, on exprime cela sur free_p : free_p = false pour p pair, free_p = true pour p impair.
 * Pour une pile impaire, c'est exact : les contraintes de base (on_b = pile p => free_p = false) interdisent
 * alors tout bloc dans p. Pour une pile paire, free_p = false n'oblige pas, à elle seule, la pile à contenir
 * un bloc (limite déjà signalée par l'énoncé) ; c'est vrai pour les instanciations qui respectent le sens
 * « intuitif » de free_p, comme celles produites par BlocksWorld.makeInstance.
 */
public class AlternatingPilesConstraints {

    /** Le monde des blocs sur lequel portent les contraintes. */
    private final BlocksWorld world;

    /** @param world le monde des blocs (ses variables) */
    public AlternatingPilesConstraints(BlocksWorld world) {
        this.world = world;
    }

    /** @return l'ensemble des contraintes « piles alternées » pour ce monde */
    public Set<Constraint> getConstraints() {
        Set<Constraint> constraints = new HashSet<>();
        for (int p = 0; p < world.getNbPiles(); p++) {
            boolean shouldBeFree = (p % 2 == 1);
            constraints.add(new UnaryConstraint(world.getFree(p), Set.of(shouldBeFree)));
        }
        return constraints;
    }
}
