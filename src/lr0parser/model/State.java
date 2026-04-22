package lr0parser.model;

import java.util.*;

/**
 * Represents a single DFA state in the LR(0) automaton.
 * Each state contains a set of LR(0) items (the closure).
 */
public class State {
    private final int id;
    private final Set<Item> items;
    private final Map<String, State> transitions; // symbol -> target state

    // For GUI layout
    private int x, y;
    private int width = 200, height = 0;

    public State(int id, Set<Item> items) {
        this.id = id;
        this.items = Collections.unmodifiableSet(new LinkedHashSet<>(items));
        this.transitions = new LinkedHashMap<>();
    }

    public void addTransition(String symbol, State target) {
        transitions.put(symbol, target);
    }

    public int getId() { return id; }
    public Set<Item> getItems() { return items; }
    public Map<String, State> getTransitions() { return transitions; }
    public String getName() { return "I" + id; }

    public int getX() { return x; }
    public int getY() { return y; }
    public void setPosition(int x, int y) { this.x = x; this.y = y; }
    public int getWidth() { return width; }
    public void setWidth(int w) { width = w; }
    public int getHeight() { return height; }
    public void setHeight(int h) { height = h; }

    /** Returns the kernel items (non-closure items) for display */
    public List<Item> getKernelItems() {
        List<Item> kernel = new ArrayList<>();
        for (Item it : items) {
            if (it.getDotPosition() > 0 || it.getProduction().getLhs().endsWith("'")) {
                kernel.add(it);
            }
        }
        return kernel;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof State)) return false;
        State s = (State) o;
        return items.equals(s.items);
    }

    @Override
    public int hashCode() { return items.hashCode(); }

    @Override
    public String toString() { return "State I" + id + ": " + items; }
}
