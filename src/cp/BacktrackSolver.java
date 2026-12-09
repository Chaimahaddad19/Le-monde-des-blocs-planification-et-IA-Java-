package cp;

import java.util.HashMap;
import java.util.LinkedList;
import java.util.Map;
import java.util.Set;
import modelling.Constraint;
import modelling.Variable;

/**
 * Solveur par retour arrière (backtrack) : il donne une valeur à une variable,
 * vérifie les contraintes, continue, et revient en arrière quand il est bloqué.
 */
public class BacktrackSolver extends AbstractSolver {

    /**
     * Crée le solveur.
     * @param variables les variables du problème
     * @param constraints les contraintes du problème
     */
    public BacktrackSolver(Set<Variable> variables, Set<Constraint> constraints) {
        super(variables, constraints);
    }

    /**
     * Lance la recherche à partir d'une instanciation vide.
     * @return une solution, ou null s'il n'y en a pas
     */
    @Override
    public Map<Variable, Object> solve() {
        // départ : instanciation vide, toutes les variables restent à instancier
        return bt(new HashMap<>(), new LinkedList<>(variables));
    }

    /**
     * Fonction récursive du backtrack.
     * @param partial l'instanciation partielle déjà construite
     * @param unassigned les variables qui n'ont pas encore de valeur
     * @return une solution qui complète partial, ou null s'il n'y en a pas
     */
    private Map<Variable, Object> bt(Map<Variable, Object> partial,
                                     LinkedList<Variable> unassigned) {
        // condition d'arrêt : plus de variable à instancier -> solution complète
        if (unassigned.isEmpty()) {
            return partial;
        }
        // choisir une variable non encore instanciée (Retirer)
        Variable x = unassigned.poll();

        // essayer chaque valeur du domaine
        for (Object v : x.getDomain()) {
            Map<Variable, Object> n = new HashMap<>(partial);   // copie
            n.put(x, v);
            if (isConsistent(n)) {
                Map<Variable, Object> r = bt(n, unassigned);
                if (r != null) {
                    return r;
                }
            }
        }
        // échec : on remet x dans la liste (Mettre) avant de revenir en arrière
        unassigned.addFirst(x);
        return null;
    }
}
