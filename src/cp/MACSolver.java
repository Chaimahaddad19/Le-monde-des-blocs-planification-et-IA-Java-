package cp;

import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.Map;
import java.util.Set;

import modelling.Constraint;
import modelling.Variable;

/**
 * Solveur MAC (Maintaining Arc Consistency).
 * C'est un backtrack qui, avant de choisir une variable, rend les domaines
 * arc-cohérents avec AC1. Si un domaine devient vide, il n'y a pas de solution
 * dans cette branche et on revient en arrière (pseudo-code du cours, slide 52).
 */
public class MACSolver extends AbstractSolver {

    /** Arc-cohérence sur les contraintes du problème. */
    private ArcConsistency ac;

    /**
     * Crée le solveur.
     * @param variables les variables du problème
     * @param constraints les contraintes du problème
     */
    public MACSolver(Set<Variable> variables, Set<Constraint> constraints) {
        super(variables, constraints);
        this.ac = new ArcConsistency(constraints);
    }

    /**
     * Lance la recherche MAC à partir d'une instanciation vide.
     * @return une solution, ou null s'il n'y en a pas
     */
    @Override
    public Map<Variable, Object> solve() {
        // domaines de départ : une copie de ceux des variables
        Map<Variable, Set<Object>> domains = new HashMap<>();
        for (Variable v : variables) {
            domains.put(v, new HashSet<>(v.getDomain()));
        }
        return mac(new HashMap<>(), new LinkedList<>(variables), domains);
    }

    /**
     * Fonction récursive MAC.
     * partial : instanciation partielle ; unassigned : variables non instanciées ;
     * domains : évolution des domaines (ED dans le cours).
     * Retourne une solution qui étend partial, ou null s'il n'y en a pas.
     * @param partial l'instanciation partielle déjà construite
     * @param unassigned les variables qui n'ont pas encore de valeur
     * @param domains les domaines courants des variables
     * @return une solution qui complète partial, ou null s'il n'y en a pas
     */
    private Map<Variable, Object> mac(Map<Variable, Object> partial,
                                      LinkedList<Variable> unassigned,
                                      Map<Variable, Set<Object>> domains) {
        // condition d'arrêt : toutes les variables sont instanciées
        if (unassigned.isEmpty()) {
            return partial;
        }

        // ac1 modifie les domaines en place : on travaille sur une copie pour
        // retrouver les domaines de l'appelant en cas de retour arrière
        Map<Variable, Set<Object>> ed = copy(domains);

        // réduction des domaines par l'arc-cohérence
        if (!ac.ac1(ed)) {
            return null;
        }

        // choisir une variable non encore instanciée
        Variable x = unassigned.removeFirst();

        // choisir une valeur dans le domaine de x
        for (Object value : ed.get(x)) {
            Map<Variable, Object> next = new HashMap<>(partial);
            next.put(x, value);
            if (isConsistent(next)) {
                Map<Variable, Object> result = mac(next, unassigned, ed);
                if (result != null) {
                    return result;
                }
            }
        }

        // échec : on remet x dans les variables non instanciées avant de
        // revenir en arrière
        unassigned.addFirst(x);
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
