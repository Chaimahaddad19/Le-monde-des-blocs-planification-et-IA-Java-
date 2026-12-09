package cp;

import java.util.Map;
import java.util.Set;

import modelling.Variable;

/**
 * Heuristique de variable basée sur la taille du domaine.
 * greatest == true : on préfère les variables au plus grand domaine.
 * greatest == false : on préfère celles au plus petit domaine.
 */
public class DomainSizeVariableHeuristic implements VariableHeuristic {

    /** Vrai : on choisit le plus grand domaine ; faux : le plus petit. */
    private boolean greatest;

    /** @param greatest vrai pour choisir le plus grand domaine, faux pour le plus petit */
    public DomainSizeVariableHeuristic(boolean greatest) {
        this.greatest = greatest;
    }

    /**
     * Choisit la variable dont le domaine courant est le plus grand (ou le plus petit).
     * @param variables les variables parmi lesquelles choisir
     * @param domains les domaines courants des variables
     * @return la variable choisie
     */
    @Override
    public Variable best(Set<Variable> variables, Map<Variable, Set<Object>> domains) {
        Variable best = null;
        int bestSize = 0;
        for (Variable v : variables) {
            // on utilise le domaine courant (réduit par l'arc-cohérence)
            int size = domains.get(v).size();
            if (best == null || (greatest && size > bestSize) || (!greatest && size < bestSize)) {
                best = v;
                bestSize = size;
            }
        }
        return best;
    }
}
