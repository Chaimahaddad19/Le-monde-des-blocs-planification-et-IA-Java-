package cp;

import java.util.Map;
import java.util.Set;

import modelling.Constraint;
import modelling.Variable;

/**
 * Heuristique de variable basée sur le nombre de contraintes.
 * most == true : on préfère les variables qui apparaissent dans le plus de contraintes.
 * most == false : on préfère celles qui apparaissent dans le moins de contraintes.
 */
public class NbConstraintsVariableHeuristic implements VariableHeuristic {

    /** Les contraintes du problème. */
    private Set<Constraint> constraints;

    /** Vrai : on choisit la variable dans le plus de contraintes ; faux : le moins. */
    private boolean most;

    /**
     * @param constraints les contraintes du problème
     * @param most vrai pour choisir la variable dans le plus de contraintes, faux pour le moins
     */
    public NbConstraintsVariableHeuristic(Set<Constraint> constraints, boolean most) {
        this.constraints = constraints;
        this.most = most;
    }

    /**
     * Choisit la variable qui apparaît dans le plus (ou le moins) de contraintes.
     * @param variables les variables parmi lesquelles choisir
     * @param domains les domaines courants (non utilisés ici)
     * @return la variable choisie
     */
    @Override
    public Variable best(Set<Variable> variables, Map<Variable, Set<Object>> domains) {
        Variable best = null;
        int bestNb = 0;
        for (Variable v : variables) {
            int nb = nbConstraints(v);
            // on garde la première variable, puis on la remplace si on en
            // trouve une strictement meilleure
            if (best == null || (most && nb > bestNb) || (!most && nb < bestNb)) {
                best = v;
                bestNb = nb;
            }
        }
        return best;
    }

    /**
     * Compte les contraintes dont la portée contient la variable v.
     * @param v une variable
     * @return le nombre de contraintes qui portent sur v
     */
    private int nbConstraints(Variable v) {
        int nb = 0;
        for (Constraint c : constraints) {
            if (c.getScope().contains(v)) {
                nb++;
            }
        }
        return nb;
    }
}
