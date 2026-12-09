package cp;

import java.util.*;
import modelling.Constraint;
import modelling.Variable;

/**
 * Cohérence d'arc : retire des domaines les valeurs qui ne peuvent faire partie
 * d'aucune solution. Ne fonctionne qu'avec des contraintes unaires ou binaires.
 */
public class ArcConsistency {

    /** Les contraintes (unaires ou binaires) du problème. */
    private final Set<Constraint> constraints;

    /**
     * Crée l'objet pour un ensemble de contraintes.
     * @param constraints les contraintes (unaires ou binaires)
     * @throws IllegalArgumentException si une contrainte porte sur plus de 2 variables
     */
    public ArcConsistency(Set<Constraint> constraints) {
        for (Constraint c : constraints) {
            int n = c.getScope().size();
            if (n != 1 && n != 2) {
                throw new IllegalArgumentException(
                    "Les contraintes doivent être unaires ou binaires");
            }
        }
        this.constraints = constraints;
    }
    /**
     * Cohérence de nœud : retire de chaque domaine les valeurs qui violent une contrainte unaire.
     * Les domaines sont modifiés directement.
     * @param domains les domaines des variables
     * @return faux si un domaine devient vide, vrai sinon
     */
    public boolean enforceNodeConsistency(Map<Variable, Set<Object>> domains) {
		for (Constraint c : constraints) {
			Set<Variable> scope = c.getScope();
			if (scope.size() == 1) {
				Variable x = scope.iterator().next();
				Set<Object> domain = domains.get(x);

				Set<Object> toRemove = new HashSet<>();      // stockage temporaire
				for (Object v : domain) {
					Map<Variable, Object> inst = new HashMap<>();
					inst.put(x, v);
					if (!c.isSatisfiedBy(inst)) {
						toRemove.add(v);
					}
				}
				domain.removeAll(toRemove);                  // suppression à la fin
			}
		}
		// aucun domaine ne doit être vide
		for (Set<Object> d : domains.values()) {
			if (d.isEmpty()) {
				return false;
			}
		}
		return true;
	}
	/**
	 * Retire de d1 les valeurs qui n'ont aucun support dans d2, c'est-à-dire aucune valeur
	 * de v2 compatible avec toutes les contraintes binaires entre v1 et v2.
	 * @param v1 la première variable
	 * @param d1 son domaine (modifié directement)
	 * @param v2 la deuxième variable
	 * @param d2 son domaine
	 * @return vrai si au moins une valeur a été retirée de d1
	 */
	public boolean revise(Variable v1, Set<Object> d1, Variable v2, Set<Object> d2) {
		Set<Object> toRemove = new HashSet<>();

		for (Object val1 : d1) {
			boolean viable = false;                          // val1 a-t-elle un support ?

			for (Object val2 : d2) {
				Map<Variable, Object> inst = new HashMap<>();
				inst.put(v1, val1);
				inst.put(v2, val2);

				// val2 est un support de val1 si TOUTES les contraintes sur {v1,v2} sont satisfaites
				boolean allSatisfied = true;
				for (Constraint c : constraints) {
					Set<Variable> scope = c.getScope();
					if (scope.size() == 2 && scope.contains(v1) && scope.contains(v2)) {
						if (!c.isSatisfiedBy(inst)) {
							allSatisfied = false;
							break;
						}
					}
				}
				if (allSatisfied) {
					viable = true;
					break;                                   // un support suffit
				}
			}
			if (!viable) {
				toRemove.add(val1);
			}
		}
		d1.removeAll(toRemove);
		return !toRemove.isEmpty();
	}
	/**
	 * Algorithme AC1 : applique la cohérence de nœud, puis revise sur tous les arcs
	 * jusqu'à ce que plus aucun domaine ne change. Les domaines sont modifiés directement.
	 * @param domains les domaines des variables
	 * @return faux si un domaine devient vide, vrai sinon
	 */
	public boolean ac1(Map<Variable, Set<Object>> domains) {
		// 1) cohérence de nœud d'abord (contraintes unaires)
		if (!enforceNodeConsistency(domains)) {
			return false;
		}

		// 2) on itère jusqu'à stabilité
		boolean change;
		do {
			change = false;
			for (Constraint c : constraints) {
				Set<Variable> scope = c.getScope();
				if (scope.size() == 2) {
					Iterator<Variable> it = scope.iterator();
					Variable x = it.next();
					Variable y = it.next();

					// les deux sens de l'arc : (x,y) et (y,x)
					if (revise(x, domains.get(x), y, domains.get(y))) {
						change = true;
					}
					if (revise(y, domains.get(y), x, domains.get(x))) {
						change = true;
					}
				}
			}
		} while (change);

		// 3) aucun domaine ne doit être vide
		for (Set<Object> d : domains.values()) {
			if (d.isEmpty()) {
				return false;
			}
		}
		return true;
	}
}
