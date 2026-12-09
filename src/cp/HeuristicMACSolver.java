package cp;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import modelling.Constraint;
import modelling.Variable;

/**
 * Solveur MAC guidé par des heuristiques.
 * Même algorithme que MACSolver, mais la prochaine variable est choisie par une
 * VariableHeuristic et l'ordre des valeurs vient d'une ValueHeuristic.
 */
public class HeuristicMACSolver extends AbstractSolver {

    /** Arc-cohérence sur les contraintes du problème. */
    private ArcConsistency ac;

    /** Heuristique de choix de la prochaine variable. */
    private VariableHeuristic variableHeuristic;

    /** Heuristique d'ordre des valeurs. */
    private ValueHeuristic valueHeuristic;

    /**
     * Crée le solveur.
     * @param variables les variables du problème
     * @param constraints les contraintes du problème
     * @param variableHeuristic l'heuristique de choix de la prochaine variable
     * @param valueHeuristic l'heuristique d'ordre des valeurs
     */
    public HeuristicMACSolver(Set<Variable> variables, Set<Constraint> constraints,
                              VariableHeuristic variableHeuristic,
                              ValueHeuristic valueHeuristic) {
        super(variables, constraints);
        this.ac = new ArcConsistency(constraints);
        this.variableHeuristic = variableHeuristic;
        this.valueHeuristic = valueHeuristic;
    }

    /**
     * Lance la recherche MAC (avec heuristiques) à partir d'une instanciation vide.
     * @return une solution, ou null s'il n'y en a pas
     */
    @Override
    public Map<Variable, Object> solve() {
        // domaines de départ : une copie de ceux des variables
        Map<Variable, Set<Object>> domains = new HashMap<>();
        for (Variable v : variables) {
            domains.put(v, new HashSet<>(v.getDomain()));
        }
        return mac(new HashMap<>(), new HashSet<>(variables), domains);
    }

    /**
     * Fonction récursive MAC avec heuristiques.
     * partial : instanciation partielle ; unassigned : variables non instanciées ;
     * domains : évolution des domaines.
     * Retourne une solution qui étend partial, ou null s'il n'y en a pas.
     * @param partial l'instanciation partielle déjà construite
     * @param unassigned les variables qui n'ont pas encore de valeur
     * @param domains les domaines courants des variables
     * @return une solution qui complète partial, ou null s'il n'y en a pas
     */
    private Map<Variable, Object> mac(Map<Variable, Object> partial,
                                      Set<Variable> unassigned,
                                      Map<Variable, Set<Object>> domains) {
        // condition d'arrêt : toutes les variables sont instanciées
        if (unassigned.isEmpty()) {
            return partial;
        }

        // copie des domaines : ac1 les modifie en place
        Map<Variable, Set<Object>> ed = copy(domains);

        // réduction des domaines par l'arc-cohérence
        if (!ac.ac1(ed)) {
            return null;
        }

        // l'heuristique choisit la variable
        Variable x = variableHeuristic.best(unassigned, ed);

        // variables restantes sans x (unassigned n'est pas modifié)
        Set<Variable> rest = new HashSet<>(unassigned);
        rest.remove(x);

        // l'heuristique donne l'ordre dans lequel essayer les valeurs
        for (Object value : valueHeuristic.ordering(x, ed.get(x))) {
            Map<Variable, Object> next = new HashMap<>(partial);
            next.put(x, value);
            if (isConsistent(next)) {
                Map<Variable, Object> result = mac(next, rest, ed);
                if (result != null) {
                    return result;
                }
            }
        }
        return null;
    }

    /**
     * Copie une table de domaines (nouveaux ensembles de valeurs).
     * @param domains une table de domaines
     * @return une copie (les ensembles de valeurs sont copiés eux aussi)
     */
    private Map<Variable, Set<Object>> copy(Map<Variable, Set<Object>> domains) {
        Map<Variable, Set<Object>> c = new HashMap<>();
        for (Variable v : domains.keySet()) {
            c.put(v, new HashSet<>(domains.get(v)));
        }
        return c;
    }
}
