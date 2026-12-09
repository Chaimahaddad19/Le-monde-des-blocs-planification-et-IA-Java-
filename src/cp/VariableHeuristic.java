package cp;

import java.util.Map;
import java.util.Set;

import modelling.Variable;

/**
 * Heuristique de choix de la prochaine variable à instancier (cours, slide 55).
 * Cette interface permet de changer d'heuristique sans modifier le solveur.
 */
public interface VariableHeuristic {

    /**
     * Retourne la meilleure variable de "variables" au sens de l'heuristique.
     * "domains" contient les domaines courants des variables.
     * @param variables les variables parmi lesquelles choisir
     * @param domains les domaines courants des variables
     * @return la variable choisie
     */
    Variable best(Set<Variable> variables, Map<Variable, Set<Object>> domains);
}
