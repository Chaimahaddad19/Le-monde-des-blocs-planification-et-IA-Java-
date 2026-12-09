package modelling;

import java.util.Set;

/**
 * Une variable : un nom et un domaine (l'ensemble des valeurs qu'elle peut prendre).
 * Deux variables sont égales si elles ont le même nom.
 */
public class Variable {

    /** Nom de la variable. */
    private final String name;
    /** Domaine : les valeurs possibles. */
    private final Set<Object> domain;

    /**
     * Crée une variable.
     * @param name le nom de la variable
     * @param domain l'ensemble des valeurs possibles
     */
    public Variable(String name, Set<Object> domain) {
        this.name = name;
        this.domain = domain;
    }

    /** @return le nom de la variable */
    public String getName() {
        return name;
    }

    /** @return le domaine de la variable (ses valeurs possibles) */
    public Set<Object> getDomain() {
        return domain;
    }

    /**
     * Deux variables sont égales si elles ont le même nom.
     * @param obj l'objet à comparer
     * @return vrai si obj est une variable de même nom
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof Variable)) {
            return false;
        }
        return name.equals(((Variable) obj).name);
    }

    /** @return un code calculé à partir du nom (cohérent avec equals) */
    @Override
    public int hashCode() {
        return name.hashCode();
    }

    /** @return le nom de la variable */
    @Override
    public String toString() {
        return name;
    }
}
 
 
