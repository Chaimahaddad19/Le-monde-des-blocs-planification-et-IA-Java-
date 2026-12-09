package planning;

import java.util.*;

import modelling.Variable;

/**
 * Planificateur A*.
 * Comme Dijkstra, mais il explore d'abord les états qui semblent les plus proches
 * du but (coût déjà payé + estimation de l'heuristique).
 * Si l'heuristique est admissible, le plan trouvé est de plus petit coût.
 */
public class AStarPlanner implements Planner {

    /** État initial du problème. */
    private final Map<Variable, Object> initialState;

    /** Ensemble des actions possibles. */
    private final Set<Action> actions;

    /** But à atteindre. */
    private final Goal goal;

    /** Heuristique utilisée par A*. */
    private final Heuristic heuristic;
	
    /** Sonde : vrai si le comptage des nœuds est activé. */
    private boolean nodeCountActivated;

    /** Sonde : nombre de nœuds explorés lors du dernier appel à plan(). */
    private int nodeCount;


    // Constructeur
    /**
     * Crée le planificateur pour un problème donné.
     * @param initialState l'état initial
     * @param actions l'ensemble des actions possibles
     * @param goal le but à atteindre
     * @param heuristic l'heuristique qui estime le coût restant jusqu'au but
     */
    public AStarPlanner(Map<Variable, Object> initialState,
                        Set<Action> actions,
                        Goal goal,
                        Heuristic heuristic) {

        this.initialState = initialState;
        this.actions = actions;
        this.goal = goal;
        this.heuristic = heuristic;
        this.nodeCountActivated = false;
        this.nodeCount = 0;
    }


    // Retourne l'état initial
    /** @return l'état initial du problème */
    @Override
    public Map<Variable, Object> getInitialState() {
        return initialState;
    }


    // Retourne l'ensemble des actions
    /** @return l'ensemble des actions possibles */
    @Override
    public Set<Action> getActions() {
        return actions;
    }


    // Retourne le but
    /** @return le but à atteindre */
    @Override
    public Goal getGoal() {
        return goal;
    }
	
	//Active ou désactive la sonde de comptage des nœuds explorés.
    /**
     * Active ou désactive la sonde qui compte le nombre de nœuds explorés.
     * @param activate vrai pour compter les nœuds, faux sinon
     */
    public void activateNodeCount(boolean activate) {
        this.nodeCountActivated = activate;
    }

    //Retourne le nombre de nœuds explorés lors de la dernière exécution de plan().
    /** @return le nombre de nœuds explorés lors du dernier appel à plan() */
    public int getNodeCount() {
        return this.nodeCount;
    }

