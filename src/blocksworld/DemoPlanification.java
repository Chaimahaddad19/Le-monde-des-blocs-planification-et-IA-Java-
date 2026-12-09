package blocksworld;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import modelling.Variable;
import planning.AStarPlanner;
import planning.Action;
import planning.BFSPlanner;
import planning.BasicGoal;
import planning.DFSPlanner;
import planning.DijkstraPlanner;
import planning.Goal;

/**
 * Démonstration de la planification dans le monde des blocs (exercice 8).
 * Pour chaque exemple, lance DFS, BFS, Dijkstra et A* (avec les deux heuristiques)
 * et affiche le temps de calcul, le nombre de nœuds explorés et le plan trouvé.
 *
 * Utilisation : java blocksworld.DemoPlanification [gui]
 * (avec l'argument « gui », le plan trouvé par A* au premier exemple est simulé
 * graphiquement).
 */
public class DemoPlanification {

    /**
     * Lance tous les planificateurs sur 4 exemples et affiche les résultats.
     * @param args "gui" pour simuler graphiquement le plan de l'exemple 1
     */
    public static void main(String[] args) {
        boolean gui = args.length > 0 && args[0].equals("gui");

        // ---------- Exemple 1 : but totalement spécifié ----------
        ActionsMondeBlocs world1 = new ActionsMondeBlocs(4, 3);
        Map<Variable, Object> init1 = world1.makeInstance(List.of(
                List.of(0, 1), List.of(2, 3), List.of()));
        Map<Variable, Object> goal1 = world1.getGoal(List.of(
                List.of(3, 2, 1, 0), List.of(), List.of()));
        List<Action> plan1 = runAllPlanners(
                "Exemple 1 : 4 blocs, 3 piles, construire la tour 3-2-1-0 dans la pile 0",
                world1, init1, goal1);

        // ---------- Exemple 2 : but partiellement spécifié ----------
        ActionsMondeBlocs world2 = new ActionsMondeBlocs(6, 3);
        Map<Variable, Object> init2 = world2.makeInstance(List.of(
                List.of(0, 1, 2), List.of(3, 4, 5), List.of()));
        Map<Variable, Object> goal2 = new HashMap<>();
        goal2.put(world2.getOn(0), 5);   // le bloc 0 doit être sur le bloc 5
        goal2.put(world2.getOn(3), 2);   // le bloc 3 doit être sur le bloc 2
        runAllPlanners("Exemple 2 : 6 blocs, 3 piles, but partiel (0 sur 5 et 3 sur 2)",
                world2, init2, goal2);

        // ---------- Exemple 3 : inverser une tour ----------
        ActionsMondeBlocs world3 = new ActionsMondeBlocs(5, 3);
        Map<Variable, Object> init3 = world3.makeInstance(List.of(
                List.of(0, 1, 2, 3, 4), List.of(), List.of()));
        Map<Variable, Object> goal3 = world3.getGoal(List.of(
                List.of(), List.of(), List.of(4, 3, 2, 1, 0)));
        runAllPlanners("Exemple 3 : 5 blocs, 3 piles, inverser la tour et la mettre dans la pile 2",
                world3, init3, goal3);

        // ---------- Exemple 4 : but impossible ----------
        ActionsMondeBlocs world4 = new ActionsMondeBlocs(3, 3);
        Map<Variable, Object> init4 = world4.makeInstance(List.of(
                List.of(0, 1, 2), List.of(), List.of()));
        Map<Variable, Object> goal4 = new HashMap<>();
        goal4.put(world4.getOn(0), 1);   // 0 sur 1 et 1 sur 0 : impossible
        goal4.put(world4.getOn(1), 0);
        runAllPlanners("Exemple 4 : 3 blocs, 3 piles, but impossible (0 sur 1 et 1 sur 0)",
                world4, init4, goal4);

        if (gui && plan1 != null) {
            AffichageBlocs.simulate(world1, init1, plan1, "Exemple 1 : plan trouvé par A*");
            System.exit(0);   // fin du programme (la fenêtre graphique est fermée)
        }
    }

