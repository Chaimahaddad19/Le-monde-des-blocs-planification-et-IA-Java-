package datamining;

import java.util.Set;

/**
 * Un extracteur de règles d'association (diapo 4 du cours)
 * Chaque extracteur travaille sur une base de données donnée.
 */
public interface AssociationRuleMiner {

    /**
     * Retourne la base de données de l'extracteur.
     * @return la base de données
     */
    BooleanDatabase getDatabase();

    /**
     * Retourne les règles dont la fréquence et la confiance sont
     * au moins égales aux seuils donnés.
     * @param minFrequency la fréquence minimale
     * @param minConfidence la confiance minimale
     * @return l'ensemble des règles trouvées
     */
    Set<AssociationRule> extract(float minFrequency, float minConfidence);
}
