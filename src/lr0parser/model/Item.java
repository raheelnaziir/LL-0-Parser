package lr0parser.model;

import java.util.*;

/**
 * Represents an LR(0) item: a production with a dot at some position.
 * E.g., E -> E . + T  (dot at position 2)
 */
public class Item {
    private final Production production;
    private final int dotPosition; // 0 = before first symbol

    public Item(Production production, int dotPosition) {
        this.production = production;
        this.dotPosition = dotPosition;
    }

    /** Returns true if the dot is at the end (reduce item) */
    public boolean isComplete() {
        return dotPosition >= production.getRhs().size();
    }

    /** Returns the symbol immediately after the dot, or null if complete */
    public String getSymbolAfterDot() {
        if (isComplete()) return null;
        return production.getRhs().get(dotPosition);
    }

    /** Returns a new item with the dot advanced by one position */
    public Item advance() {
        if (isComplete()) throw new IllegalStateException("Cannot advance a complete item");
        return new Item(production, dotPosition + 1);
    }

    public Production getProduction() { return production; }
    public int getDotPosition() { return dotPosition; }

    /**
     * Returns a string like "E -> E . + T"
     */
    public String toDisplayString() {
        List<String> rhs = production.getRhs();
        StringBuilder sb = new StringBuilder();
        sb.append(production.getLhs()).append(" \u2192 ");
        for (int i = 0; i < rhs.size(); i++) {
            if (i == dotPosition) sb.append("\u2022 "); // bullet as dot
            sb.append(rhs.get(i));
            if (i < rhs.size() - 1) sb.append(" ");
        }
        if (dotPosition == rhs.size()) sb.append(" \u2022");
        return sb.toString();
    }

    @Override
    public String toString() { return toDisplayString(); }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Item)) return false;
        Item it = (Item) o;
        return dotPosition == it.dotPosition && production.equals(it.production);
    }

    @Override
    public int hashCode() {
        return Objects.hash(production, dotPosition);
    }
}
