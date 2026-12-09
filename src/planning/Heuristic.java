package planning;

import java.util.Map;

import modelling.Variable;

/** Estimation du coût d'un plan optimal entre un état et le but. */
public interface Heuristic {

    /**
     * Retourne l'estimation du coût restant depuis l'état donné.
     * @param state l'état courant
     * @return l'estimation du coût restant jusqu'au but
     */
    float estimate(Map<Variable, Object> state);
}
