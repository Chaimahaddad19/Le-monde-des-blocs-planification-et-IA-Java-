package blocksworld;

import bwmodel.BWState;
import bwmodel.BWStateBuilder;
import modelling.BooleanVariable;
import modelling.Variable;

import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Exercice 1 : un monde de n blocs et m piles, et ses variables.
 *
 * Variables (cf. énoncé, partie 1) :
 *  - on_b    : pour chaque bloc b, sa position. Domaine = {-m, ..., -1, 0, ..., n-1} \ {b}
 *              (valeur >= 0 : le bloc b est sur ce bloc ; valeur -(p+1) : b est sur la table, dans la pile p)
 *  - fixed_b : pour chaque bloc b, true si b est indéplaçable
 *  - free_p  : pour chaque pile p, true si p est libre
 */
public class BlocksWorld {

    /** Nombre de blocs n (numérotés de 0 à n-1). */
    protected final int nbBlocks;
    /** Nombre de piles m (numérotées de 0 à m-1). */
    protected final int nbPiles;
    /** on[b] est la variable on_b : la position du bloc b. */
    protected final Variable[] on;
    /** fixed[b] est la variable fixed_b : vrai si le bloc b ne peut pas bouger. */
    protected final BooleanVariable[] fixed;
    /** free[p] est la variable free_p : vrai si la pile p est vide. */
    protected final BooleanVariable[] free;

    /**
     * Crée les variables d'un monde des blocs.
     * @param nbBlocks le nombre de blocs n
     * @param nbPiles le nombre de piles m
     * @throws IllegalArgumentException s'il y a moins d'un bloc ou moins d'une pile
     */
    public BlocksWorld(int nbBlocks, int nbPiles) {
        if (nbBlocks < 1 || nbPiles < 1) {
            throw new IllegalArgumentException("Il faut au moins 1 bloc et 1 pile");
        }
        this.nbBlocks = nbBlocks;
        this.nbPiles = nbPiles;
        this.on = new Variable[nbBlocks];
        this.fixed = new BooleanVariable[nbBlocks];
        this.free = new BooleanVariable[nbPiles];

        for (int b = 0; b < nbBlocks; b++) {
            Set<Object> domain = new HashSet<>(pileCodes());
            domain.addAll(blockCodes(b));   // un bloc ne peut pas être sur lui-même
            on[b] = new Variable("on" + b, domain);
            fixed[b] = new BooleanVariable("fixed" + b);
        }
        for (int p = 0; p < nbPiles; p++) {
            free[p] = new BooleanVariable("free" + p);
        }
    }

    // ---------- Accesseurs ----------

    /** @return le nombre de blocs n */
    public int getNbBlocks() {
		 return nbBlocks; 
	}

    /** @return le nombre de piles m */
    public int getNbPiles() {
		 return nbPiles; 
	}

    /**
     * @param b un numéro de bloc
     * @return la variable on_b (position du bloc b)
     */
    public Variable getOn(int b) {
		 return on[b]; 
	}

    /**
     * @param b un numéro de bloc
     * @return la variable fixed_b (vrai si le bloc b ne peut pas bouger)
     */
    public BooleanVariable getFixed(int b) {
		 return fixed[b]; 
	}

    /**
     * @param p un numéro de pile
     * @return la variable free_p (vrai si la pile p est vide)
     */
    public BooleanVariable getFree(int p) { 
		return free[p]; 
	}

    /** @return l'ensemble de toutes les variables du monde des blocs (n + n + m variables) */
    public Set<Variable> getVariables() {
        Set<Variable> variables = new LinkedHashSet<>();
        for (int b = 0; b < nbBlocks; b++) {
            variables.add(on[b]);
            variables.add(fixed[b]);
        }
        for (int p = 0; p < nbPiles; p++) {
            variables.add(free[p]);
        }
        return variables;
    }

    // ---------- Codage des piles ----------

    /**
     * Valeur de on_b qui signifie « b est sur la table dans la pile p ».
     * @param p un numéro de pile
     * @return -(p+1)
     */
    public static int pileCode(int p) {
        return -(p + 1);
    }

    /** @return les valeurs qui codent les m piles : {-m, ..., -1} */
    public Set<Object> pileCodes() {
        Set<Object> codes = new HashSet<>();
        for (int p = 0; p < nbPiles; p++) {
            codes.add(pileCode(p));
        }
        return codes;
    }

    /**
     * @param x un numéro de bloc
     * @return les valeurs de on_x qui désignent un bloc (et non une pile), sauf x lui-même
     */
    public Set<Object> blockCodes(int x) {
        Set<Object> codes = new HashSet<>();
        for (int b = 0; b < nbBlocks; b++) {
            if (b != x) {
                codes.add(b);
            }
        }
        return codes;
    }

    // ---------- Instanciation à partir d'une liste de piles ----------

    /**
     * Instanciation complète correspondant à une liste de piles (chaque pile : liste de blocs,
     * le bloc du bas en premier), avec fixed_b et free_p pris dans leur sens « intuitif » :
     * fixed_b est true ssi un bloc est posé sur b, free_p est true ssi la pile p est vide.
     * (C'est la méthode suggérée par l'indication de la partie 2 ; ici elle sert à l'exercice 5.)
     * @param piles les piles (le bloc du bas en premier)
     * @return l'instanciation de toutes les variables
     */
    public Map<Variable, Object> makeInstance(List<List<Integer>> piles) {
        if (piles.size() > nbPiles) {
            throw new IllegalArgumentException("Trop de piles : " + piles.size() + " > " + nbPiles);
        }
        Map<Variable, Object> instance = new HashMap<>();
        boolean[] placed = new boolean[nbBlocks];

        for (int p = 0; p < nbPiles; p++) {
            List<Integer> pile = p < piles.size() ? piles.get(p) : List.of();
            instance.put(free[p], pile.isEmpty());
            for (int i = 0; i < pile.size(); i++) {
                int b = pile.get(i);
                if (b < 0 || b >= nbBlocks || placed[b]) {
                    throw new IllegalArgumentException("Bloc invalide ou présent deux fois : " + b);
                }
                placed[b] = true;
                instance.put(on[b], i == 0 ? pileCode(p) : pile.get(i - 1));
                instance.put(fixed[b], i < pile.size() - 1);   // il y a un bloc au-dessus de b
            }
        }
        for (boolean isPlaced : placed) {
            if (!isPlaced) {
                throw new IllegalArgumentException("Tous les blocs doivent être placés");
            }
        }
        return instance;
    }
	    // ---------- Conversion vers la bibliothèque d'affichage ----------
 
    /**
     * Construit l'état de la bibliothèque blocksworld (BWState) à partir d'une instanciation des variables on_b.
     * Seules les valeurs de on_b qui sont des blocs (>= 0) comptent : un bloc sans « bloc en dessous »
     * est placé sur la table (cf. partie 5 de l'énoncé). Sert à afficher une solution (partie 3)
     * ou un état d'un plan (partie 2).
     * Lève IllegalStateException si l'instanciation est circulaire (BWStateBuilder la refuse).
     * @param instance une instanciation des variables on_b
     * @return l'état correspondant pour la bibliothèque d'affichage
     */
    public BWState<Integer> toBWState(Map<Variable, Object> instance) {
        BWStateBuilder<Integer> builder = BWStateBuilder.makeBuilder(nbBlocks);
        for (int b = 0; b < nbBlocks; b++) {
            int under = (int) instance.get(on[b]);
            if (under >= 0) {
                builder.setOn(b, under);
            }
        }
        return builder.getState();
    }
}

