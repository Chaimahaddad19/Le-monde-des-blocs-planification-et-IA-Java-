package cp;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.Set;

import modelling.Variable;

/**
 * Heuristique de valeur aléatoire : les valeurs du domaine sont retournées
 * dans un ordre (pseudo-)aléatoire.
 */
public class RandomValueHeuristic implements ValueHeuristic {

    /** Générateur aléatoire (une graine fixe permet de reproduire un tirage). */
    private Random random;

    /** @param random le générateur aléatoire (une graine fixe donne toujours le même ordre) */
    public RandomValueHeuristic(Random random) {
        this.random = random;
    }

    /**
     * Mélange les valeurs du domaine au hasard.
     * @param variable la variable concernée
     * @param domain son domaine courant
     * @return les valeurs dans un ordre aléatoire
     */
    @Override
    public List<Object> ordering(Variable variable, Set<Object> domain) {
        // un Set n'a pas d'ordre : on copie le domaine dans une liste
        // (le domaine reçu n'est pas modifié), puis on la mélange
        List<Object> values = new ArrayList<>(domain);
        Collections.shuffle(values, random);
        return values;
    }
}
