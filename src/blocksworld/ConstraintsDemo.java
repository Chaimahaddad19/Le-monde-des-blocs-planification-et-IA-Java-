package blocksworld;

import modelling.Constraint;
import modelling.Variable;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Exercice 5 : démonstration des contraintes de la partie 1 sur quelques configurations. */
public class ConstraintsDemo {

    /**
     * Teste plusieurs configurations avec chaque famille de contraintes et affiche les résultats.
     * @param args non utilisés
     */
    public static void main(String[] args) {
        // Exemple de l'énoncé : piles (1,3,5,7) (8,4,0) (2,9) (6) -> 10 blocs, 5 piles (une vide)
        test(10, 5, "énoncé (1,3,5,7)(8,4,0)(2,9)(6)", List.of(List.of(1, 3, 5, 7), List.of(8, 4, 0), List.of(2, 9), List.of(6)));
        test(4, 3, "(0,1,3)(2)", List.of(List.of(0, 1, 3), List.of(2)));
        test(4, 3, "(0,1,2)(3)", List.of(List.of(0, 1, 2), List.of(3)));
        test(3, 3, "(2,0,1)", List.of(List.of(2, 0, 1)));
        test(3, 3, "(0,1,2) seule pile", List.of(List.of(0, 1, 2)));
        test(3, 3, "(0,1)()(2) alternée", List.of(List.of(0, 1), List.of(), List.of(2)));

        circularExample();
    }

    /**
     * Construit une configuration à partir de ses piles, puis affiche les contraintes qu'elle respecte.
     * @param n le nombre de blocs
     * @param m le nombre de piles
     * @param name le nom affiché de la configuration
     * @param piles les piles (le bloc du bas en premier)
     */
    private static void test(int n, int m, String name, List<List<Integer>> piles) {
        BlocksWorldConstraints world = new BlocksWorldConstraints(n, m);
        print(name, world, world.makeInstance(piles));
    }

    /**
     * Teste la boucle 0 sur 1, 1 sur 2, 2 sur 0 : elle respecte les contraintes de base,
     * mais ce n'est pas une vraie configuration.
     */
    private static void circularExample() {
        BlocksWorldConstraints world = new BlocksWorldConstraints(3, 2);
        Map<Variable, Object> instance = new HashMap<>();
        instance.put(world.getOn(0), 1);
        instance.put(world.getOn(1), 2);
        instance.put(world.getOn(2), 0);
        for (int b = 0; b < 3; b++) {
            instance.put(world.getFixed(b), true);
        }
        for (int p = 0; p < 2; p++) {
            instance.put(world.getFree(p), true);
        }
        print("circulaire (0 sur 1, 1 sur 2, 2 sur 0)", world, instance);
    }

    /**
     * Affiche, pour une instanciation, si elle satisfait chaque famille de contraintes.
     * @param name le nom affiché de la configuration
     * @param world le monde des blocs
     * @param instance l'instanciation à tester
     */
    private static void print(String name, BlocksWorldConstraints world, Map<Variable, Object> instance) {
        Map<String, Set<Constraint>> families = new LinkedHashMap<>();
        families.put("base", world.getConstraints());
        families.put("régulière", new RegularConstraints(world).getConstraints());
        families.put("croissante", new IncreasingConstraints(world).getConstraints());
        families.put("une seule pile", new SinglePileConstraints(world).getConstraints());
        families.put("piles alternées", new AlternatingPilesConstraints(world).getConstraints());

        System.out.println("Configuration " + name);
        for (Map.Entry<String, Set<Constraint>> family : families.entrySet()) {
            System.out.printf("  %-16s : %s%n", family.getKey(), satisfies(instance, family.getValue()));
        }
    }

    /**
     * @param instance une instanciation complète
     * @param constraints un ensemble de contraintes
     * @return vrai si l'instanciation satisfait toutes les contraintes
     */
    private static boolean satisfies(Map<Variable, Object> instance, Set<Constraint> constraints) {
        for (Constraint c : constraints) {
            if (!c.isSatisfiedBy(instance)) {
                return false;
            }
        }
        return true;
    }
}
