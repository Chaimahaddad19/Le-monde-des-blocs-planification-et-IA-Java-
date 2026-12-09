package blocksworld;

import bwmodel.BWState;
import bwui.BWComponent;
import bwui.BWIntegerGUI;
import cp.BacktrackSolver;
import cp.DomainSizeVariableHeuristic;
import cp.HeuristicMACSolver;
import cp.MACSolver;
import cp.NbConstraintsVariableHeuristic;
import cp.RandomValueHeuristic;
import cp.Solver;
import modelling.Constraint;
import modelling.Variable;

import javax.swing.JFrame;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Random;
import java.util.Set;

/**
 * Exercices 9 et 10 : on pose le monde des blocs comme un CSP (variables et contraintes de la partie 1),
 * on lance tous les solveurs du package cp (TP solveurs) et on affiche, pour chacun,
 * son temps de calcul et la solution trouvée (s'il en existe une).
 *
 * Utilisation : java blocksworld.CSPDemo        (affichage texte)
 *               java blocksworld.CSPDemo gui    (en plus, une fenêtre par problème avec la 1re solution)
 */
public class CSPDemo {

    /**
     * Résout plusieurs problèmes (régulière, croissante, combinaisons) avec tous les solveurs.
     * @param args "gui" pour afficher aussi chaque solution dans une fenêtre
     */
    public static void main(String[] args) {
        boolean gui = args.length > 0 && args[0].equals("gui");

        // Un monde de 6 blocs et 3 piles pour tous les problèmes
        BlocksWorldConstraints world = new BlocksWorldConstraints(6, 3);
        Set<Constraint> base = world.getConstraints();
        Set<Constraint> regular = new RegularConstraints(world).getConstraints();
        Set<Constraint> increasing = new IncreasingConstraints(world).getConstraints();

        // ---------- Exercice 9 : contraintes « configuration régulière » ----------
        run("Ex. 9 : régulière", world, gui, base, regular);

        // ---------- Exercice 10 : autres combinaisons ----------
        run("Ex. 10 : croissante", world, gui, base, increasing);
        run("Ex. 10 : régulière + croissante", world, gui, base, regular, increasing);

        // Contraintes optionnelles de la partie 1.
        // « Une seule pile » seule autorise des cycles : on y ajoute « croissante » pour les exclure.
        run("Ex. 10 : une seule pile + croissante", world, gui,
                base, new SinglePileConstraints(world).getConstraints(), increasing);
        // « Piles alternées » (piles 0 et 2 non vides, pile 1 vide) + « régulière » pour exclure les cycles.
        run("Ex. 10 : piles alternées + régulière", world, gui,
                base, new AlternatingPilesConstraints(world).getConstraints(), regular);
    }

    /**
     * Pose le CSP formé par l'union des familles de contraintes, le résout avec chaque solveur et affiche tout.
     * @param title le titre du problème
     * @param world le monde des blocs
     * @param gui vrai pour afficher la solution dans une fenêtre
     * @param families les familles de contraintes à réunir
     */
    @SafeVarargs
    private static void run(String title, BlocksWorld world, boolean gui, Set<Constraint>... families) {
        Set<Variable> variables = world.getVariables();
        Set<Constraint> constraints = new HashSet<>();
        for (Set<Constraint> family : families) {
            constraints.addAll(family);
        }

        System.out.println("=== " + title + " (" + world.getNbBlocks() + " blocs, " + world.getNbPiles()
                + " piles, " + variables.size() + " variables, " + constraints.size() + " contraintes)");

        // Tous les solveurs du TP : Backtrack, MAC, et MAC avec heuristiques (graine fixée = résultats reproductibles)
        Map<String, Solver> solvers = new LinkedHashMap<>();
        solvers.put("Backtrack", new BacktrackSolver(variables, constraints));
        solvers.put("MAC", new MACSolver(variables, constraints));
        solvers.put("MAC + domaine min + aléa", new HeuristicMACSolver(variables, constraints,
                new DomainSizeVariableHeuristic(false), new RandomValueHeuristic(new Random(1))));
        solvers.put("MAC + plus de contraintes + aléa", new HeuristicMACSolver(variables, constraints,
                new NbConstraintsVariableHeuristic(constraints, true), new RandomValueHeuristic(new Random(1))));

        Map<Variable, Object> firstSolution = null;
        for (Map.Entry<String, Solver> entry : solvers.entrySet()) {
            long start = System.nanoTime();
            Map<Variable, Object> solution = entry.getValue().solve();
            double ms = (System.nanoTime() - start) / 1e6;

            System.out.printf("  %-33s %9.2f ms  ", entry.getKey(), ms);
            if (solution == null) {
                System.out.println("pas de solution");
            } else {
                System.out.println(describe(world, solution));
                if (firstSolution == null) {
                    firstSolution = solution;
                }
            }
        }
        if (gui && firstSolution != null) {
            show(title, world, firstSolution);
        }
        System.out.println();
    }

    /**
     * @param world le monde des blocs
     * @param solution une solution trouvée par un solveur
     * @return le texte des piles, ou un message si la solution est circulaire
     */
    private static String describe(BlocksWorld world, Map<Variable, Object> solution) {
        try {
            BWState<Integer> state = world.toBWState(solution);
            return "piles (bas -> haut) : " + state.getStacks();
        } catch (IllegalStateException e) {
            return "solution circulaire (non représentable)";
        }
    }

    /**
     * Affiche la solution dans une fenêtre (bibliothèque blocksworld, partie 5 de l'énoncé).
     * @param title le titre de la fenêtre
     * @param world le monde des blocs
     * @param solution la solution à afficher
     */
    private static void show(String title, BlocksWorld world, Map<Variable, Object> solution) {
        BWIntegerGUI gui = new BWIntegerGUI(world.getNbBlocks());
        JFrame frame = new JFrame(title);
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);   // le programme s'arrête quand toutes les fenêtres sont fermées
        BWComponent<Integer> component = gui.getComponent(world.toBWState(solution));
        frame.add(component);
        frame.pack();
        frame.setVisible(true);
    }
}
