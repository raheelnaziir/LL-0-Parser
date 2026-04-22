package lr0parser.util;

import lr0parser.model.*;

import java.awt.*;
import java.util.*;
import java.util.List;

/**
 * Computes the layout (positions) of DFA states for visualization.
 * Uses a layered BFS-based layout algorithm similar to textbook diagrams.
 */
public class DFALayout {
    public static final int STATE_PADDING = 10;
    public static final int STATE_SPACING_X = 60;
    public static final int STATE_SPACING_Y = 50;
    public static final int FONT_SIZE = 13;
    public static final int HEADER_HEIGHT = 22;

    /**
     * Assigns positions to all states in the DFA using a layered layout.
     */
    public static Dimension layout(DFA dfa, FontMetrics fm) {
        List<State> states = dfa.getStates();

        // Calculate state dimensions based on items
        for (State state : states) {
            int maxWidth = fm.stringWidth(state.getName()) + STATE_PADDING * 2;
            for (Item item : state.getItems()) {
                int w = fm.stringWidth(item.toDisplayString()) + STATE_PADDING * 2;
                if (w > maxWidth) maxWidth = w;
            }
            state.setWidth(Math.max(maxWidth, 160));
            state.setHeight(HEADER_HEIGHT + state.getItems().size() * (FONT_SIZE + 4) + STATE_PADDING);
        }

        // BFS layered layout
        Map<Integer, Integer> layers = new LinkedHashMap<>();
        Map<Integer, List<State>> layerMap = new LinkedHashMap<>();
        Queue<State> queue = new LinkedList<>();
        Set<Integer> visited = new HashSet<>();

        layers.put(0, 0);
        queue.add(states.get(0));
        visited.add(0);

        while (!queue.isEmpty()) {
            State cur = queue.poll();
            int layer = layers.get(cur.getId());

            layerMap.computeIfAbsent(layer, k -> new ArrayList<>()).add(cur);

            for (Map.Entry<String, State> e : cur.getTransitions().entrySet()) {
                State next = e.getValue();
                if (!visited.contains(next.getId())) {
                    visited.add(next.getId());
                    layers.put(next.getId(), layer + 1);
                    queue.add(next);
                }
            }
        }

        // Place unvisited states
        int maxLayer = layerMap.isEmpty() ? 0 : Collections.max(layerMap.keySet());
        for (State s : states) {
            if (!visited.contains(s.getId())) {
                maxLayer++;
                layers.put(s.getId(), maxLayer);
                layerMap.computeIfAbsent(maxLayer, k -> new ArrayList<>()).add(s);
            }
        }

        // Calculate positions
        int totalWidth = 0;
        int totalHeight = 0;
        int x = 40;

        int numLayers = layerMap.size();
        int[] layerHeights = new int[numLayers];

        for (int layer = 0; layer < numLayers; layer++) {
            List<State> layerStates = layerMap.getOrDefault(layer, Collections.emptyList());
            int layerMaxWidth = 0;
            int y = 40;
            for (State s : layerStates) {
                s.setPosition(x, y);
                y += s.getHeight() + STATE_SPACING_Y;
                if (s.getWidth() > layerMaxWidth) layerMaxWidth = s.getWidth();
            }
            layerHeights[layer] = y;
            x += layerMaxWidth + STATE_SPACING_X;
            if (y > totalHeight) totalHeight = y;
        }
        totalWidth = x + 40;

        return new Dimension(totalWidth, totalHeight);
    }
}
