package planning;

import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import modelling.Variable;

/**
 * Planificateur par recherche en profondeur (DFS).
 * Il suit une branche jusqu'au bout avant de revenir en arrière :
 * il trouve un plan, mais pas forcément le plus court.
 */
public class DFSPlanner implements Planner {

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
    public DFSPlanner(Map<Variable, Object> initialState, Set<Action> actions, Goal goal) {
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
     * Cherche un plan en profondeur depuis l'état initial.
     * @return la liste des actions du plan, ou null s'il n'existe pas de plan
     */
    @Override
    public List<Action> plan() {
		// On remet le compteur à zéro
        this.nodeCount = 0;
        
        // Require: instantiation <- initial_state
        Map<Variable, Object> instantiation = this.initialState;

        // Require: plan <- STACK<Action>({})
        LinkedList<Action> plan = new LinkedList<>();

        // Require: closed <- SET<State>({initial_state})
        Set<Map<Variable, Object>> closed = new HashSet<>();
        closed.add(instantiation);

        return this.dfs(instantiation, plan, closed);
    }

    /**
     * DFS(problem, instantiation, plan, closed)
     * "plan" et "closed" sont mutés directement (push/pop, ajout dans closed),
     * comme dans l'algorithme de la diapo.
     * @param instantiation l'état courant
     * @param plan les actions déjà choisies (modifiée directement)
     * @param closed les états déjà visités (modifié directement)
     * @return un plan vers le but, ou null s'il n'y en a pas depuis cet état
     */
    private List<Action> dfs(Map<Variable, Object> instantiation,
                              LinkedList<Action> plan,
                              Set<Map<Variable, Object>> closed) {
								  
		// Compter le nœud si la sonde est activée
        if (this.nodeCountActivated) {
            this.nodeCount++;
        }
        
        // if satisfies(instantiation, problem.goal) then
        if (this.goal.isSatisfiedBy(instantiation)) {
            // return plan  (on renvoie une copie, car "plan" continuera d'être modifié)
            return new LinkedList<>(plan);
        }

        // else: for all action in problem.actions do
        for (Action action : this.actions) {

            // if is_applicable(action, instantiation) then
            if (action.isApplicable(instantiation)) {

                // next <- apply(action, instantiation)
                Map<Variable, Object> next = action.successor(instantiation);

                // if not next in closed then
                if (!closed.contains(next)) {

                    // push(plan, action)
                    plan.addLast(action);

                    // closed <- closed U next
                    closed.add(next);

                    // subplan <- DFS(problem, next, plan, closed)
                    List<Action> subplan = this.dfs(next, plan, closed);

                    // if not subplan = empty then
                    if (subplan != null) {
                        // return subplan
                        return subplan;
                    } else {
                        // else pop(plan)
                        plan.removeLast();
                    }
                }
            }
        }

        // return empty (Can be implemented as a null object)
        return null;
    }
}
