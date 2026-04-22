package lr0parser.model;

import java.util.*;

/**
 * Represents a Context-Free Grammar (CFG).
 * Stores productions, terminals, non-terminals, and the augmented start symbol.
 */
public class Grammar {
    private List<Production> productions;
    private Set<String> terminals;
    private Set<String> nonTerminals;
    private String startSymbol;
    private String augmentedStart;

    public Grammar() {
        productions = new ArrayList<>();
        terminals = new LinkedHashSet<>();
        nonTerminals = new LinkedHashSet<>();
    }

    /**
     * Parses grammar from raw text input.
     * Format: "E -> E + T | T"
     */
    public static Grammar parse(String text) throws Exception {
        Grammar g = new Grammar();
        String[] lines = text.trim().split("\\n");

        if (lines.length == 0 || text.trim().isEmpty()) {
            throw new Exception("Grammar is empty.");
        }

        boolean first = true;
        for (String line : lines) {
            line = line.trim();
            if (line.isEmpty()) continue;

            if (!line.contains("->")) {
                throw new Exception("Invalid production: '" + line + "'. Expected format: A -> B C | D");
            }

            String[] parts = line.split("->", 2);
            if (parts.length != 2) throw new Exception("Invalid production: " + line);

            String lhs = parts[0].trim();
            if (lhs.isEmpty()) throw new Exception("Empty LHS in: " + line);

            g.nonTerminals.add(lhs);
            if (first) {
                g.startSymbol = lhs;
                first = false;
            }

            String[] alternatives = parts[1].split("\\|");
            for (String alt : alternatives) {
                List<String> symbols = new ArrayList<>();
                String[] tokens = alt.trim().split("\\s+");
                for (String tok : tokens) {
                    if (!tok.isEmpty()) symbols.add(tok);
                }
                if (symbols.isEmpty()) throw new Exception("Empty RHS in: " + line);
                g.productions.add(new Production(lhs, symbols));
            }
        }

        if (g.startSymbol == null) throw new Exception("No start symbol found.");

        // Determine terminals: symbols that appear in RHS but not as non-terminals
        for (Production p : g.productions) {
            for (String sym : p.getRhs()) {
                if (!g.nonTerminals.contains(sym)) {
                    g.terminals.add(sym);
                }
            }
        }

        // Augment grammar: add S' -> S
        g.augmentedStart = g.startSymbol + "'";
        // Ensure unique augmented start
        while (g.nonTerminals.contains(g.augmentedStart)) {
            g.augmentedStart = g.augmentedStart + "'";
        }

        Production augProd = new Production(g.augmentedStart,
                Collections.singletonList(g.startSymbol));
        g.productions.add(0, augProd);
        g.nonTerminals.add(g.augmentedStart);

        return g;
    }

    public List<Production> getProductions() { return productions; }
    public Set<String> getTerminals() { return terminals; }
    public Set<String> getNonTerminals() { return nonTerminals; }
    public String getStartSymbol() { return startSymbol; }
    public String getAugmentedStart() { return augmentedStart; }

    public List<Production> getProductionsFor(String nonTerminal) {
        List<Production> result = new ArrayList<>();
        for (Production p : productions) {
            if (p.getLhs().equals(nonTerminal)) result.add(p);
        }
        return result;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        for (Production p : productions) sb.append(p).append("\n");
        return sb.toString();
    }
}
