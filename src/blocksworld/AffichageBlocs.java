package blocksworld;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import javax.swing.JFrame;

import bwui.BWComponent;
import bwui.BWIntegerGUI;
import modelling.Variable;
import planning.Action;

/**
 * Affichage des états du monde des blocs : en texte (liste de piles) et
 * graphiquement avec la bibliothèque blocksworld fournie (simulation d'un plan).
 */
public class AffichageBlocs {

    /**
     * Retrouve la liste des piles d'un état (indice 0 = bloc du bas).
     * Contrairement à getStacks() de la bibliothèque, cette méthode garde les numéros
     * de pile et les piles vides : on voit ainsi exactement l'effet de chaque action.
     * @param world le monde des blocs
     * @param state un état complet et non circulaire
     * @return la liste des piles, dans l'ordre des numéros de pile
     */
    public static List<List<Integer>> toStacks(BlocksWorld world, Map<Variable, Object> state) {
        int n = world.getNbBlocks();
        // above[b] = bloc posé sur b (-1 si aucun) ; bottom[p] = bloc du bas de p (-1 si vide)
        int[] above = new int[n];
        int[] bottom = new int[world.getNbPiles()];
        for (int b = 0; b < n; b++) {
            above[b] = -1;
        }
        for (int p = 0; p < world.getNbPiles(); p++) {
            bottom[p] = -1;
        }
        for (int b = 0; b < n; b++) {
            int under = (Integer) state.get(world.getOn(b));
            if (under >= 0) {
                above[under] = b;
            } else {
                bottom[-under - 1] = b;
            }
        }
        List<List<Integer>> stacks = new ArrayList<>();
        for (int p = 0; p < world.getNbPiles(); p++) {
            List<Integer> stack = new ArrayList<>();
            for (int b = bottom[p]; b != -1; b = above[b]) {
                stack.add(b);
            }
            stacks.add(stack);
        }
        return stacks;
    }

    /**
     * @return une représentation textuelle d'un état, par exemple « [[0, 1], [], [2]] »
     * @param world le monde des blocs
     * @param state un état complet
     */
    public static String toText(BlocksWorld world, Map<Variable, Object> state) {
        return toStacks(world, state).toString();
    }

    /**
     * Simule graphiquement un plan : affiche l'état initial puis applique une
     * action par seconde (code de la partie 5 de l'énoncé).
     * @param world le monde des blocs
     * @param init l'état initial
     * @param plan le plan à rejouer
     * @param title le titre de la fenêtre
     */
    public static void simulate(BlocksWorld world, Map<Variable, Object> init,
                                List<Action> plan, String title) {
        BWIntegerGUI gui = new BWIntegerGUI(world.getNbBlocks());
        JFrame frame = new JFrame(title);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);   // fermer la fenêtre arrête le programme
        Map<Variable, Object> state = init;
        BWComponent<Integer> component = gui.getComponent(world.toBWState(state));
        frame.add(component);
        frame.pack();
        frame.setVisible(true);

        for (Action a : plan) {
            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
            state = a.successor(state);
            component.setState(world.toBWState(state));
        }
        System.out.println("Simulation of plan: done.");

        // on laisse l'état final affiché 3 secondes, puis on ferme la fenêtre :
        // le programme se termine alors tout seul
        try {
            Thread.sleep(3000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        frame.dispose();
    }
}
