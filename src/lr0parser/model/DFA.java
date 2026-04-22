package lr0parser.model;

import java.util.*;

/**
 * Constructs the canonical LR(0) DFA (collection of sets of items).
 * Implements CLOSURE and GOTO operations.
 */
public class DFA {
    private final Grammar grammar;
    private final List<State> states;
    private final List<String[]> transitionLog; // [fromId, symbol, toId]

    public DFA(Grammar grammar) {
        this.grammar = grammar;
        this.states = new ArrayList<>();
        this.transitionLog = new ArrayList<>();
        build();
    }

    /**
     * CLOSURE operation: given a set of items, adds all reachable items.
     */
    public Set<Item> closure(Set<Item> items) {
        Set<Item> result = new LinkedHashSet<>(items);
        Queue<Item> worklist = new LinkedList<>(items);

        while (!worklist.isEmpty()) {
            Item item = worklist.poll();
            String sym = item.getSymbolAfterDot();

            if (sym != null && grammar.getNonTerminals().contains(sym)) {
                // For each production B -> .alpha where B = sym
                for (Production p : grammar.getProductionsFor(sym)) {
                    Item newItem = new Item(p, 0);
                    if (result.add(newItem)) {
                        worklist.add(newItem);
                    }
                }
            }
        }
        return result;
    }

    /**
     * GOTO operation: move from a set of items over a symbol.
     */
    public Set<Item> gotoSet(Set<Item> items, String symbol) {
        Set<Item> moved = new LinkedHashSet<>();
        for (Item item : items) {
            if (symbol.equals(item.getSymbolAfterDot())) {
                moved.add(item.advance());
            }
        }
        return moved.isEmpty() ? Collections.emptySet() : closure(moved);
    }

    /**
     * Builds the complete LR(0) DFA.
     */
    private void build() {
        // Start with augmented production: S' -> . S
        Production augProd = grammar.getProductions().get(0);
        Item startItem = new Item(augProd, 0);
        Set<Item> startSet = closure(new LinkedHashSet<>(Collections.singleton(startItem)));

        State i0 = new State(0, startSet);
        states.add(i0);

        Queue<State> worklist = new LinkedList<>();
        worklist.add(i0);

        // Track item sets already created (by their content)
        Map<Set<Item>, State> stateMap = new LinkedHashMap<>();
        stateMap.put(startSet, i0);

        while (!worklist.isEmpty()) {
            State state = worklist.poll();

            // Find all symbols that appear after a dot
            Set<String> symbols = new LinkedHashSet<>();
            for (Item item : state.getItems()) {
                if (!item.isComplete()) symbols.add(item.getSymbolAfterDot());
            }

            for (String sym : symbols) {
                Set<Item> gotoItems = gotoSet(state.getItems(), sym);
                if (gotoItems.isEmpty()) continue;

                State target;
                if (stateMap.containsKey(gotoItems)) {
                    target = stateMap.get(gotoItems);
                } else {
                    target = new State(states.size(), gotoItems);
                    states.add(target);
                    stateMap.put(gotoItems, target);
                    worklist.add(target);
                }

                state.addTransition(sym, target);
                transitionLog.add(new String[]{
                    String.valueOf(state.getId()), sym, String.valueOf(target.getId())
                });
            }
        }
    }

    public List<State> getStates() { return states; }
    public Grammar getGrammar() { return grammar; }
    public List<String[]> getTransitionLog() { return transitionLog; }

    public State getState(int id) {
        for (State s : states) if (s.getId() == id) return s;
        return null;
    }
}
