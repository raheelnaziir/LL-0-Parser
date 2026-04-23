package lr0parser.model;

import java.util.*;

/**
 * Generates the LR(0) Parsing Table (ACTION and GOTO).
 * Detects shift-reduce and reduce-reduce conflicts.
 */
public class ParserTable {
    private final DFA dfa;
    private final Grammar grammar;

    // ACTION table: state -> terminal -> action string
    private final Map<Integer, Map<String, String>> actionTable;
    // GOTO table: state -> non-terminal -> state id
    private final Map<Integer, Map<String, Integer>> gotoTable;

    private final List<String> conflicts;
    private final List<String> terminals;
    private final List<String> nonTerminals;

    public static final String ACCEPT = "acc";

    public ParserTable(DFA dfa) {
        this.dfa = dfa;
        this.grammar = dfa.getGrammar();
        this.actionTable = new LinkedHashMap<>();
        this.gotoTable = new LinkedHashMap<>();
        this.conflicts = new ArrayList<>();

        // Prepare ordered terminal list (add $ at end)
        terminals = new ArrayList<>(grammar.getTerminals());
        if (!terminals.contains("$")) terminals.add("$");

        // Non-terminals except augmented start
        nonTerminals = new ArrayList<>();
        for (String nt : grammar.getNonTerminals()) {
            if (!nt.equals(grammar.getAugmentedStart())) nonTerminals.add(nt);
        }

        build();
    }

    private void build() {
        String augStart = grammar.getAugmentedStart();
        String origStart = grammar.getStartSymbol();

        for (State state : dfa.getStates()) {
            int sid = state.getId();
            actionTable.put(sid, new LinkedHashMap<>());
            gotoTable.put(sid, new LinkedHashMap<>());

            for (Item item : state.getItems()) {
                if (item.isComplete()) {
                    String lhs = item.getProduction().getLhs();

                    if (lhs.equals(augStart)) {
                        // Accept action on ALL terminals (LR(0) reduces on all terminals)
                        for (String term : terminals) {
                            setAction(sid, term, ACCEPT, state);
                        }
                    } else {
                        // Reduce action: r<production_index>
                        int prodIdx = grammar.getProductions().indexOf(item.getProduction());
                        String reduceAction = "r" + prodIdx;
                        // Add reduce for all terminals (LR(0): reduce on all)
                        for (String term : terminals) {
                            setAction(sid, term, reduceAction, state);
                        }
                    }
                }
            }

         // Shift/Goto from transitions
            for (Map.Entry<String, State> entry : state.getTransitions().entrySet()) {
                String sym = entry.getKey();
                State target = entry.getValue();

                if (grammar.getTerminals().contains(sym)) {
                    // Skip shift if this state is already an accepting state
                    // Accepting state takes full priority — no shifts allowed
                    boolean isAcceptingState = actionTable.get(sid).values()
                            .stream().anyMatch(a -> a.equals(ACCEPT));
                    if (isAcceptingState) continue;

                    String shiftAction = "s" + target.getId();
                    setAction(sid, sym, shiftAction, state);
                } else if (grammar.getNonTerminals().contains(sym) && !sym.equals(augStart)) {
                    gotoTable.get(sid).put(sym, target.getId());
                }
            }
        }
    }

    private void setAction(int state, String terminal, String action, State stateObj) {
        Map<String, String> row = actionTable.get(state);
        String existing = row.get(terminal);
        if (existing != null && !existing.equals(action)) {
            // Conflict detected
            String conflictType;
            boolean existingIsShift = existing.startsWith("s");
            boolean newIsShift = action.startsWith("s");

            if (existingIsShift != newIsShift) {
                conflictType = "Shift-Reduce conflict";
            } else {
                conflictType = "Reduce-Reduce conflict";
            }

            String msg = conflictType + " in state I" + state +
                    " on terminal '" + terminal + "'" +
                    " (existing: " + existing + ", new: " + action + ")";

            if (!conflicts.contains(msg)) conflicts.add(msg);

            // Mark conflict in table
            row.put(terminal, existing + "/" + action + " [CONFLICT]");
        } else {
            row.put(terminal, action);
        }
    }

    public Map<Integer, Map<String, String>> getActionTable() { return actionTable; }
    public Map<Integer, Map<String, Integer>> getGotoTable() { return gotoTable; }
    public List<String> getConflicts() { return conflicts; }
    public List<String> getTerminals() { return terminals; }
    public List<String> getNonTerminals() { return nonTerminals; }
    public boolean hasConflicts() { return !conflicts.isEmpty(); }

    public String getAction(int state, String terminal) {
        Map<String, String> row = actionTable.get(state);
        return row != null ? row.getOrDefault(terminal, "") : "";
    }

    public int getGoto(int state, String nonTerminal) {
        Map<String, Integer> row = gotoTable.get(state);
        return (row != null && row.containsKey(nonTerminal)) ? row.get(nonTerminal) : -1;
    }
}
