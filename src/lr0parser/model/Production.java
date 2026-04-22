package lr0parser.model;

import java.util.*;

/**
 * Represents a single grammar production rule: LHS -> RHS
 */
public class Production {
    private final String lhs;
    private final List<String> rhs;
    private final int index; // unique index among all productions
    private static int counter = 0;

    public Production(String lhs, List<String> rhs) {
        this.lhs = lhs;
        this.rhs = Collections.unmodifiableList(new ArrayList<>(rhs));
        this.index = counter++;
    }

    public static void resetCounter() { counter = 0; }

    public String getLhs() { return lhs; }
    public List<String> getRhs() { return rhs; }
    public int getIndex() { return index; }

    @Override
    public String toString() {
        return lhs + " -> " + String.join(" ", rhs);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Production)) return false;
        Production p = (Production) o;
        return lhs.equals(p.lhs) && rhs.equals(p.rhs);
    }

    @Override
    public int hashCode() {
        return Objects.hash(lhs, rhs);
    }
}
