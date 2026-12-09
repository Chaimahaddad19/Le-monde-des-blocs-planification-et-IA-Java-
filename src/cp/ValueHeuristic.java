package cp;

import java.util.List;
import java.util.Set;

import modelling.Variable;

/**
 * Heuristique d'ordre dans lequel on essaie les valeurs d'une variable
 * (cours slides 56 et 57).
 */
public interface ValueHeuristic {

    /**
     * Retourne les valeurs de "domain", la meilleure en premier.
     * @param variable la variable concernée
     * @param domain son domaine courant
     * @return les valeurs du domaine, dans l'ordre où il faut les essayer
     */
    List<Object> ordering(Variable variable, Set<Object> domain);
}
