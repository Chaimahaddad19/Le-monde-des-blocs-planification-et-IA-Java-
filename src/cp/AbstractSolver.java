package cp;

import java.util.Map;
import java.util.Set;
import modelling.Constraint;
import modelling.Variable;

/**
 * Base commune des solveurs : garde les variables et les contraintes du problème,
 * et fournit isConsistent pour tester une instanciation partielle.
 */
public abstract class AbstractSolver implements Solver {

    /** Les variables du problème. */
    protected final Set<Variable> variables;
    /** Les contraintes du problème. */
    protected final Set<Constraint> constraints;

    /**
     * Crée un solveur.
     * @param variables les variables du problème
     * @param constraints les contraintes du problème
     */
    public AbstractSolver(Set<Variable> variables, Set<Constraint> constraints) {
        this.variables = variables;
        this.constraints = constraints;
    }
    /**
     * Vérifie que toutes les contraintes dont la portée est entièrement
     * instanciée sont satisfaites.
     * @param partialInstantiation une instanciation partielle
     * @return vrai si aucune contrainte entièrement instanciée n'est violée
     */
    public boolean isConsistent(Map<Variable, Object> partialInstantiation) {
		for (Constraint c : constraints) {
			// On ne vérifie que les contraintes dont TOUTE la portée est instanciée
			if (partialInstantiation.keySet().containsAll(c.getScope())) {
				if (!c.isSatisfiedBy(partialInstantiation)) {
					return false;
				}
			}
		}
		return true;
	}
}
