package datamining;

import java.util.Set;

import modelling.BooleanVariable;

/**
 * Une règle d'association : premise -> conclusion (diapo 6 du cours)
 * Elle garde aussi sa fréquence et sa confiance.
 */
public class AssociationRule {

    /** La prémisse X de la règle. */
    private Set<BooleanVariable> premise;

    /** La conclusion Y de la règle. */
    private Set<BooleanVariable> conclusion;

    /** Fréquence de la règle : F(X -> Y) = F(X U Y). */
    private float frequency;

    /** Confiance de la règle : F(X U Y) / F(X). */
    private float confidence;

    /**
     * Crée une règle.
     * @param premise la prémisse X
     * @param conclusion la conclusion Y
     * @param frequency la fréquence de la règle
     * @param confidence la confiance de la règle
     */
    public AssociationRule(Set<BooleanVariable> premise, Set<BooleanVariable> conclusion,
                           float frequency, float confidence) {
        this.premise = premise;
        this.conclusion = conclusion;
        this.frequency = frequency;
        this.confidence = confidence;
    }

    /** @return la prémisse X de la règle */
    public Set<BooleanVariable> getPremise() {
        return premise;
    }

    /** @return la conclusion Y de la règle */
    public Set<BooleanVariable> getConclusion() {
        return conclusion;
    }

    /** @return la fréquence de la règle : F(X U Y) */
    public float getFrequency() {
        return frequency;
    }

    /** @return la confiance de la règle : F(X U Y) / F(X) */
    public float getConfidence() {
        return confidence;
    }

    /** @return une description lisible, par exemple "[fixed0] -> [free1] (fréquence 0.5, confiance 0.95)" */
    @Override
    public String toString() {
        return premise + " -> " + conclusion
                + " (fréquence " + frequency + ", confiance " + confidence + ")";
    }
}
