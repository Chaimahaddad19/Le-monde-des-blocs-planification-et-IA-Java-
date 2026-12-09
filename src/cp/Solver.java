package cp;

import java.util.Map;
import modelling.Variable;

/**
 * Solveur de problème de satisfaction de contraintes (CSP) :
 * il cherche une valeur pour chaque variable qui respecte toutes les contraintes.
 */
public interface Solver {
    /** @return une solution, ou null s'il n'y en a pas */
    Map<Variable, Object> solve();
}
