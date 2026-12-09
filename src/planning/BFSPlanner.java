package planning;

import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Set;

import modelling.Variable;

/**
 * Planificateur par recherche en largeur (BFS).
 * Il explore les états par nombre d'actions croissant :
 * il trouve le plan qui contient le moins d'actions.
 */
public class BFSPlanner implements Planner {

    /** État initial du problème. */
    private final Map<Variable, Object> initialState;
    /** Ensemble des actions possibles. */
    private final Set<Action> actions;
    /** But à atteindre. */
    private final Goal goal;

    /** Sonde : vrai si le comptage des nœuds est activé. */
    private boolean nodeCountActivated;
    /** Sonde : nombre de nœuds explorés lors du dernier appel à plan(). */
    private int nodeCount;

    /**
     * Crée le planificateur pour un problème donné.
     * @param initialState l'état initial
     * @param actions l'ensemble des actions possibles
     * @param goal le but à atteindre
     */
    public BFSPlanner(Map<Variable, Object> initialState,
                      Set<Action> actions,
                      Goal goal) {
        this.initialState = initialState;
        this.actions = actions;
        this.goal = goal;

        // La sonde est désactivée par défaut
        this.nodeCountActivated = false;
        this.nodeCount = 0;
    }

    /** @return l'état initial du problème */
    @Override
    public Map<Variable, Object> getInitialState() {
        return this.initialState;
    }

    /** @return l'ensemble des actions possibles */
    @Override
    public Set<Action> getActions() {
        return this.actions;
    }

    /** @return le but à atteindre */
    @Override
    public Goal getGoal() {
        return this.goal;
    }

    /**
     * Active ou désactive la sonde qui compte
     * le nombre de nœuds explorés.
     * @param activate vrai pour compter les nœuds, faux sinon
     */
    public void activateNodeCount(boolean activate) {
        this.nodeCountActivated = activate;
    }

    /**
     * Retourne le nombre de nœuds explorés
     * lors de la dernière exécution.
     * @return le nombre de nœuds explorés
     */
    public int getNodeCount() {
        return this.nodeCount;
    }

    /**
     * Cherche un plan en largeur depuis l'état initial.
     * @return la liste des actions du plan le plus court, ou null s'il n'existe pas de plan
     */
    @Override
    public List<Action> plan() {

        // Nouvelle exécution : on remet le compteur à zéro
        this.nodeCount = 0;

        // father <- MAP<State, State>
        Map<Map<Variable, Object>, Map<Variable, Object>> father =
                new HashMap<>();

        // plan <- MAP<State, Action>
        Map<Map<Variable, Object>, Action> plan =
                new HashMap<>();

        // closed <- SET<State>({initial_state})
        Set<Map<Variable, Object>> closed =
                new HashSet<>();

        // open <- QUEUE<State>({initial_state})
        LinkedList<Map<Variable, Object>> open =
                new LinkedList<>();

        // instantiation <- initial_state
        Map<Variable, Object> instantiation =
                this.initialState;

        // closed <- {initial_state}
        closed.add(instantiation);

        // open <- {initial_state}
        open.addLast(instantiation);

        // father[initial_state] <- null
        father.put(instantiation, null);

        // if satisfies(initial_state, goal) then
        if (this.goal.isSatisfiedBy(instantiation)) {

            // return {}
            return new LinkedList<>();
        }

        // while open != {} do
        while (!open.isEmpty()) {

            // instantiation <- dequeue(open)
            instantiation = open.removeFirst();

            // Compter le nœud exploré
            if (this.nodeCountActivated) {
                this.nodeCount++;
            }

            // closed <- closed U instantiation
            closed.add(instantiation);

            // for all action in problem.actions do
            for (Action action : this.actions) {

                // if is_applicable(action, instantiation) then
                if (action.isApplicable(instantiation)) {

                    // next <- apply(action, instantiation)
                    Map<Variable, Object> next =
                            action.successor(instantiation);

                    // if not next in closed and not next in open then
                    if (!closed.contains(next)
                            && !open.contains(next)) {

                        // father[next] <- instantiation
                        father.put(next, instantiation);

                        // plan[next] <- action
                        plan.put(next, action);

                        // if satisfies(next, problem.goal) then
                        if (this.goal.isSatisfiedBy(next)) {

                            // return get-bfs-plan(...)
                            return this.getBFSPlan(
                                    father,
                                    plan,
                                    next
                            );

                        } else {

                            // enqueue(open, next)
                            open.addLast(next);
                        }
                    }
                }
            }
        }

        // return empty
        return null;
    }

    /**
     * Reconstruction du plan.
     * @param father pour chaque état, l'état d'où l'on vient
     * @param plan pour chaque état, l'action qui y mène
     * @param goal l'état but atteint
     * @return la liste des actions, dans l'ordre
     */
    private List<Action> getBFSPlan(
            Map<Map<Variable, Object>, Map<Variable, Object>> father,
            Map<Map<Variable, Object>, Action> plan,
            Map<Variable, Object> goal) {

        // BFS_plan <- QUEUE({})
        LinkedList<Action> BFSPlan =
                new LinkedList<>();

        // while father[goal] != null do
        Map<Variable, Object> current = goal;

        while (father.get(current) != null) {

            // enqueue(BFS_plan, plan[goal])
            BFSPlan.addLast(plan.get(current));

            // goal <- father[goal]
            current = father.get(current);
        }

        // return reverse(BFS_plan)
        LinkedList<Action> result =
                new LinkedList<>();

        while (!BFSPlan.isEmpty()) {
            result.addFirst(BFSPlan.removeFirst());
        }

        return result;
    }
}
