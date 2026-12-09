package modelling;

import java.util.HashSet;
import java.util.Set;

/** Variable dont le domaine est {true, false}. */
public class BooleanVariable extends Variable {

    /**
     * Crée une variable booléenne.
     * @param name le nom de la variable
     */
    public BooleanVariable(String name) {
        super(name, createDomain());
    }

    /** @return le domaine {true, false} */
    private static Set<Object> createDomain() {
        Set<Object> domain = new HashSet<>();
        domain.add(true);
        domain.add(false);
        return domain;
    }
}
