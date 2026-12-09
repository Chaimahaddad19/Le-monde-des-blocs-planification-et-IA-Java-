package planning;

import java.util.*;

import modelling.Variable;

/**
 * Planificateur de Dijkstra.
 * Il explore toujours l'état le moins coûteux à atteindre :
 * il trouve le plan de plus petit coût total.
 */
public class DijkstraPlanner implements Planner {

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
    public DijkstraPlanner(Map<Variable, Object> initialState,
                           Set<Action> actions,
                           Goal goal) {
        this.initialState = initialState;
        this.actions = actions;
        this.goal = goal;
        this.nodeCountActivated = false;
        this.nodeCount = 0;
    }

    /** @return l'état initial du problème */
    @Override
    public Map<Variable, Object> getInitialState() {
        return initialState;
    }

    /** @return l'ensemble des actions possibles */
    @Override
    public Set<Action> getActions() {
        return actions;
    }

    /** @return le but à atteindre */
    @Override
    public Goal getGoal() {
        return goal;
    }
	
	/**
	 * Active ou désactive la sonde qui compte le nombre de nœuds explorés.
	 * @param activate vrai pour compter les nœuds, faux sinon
	 */
	public void activateNodeCount(boolean activate) {
        this.nodeCountActivated = activate;
    }

    /** @return le nombre de nœuds explorés lors du dernier appel à plan() */
    public int getNodeCount() {
        return this.nodeCount;
    }
    /**
     * Cherche le plan de plus petit coût avec l'algorithme de Dijkstra.
     * @return la liste des actions du plan, ou null s'il n'existe pas de plan
     */
    @Override
    public List<Action> plan() {
		
		this.nodeCount = 0;
        // plan : associe à chaque état l'action utilisée
        Map<Map<Variable, Object>, Action> plan =
                new HashMap<>();

        // distance : distance minimale connue
        Map<Map<Variable, Object>, Integer> distance =
                new HashMap<>();

        // father : associe chaque état à son père
        Map<Map<Variable, Object>,
            Map<Variable, Object>> father =
                new HashMap<>();

        // father[initial_state] <- null
        father.put(initialState, null);

        // distance[initial_state] <- 0
        distance.put(initialState, 0);

        // open <- {initial_state}
        // open est une file de priorité de couples (état, distance) : l'état de plus petite distance
        // est toujours en tête (argmin en O(log n) au lieu de parcourir tous les états ouverts).
        // PriorityQueue retire en premier l’état ayant la distance minimale.
        PriorityQueue<Map.Entry<Map<Variable, Object>, Integer>> open =
                new PriorityQueue<>(
                        new Comparator<Map.Entry<Map<Variable, Object>, Integer>>() {
                            @Override
                            public int compare(Map.Entry<Map<Variable, Object>, Integer> a,
                                               Map.Entry<Map<Variable, Object>, Integer> b) {
                                return Integer.compare(a.getValue(), b.getValue());
                            }
                        });

        open.add(new AbstractMap.SimpleEntry<>(initialState, 0));

        while (!open.isEmpty()) {

            // open <- open \ {instantiation} : on retire le couple de plus petite distance
            Map.Entry<Map<Variable, Object>, Integer> head = open.poll();
            Map<Variable, Object> instantiation = head.getKey();

            // Une PriorityQueue ne sait pas modifier la priorité d'un élément déjà présent : quand on
            // trouve un meilleur chemin, on ajoute un nouveau couple et l'ancien reste dans la file.
            // Un couple dont la distance est dépassée est périmé : on l'ignore.
            if (head.getValue() > distance.get(instantiation)) {
                continue;
            }

			// Compter le nœud exploré
            if (this.nodeCountActivated) {
                this.nodeCount++;
            }
            
            // Si le but est atteint
            if (goal.isSatisfiedBy(instantiation)) {

                return getDijkstraPlan(
                        father,
                        plan,
                        instantiation);
            }

            // Pour toutes les actions
            for (Action action : actions) {

                // Si l'action est applicable
                if (action.isApplicable(instantiation)) {

                    // next <- apply(action, instantiation)
                    Map<Variable, Object> next =
                            action.successor(instantiation);

                    // Si next n'est pas encore dans distance
                    if (!distance.containsKey(next)) {
                        distance.put(next, Integer.MAX_VALUE);
                    }

                    // Nouveau coût
                    int newDistance =
                            distance.get(instantiation)
                            + action.getCost();

                    // Relaxation
                    if (distance.get(next) > newDistance) {

                        distance.put(next, newDistance);

                        // father[next] <- instantiation
                        father.put(next, instantiation);

                        // plan[next] <- action
                        plan.put(next, action);

                        // open <- open U {next} (avec sa nouvelle distance)
                        open.add(new AbstractMap.SimpleEntry<>(next, newDistance));
                    }
                }
            }
        }

        // Aucun plan
        return null;
    }

    /**
     * Reconstruit le plan en remontant de l'état but jusqu'à l'état initial grâce aux pères.
     * @param father pour chaque état, l'état d'où l'on vient
     * @param plan pour chaque état, l'action qui y mène
     * @param goalState l'état but atteint
     * @return la liste des actions, dans l'ordre
     */
    private List<Action> getDijkstraPlan(
            Map<Map<Variable, Object>,
                Map<Variable, Object>> father,
            Map<Map<Variable, Object>, Action> plan,
            Map<Variable, Object> goalState) {

        List<Action> result = new ArrayList<>();

        Map<Variable, Object> current = goalState;

        // Remonter jusqu'à l'état initial
        while (father.get(current) != null) {

            result.add(plan.get(current));

            current = father.get(current);
        }

        // Remettre les actions dans le bon ordre
        Collections.reverse(result);

        return result;
    }
}