    // Cherche un plan avec l'algorithme A*
    /**
     * Cherche le plan de plus petit coût avec l'algorithme A*.
     * @return la liste des actions du plan, ou null s'il n'existe pas de plan
     */
    @Override
    public List<Action> plan() {
		
		// on remet le compteur à zéro
        this.nodeCount = 0;
        
        // Pour chaque état, mémorise l'action utilisée pour y arriver
        Map<Map<Variable, Object>, Action> plan = new HashMap<>();

        // Pour chaque état, mémorise son état père
        Map<Map<Variable, Object>, Map<Variable, Object>> father =
                new HashMap<>();

        // Distance réelle depuis l'état initial : g(n)
        Map<Map<Variable, Object>, Float> distance =
                new HashMap<>();

        // Valeur totale : f(n) = g(n) + h(n)
        Map<Map<Variable, Object>, Float> value =
                new HashMap<>();

        // États qui restent à explorer : file de priorité de couples (état, f(n)).
        // L'état de plus petite valeur f(n) est toujours en tête (argmin en O(log n)).
        // PriorityQueue retire en premier l’état ayant la valeur f(n) minimale.
        PriorityQueue<Map.Entry<Map<Variable, Object>, Float>> open =
                new PriorityQueue<>(
                        new Comparator<Map.Entry<Map<Variable, Object>, Float>>() {
                            @Override
                            public int compare(Map.Entry<Map<Variable, Object>, Float> a,
                                               Map.Entry<Map<Variable, Object>, Float> b) {
                                return Float.compare(a.getValue(), b.getValue());
                            }
                        });


        // Valeur de l'état initial = heuristique(initialState)
        float initialValue = heuristic.estimate(initialState);

        // On ajoute l'état initial à OPEN
        open.add(new AbstractMap.SimpleEntry<>(initialState, initialValue));

        // L'état initial n'a pas de père
        father.put(initialState, null);

        // Distance de l'état initial = 0
        distance.put(initialState, 0.0f);

        value.put(initialState, initialValue);


        // Tant qu'il reste des états à explorer
        while (!open.isEmpty()) {

            // On retire de OPEN le couple de plus petite valeur f(n)
            Map.Entry<Map<Variable, Object>, Float> head = open.poll();
            Map<Variable, Object> instantiation = head.getKey();

            // Une PriorityQueue ne sait pas modifier la priorité d'un élément déjà présent : quand on
            // trouve un meilleur chemin, on ajoute un nouveau couple et l'ancien reste dans la file.
            // Un couple dont la valeur est dépassée est périmé : on l'ignore.
            if (head.getValue() > value.get(instantiation)) {
                continue;
            }


			// Compter le nœud exploré
            if (this.nodeCountActivated) {
                this.nodeCount++;
            }
            
            
            // Si l'état choisi satisfait le but,
            // on reconstruit et retourne le plan
            if (goal.isSatisfiedBy(instantiation)) {
                return getAStarPlan(father, plan, instantiation);
            }


            // Teste toutes les actions possibles
            for (Action action : actions) {

                // Vérifie si l'action peut être appliquée
                if (action.isApplicable(instantiation)) {

                    // Calcule le nouvel état après l'action
                    Map<Variable, Object> next =
                            action.successor(instantiation);


                    // Si l'état est nouveau, sa distance est +∞
                    if (!distance.containsKey(next)) {
                        distance.put(next, Float.POSITIVE_INFINITY);
                    }


                    // Nouveau coût pour atteindre next
                    float newDistance =
                            distance.get(instantiation)
                            + action.getCost();


                    // Si on a trouvé un meilleur chemin vers next
                    if (distance.get(next) > newDistance) {

                        // Met à jour la distance g(n)
                        distance.put(next, newDistance);

                        // Calcule f(n) = g(n) + h(n)
                        float nextValue = newDistance + heuristic.estimate(next);
                        value.put(next, nextValue);

                        // Mémorise le père de next
                        father.put(next, instantiation);

                        // Mémorise l'action utilisée
                        plan.put(next, action);

                        // Ajoute next aux états à explorer (avec sa nouvelle valeur f)
                        open.add(new AbstractMap.SimpleEntry<>(next, nextValue));
                    }
                }
            }
        }


        // Aucun plan trouvé
        return null;
    }


    // Reconstruit le plan en remontant les pères
    /**
     * Reconstruit le plan en remontant de l'état but jusqu'à l'état initial grâce aux pères.
     * @param father pour chaque état, l'état d'où l'on vient
     * @param plan pour chaque état, l'action qui y mène
     * @param goalState l'état but atteint
     * @return la liste des actions, dans l'ordre
     */
    private List<Action> getAStarPlan(
            Map<Map<Variable, Object>, Map<Variable, Object>> father,
            Map<Map<Variable, Object>, Action> plan,
            Map<Variable, Object> goalState) {

        // Liste du plan final
        List<Action> result = new ArrayList<>();

        // Commence par l'état final
        Map<Variable, Object> current = goalState;


        // Remonte jusqu'à l'état initial
        while (father.get(current) != null) {

            // Ajoute l'action qui a permis d'atteindre current
            result.add(plan.get(current));

            // Passe à l'état père
            current = father.get(current);
        }


        // Les actions ont été ajoutées à l'envers,
        // donc on inverse la liste
        Collections.reverse(result);

        return result;
    }
}