    /**
     * Lance tous les planificateurs sur un même problème et affiche les résultats.
     * @return le plan trouvé par A* avec h2 (null s'il n'y en a pas)
     * @param title le titre de l'exemple
     * @param world le monde des blocs
     * @param init l'état initial
     * @param goalMap le but (instanciation partielle)
     */
    private static List<Action> runAllPlanners(String title, ActionsMondeBlocs world,
                                               Map<Variable, Object> init,
                                               Map<Variable, Object> goalMap) {
        System.out.println("==================================================================");
        System.out.println(title);
        System.out.println("État initial : " + AffichageBlocs.toText(world, init));
        System.out.println("But          : " + goalMap);
        Set<Action> actions = world.getActions();
        System.out.println("Nombre d'actions : " + actions.size());
        Goal goal = new BasicGoal(goalMap);

        HeuristiqueBlocsMalPlaces h1 = new HeuristiqueBlocsMalPlaces(world, goalMap);
        HeuristiqueBlocsADeplacer h2 = new HeuristiqueBlocsADeplacer(world, goalMap);
        System.out.println("h1(init) = " + h1.estimate(init) + " ; h2(init) = " + h2.estimate(init));

        // Les méthodes de la sonde (activateNodeCount, getNodeCount) sont définies
        // dans chaque planificateur, et pas dans l'interface Planner : on garde donc
        // le type précis de chaque planificateur.
        long start;
        List<Action> plan;

        DFSPlanner dfs = new DFSPlanner(init, actions, goal);
        dfs.activateNodeCount(true);
        start = System.nanoTime();
        plan = dfs.plan();
        printResult("DFS", plan, dfs.getNodeCount(), System.nanoTime() - start, world, init, goal);

        BFSPlanner bfs = new BFSPlanner(init, actions, goal);
        bfs.activateNodeCount(true);
        start = System.nanoTime();
        plan = bfs.plan();
        printResult("BFS", plan, bfs.getNodeCount(), System.nanoTime() - start, world, init, goal);

        DijkstraPlanner dijkstra = new DijkstraPlanner(init, actions, goal);
        dijkstra.activateNodeCount(true);
        start = System.nanoTime();
        plan = dijkstra.plan();
        printResult("Dijkstra", plan, dijkstra.getNodeCount(), System.nanoTime() - start, world, init, goal);

        AStarPlanner astar1 = new AStarPlanner(init, actions, goal, h1);
        astar1.activateNodeCount(true);
        start = System.nanoTime();
        plan = astar1.plan();
        printResult("A* (h1 : blocs mal placés)", plan, astar1.getNodeCount(),
                System.nanoTime() - start, world, init, goal);

        AStarPlanner astar2 = new AStarPlanner(init, actions, goal, h2);
        astar2.activateNodeCount(true);
        start = System.nanoTime();
        plan = astar2.plan();
        printResult("A* (h2 : blocs à déplacer)", plan, astar2.getNodeCount(),
                System.nanoTime() - start, world, init, goal);
        return plan;
    }

    /**
     * Affiche le temps, le nombre de nœuds explorés et le plan trouvé par un planificateur.
     * @param name le nom du planificateur
     * @param plan le plan trouvé (null s'il n'y en a pas)
     * @param nodeCount le nombre de nœuds explorés
     * @param nanos le temps de calcul en nanosecondes
     * @param world le monde des blocs
     * @param init l'état initial
     * @param goal le but
     */
    private static void printResult(String name, List<Action> plan, int nodeCount, long nanos,
                                    BlocksWorld world, Map<Variable, Object> init, Goal goal) {
        System.out.println("------------------------------------------------------------------");
        System.out.println(name);
        System.out.println("  temps : " + (nanos / 1000000.0) + " ms");
        System.out.println("  nœuds explorés : " + nodeCount);
        if (plan == null) {
            System.out.println("  aucun plan");
            return;
        }
        int cost = 0;
        for (Action a : plan) {
            cost += a.getCost();
        }
        System.out.println("  plan de " + plan.size() + " actions (coût " + cost + ")");
        if (checkPlan(init, plan, goal)) {
            System.out.println("  plan vérifié : il mène bien à un état but");
        } else {
            System.out.println("  ERREUR : le plan n'atteint pas le but");
        }
        if (plan.size() <= 15) {   // on n'affiche pas en détail les très longs plans
            Map<Variable, Object> state = init;
            for (Action a : plan) {
                state = a.successor(state);
                System.out.println("    " + a + "   -> " + AffichageBlocs.toText(world, state));
            }
        } else {
            System.out.println("    (plan trop long pour être détaillé)");
        }
    }

    /**
     * @return vrai si le plan est applicable depuis init et mène à un état satisfaisant le but
     * @param init l'état initial
     * @param plan le plan à vérifier
     * @param goal le but
     */
    private static boolean checkPlan(Map<Variable, Object> init, List<Action> plan, Goal goal) {
        Map<Variable, Object> state = init;
        for (Action a : plan) {
            if (!a.isApplicable(state)) {
                return false;
            }
            state = a.successor(state);
        }
        return goal.isSatisfiedBy(state);
    }
}
