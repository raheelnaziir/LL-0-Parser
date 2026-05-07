package lr0parser.gui;

import lr0parser.model.*;

import javax.swing.*;
import javax.swing.Timer;
import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.util.List;


public class SimulationPanel extends JPanel {

    private static final Color BG        = new Color(15, 20, 35);
    private static final Color PANEL_BG  = new Color(20, 28, 50);
    private static final Color HEADER_BG = new Color(30, 50, 100);
    private static final Color TEXT_FG   = new Color(200, 230, 255);

    private JButton startBtn, pauseBtn, resetBtn, stepBtn;
    private JSlider speedSlider;
    private JLabel statusLabel;
    private JLabel stateLabel;
    private JTextArea logArea;
    private JProgressBar progressBar;

    private DFA dfa;
    private DFACanvas canvas;
    private Timer timer;
    private List<int[]> transitionSequence; // [fromId, toId]
    private List<String> symbolSequence;
    private int currentStep = 0;
    private boolean running = false;
    private boolean paused = false;

    public SimulationPanel(DFACanvas canvas) {
        this.canvas = canvas;
        setLayout(new BorderLayout(0, 4));
        setBackground(BG);
        setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        // Header
        JLabel header = new JLabel("  SIMULATION CONTROLS");
        header.setFont(new Font("Courier New", Font.BOLD, 15));
        header.setForeground(Color.WHITE);
        header.setBackground(HEADER_BG);
        header.setOpaque(true);
        header.setBorder(BorderFactory.createEmptyBorder(7, 10, 7, 10));
        add(header, BorderLayout.NORTH);

        JPanel centerPanel = new JPanel();
        centerPanel.setLayout(new BoxLayout(centerPanel, BoxLayout.Y_AXIS));
        centerPanel.setBackground(BG);

        // Buttons row
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 6));
        btnPanel.setBackground(BG);

        startBtn = createSimButton("▶ Start",    new Color(30, 80, 50),  new Color(80, 220, 120));
        pauseBtn = createSimButton("⏸ Pause",   new Color(80, 65, 20), new Color(220, 180, 60));
        resetBtn = createSimButton("⟳ Reset",    new Color(60, 30, 30), new Color(220, 100, 80));
        stepBtn  = createSimButton("▶| Step",    new Color(30, 50, 90), new Color(100, 160, 255));

        pauseBtn.setEnabled(false);

        startBtn.addActionListener(e -> startSimulation());
        pauseBtn.addActionListener(e -> togglePause());
        resetBtn.addActionListener(e -> resetSimulation());
        stepBtn.addActionListener(e -> stepSimulation());

        
        btnPanel.add(startBtn);
        btnPanel.add(pauseBtn);
        btnPanel.add(stepBtn);
        btnPanel.add(resetBtn);

        // Speed slider
        JPanel speedPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        speedPanel.setBackground(BG);
        JLabel speedLabel = new JLabel("Speed:");
        speedLabel.setForeground(new Color(120, 160, 220));
        speedLabel.setFont(new Font("Monospaced", Font.PLAIN, 11));
        speedSlider = new JSlider(100, 2000, 2000);
        speedSlider.setBackground(BG);
        speedSlider.setForeground(new Color(100, 160, 255));
        speedSlider.setPreferredSize(new Dimension(120, 25));
        speedSlider.setInverted(true); // Invert: right = faster
        speedSlider.addChangeListener(e -> {
            if (timer != null) timer.setDelay(speedSlider.getValue());
        });
        JLabel slowLbl = new JLabel("Slow");
        JLabel fastLbl = new JLabel("Fast");
        slowLbl.setForeground(new Color(100, 130, 180)); slowLbl.setFont(new Font("Monospaced", Font.PLAIN, 10));
        fastLbl.setForeground(new Color(100, 130, 180)); fastLbl.setFont(new Font("Monospaced", Font.PLAIN, 10));
        speedPanel.add(speedLabel);
        speedPanel.add(slowLbl);
        speedPanel.add(speedSlider);
        speedPanel.add(fastLbl);

        // State display
        stateLabel = new JLabel(" Current State: —");
        stateLabel.setFont(new Font("Courier New", Font.BOLD, 15));
        stateLabel.setForeground(new Color(100, 200, 255));
        stateLabel.setBackground(PANEL_BG);
        stateLabel.setOpaque(true);
        stateLabel.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        stateLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        stateLabel.setHorizontalAlignment(SwingConstants.LEFT);

        // Progress bar
        progressBar = new JProgressBar(0, 100);
        progressBar.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        progressBar.setBackground(new Color(20, 30, 60));
        progressBar.setForeground(new Color(60, 150, 255));
        progressBar.setBorder(BorderFactory.createLineBorder(new Color(40, 70, 130)));
        progressBar.setStringPainted(false);

        // Status label
        statusLabel = new JLabel("  Select a grammar and build the DFA to begin simulation.");
        statusLabel.setFont(new Font("Monospaced", Font.ITALIC, 11));
        statusLabel.setForeground(new Color(100, 140, 200));
        statusLabel.setBackground(PANEL_BG);
        statusLabel.setOpaque(true);
        statusLabel.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));

        // Transition log
        JLabel logHeader = new JLabel("  Transition Log:");
        logHeader.setFont(new Font("Courier New", Font.BOLD, 11));
        logHeader.setForeground(new Color(120, 160, 220));
        logHeader.setAlignmentX(Component.LEFT_ALIGNMENT);
        logHeader.setHorizontalAlignment(SwingConstants.LEFT);

        logArea = new JTextArea(4, 30);
        logArea.setComponentOrientation(ComponentOrientation.LEFT_TO_RIGHT);
        //logArea.setBackground(new Color(12, 18, 32));
        logArea.setBackground(Color.WHITE);
        logArea.setForeground(Color.BLACK);
        logArea.setFont(new Font("Monospaced", Font.PLAIN, 13));
        logArea.setEditable(false);
        logArea.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));

        JScrollPane logScroll = new JScrollPane(logArea);
        logScroll.setBorder(BorderFactory.createLineBorder(new Color(40, 70, 130), 1));
        logScroll.setPreferredSize(new Dimension(0, 90));
        logScroll.setAlignmentX(Component.LEFT_ALIGNMENT);

        centerPanel.add(btnPanel);
        centerPanel.add(speedPanel);
        centerPanel.add(stateLabel);
        centerPanel.add(Box.createVerticalStrut(3));
        centerPanel.add(progressBar);
        centerPanel.add(Box.createVerticalStrut(3));
        centerPanel.add(logHeader);
        centerPanel.add(logScroll);

        add(centerPanel, BorderLayout.CENTER);
        add(statusLabel, BorderLayout.SOUTH);

        // Init timer
        timer = new Timer(800, e -> advanceStep());
        timer.setInitialDelay(0);
        
        btnPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        speedPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
    }

    public void setDFA(DFA dfa) {
        this.dfa = dfa;
        resetSimulation();
        buildTransitionSequence();
        startBtn.setEnabled(true);
        stepBtn.setEnabled(true);
        setStatus("Ready to simulate. Click Start or Step.", false);
    }

    private void buildTransitionSequence() {
        transitionSequence = new ArrayList<>();
        symbolSequence = new ArrayList<>();
        if (dfa == null) return;

        // BFS traversal of transitions
        Set<String> visited = new LinkedHashSet<>();
        Queue<State> queue = new LinkedList<>();
        queue.add(dfa.getState(0));

        while (!queue.isEmpty()) {
            State cur = queue.poll();
            for (Map.Entry<String, State> e : cur.getTransitions().entrySet()) {
                String key = cur.getId() + "-" + e.getKey() + "-" + e.getValue().getId();
                if (!visited.contains(key)) {
                    visited.add(key);
                    transitionSequence.add(new int[]{cur.getId(), e.getValue().getId()});
                    symbolSequence.add(e.getKey());
                    queue.add(e.getValue());
                }
            }
        }

        progressBar.setMaximum(Math.max(transitionSequence.size(), 1));
    }

    private void startSimulation() {
        if (dfa == null) return;
        if (currentStep >= transitionSequence.size()) resetSimulation();
        running = true;
        paused = false;
        startBtn.setEnabled(false);
        pauseBtn.setEnabled(true);
        timer.setDelay(speedSlider.getValue());
        timer.start();
        setStatus("Simulation running...", false);

        // Highlight initial state
        canvas.highlightState(0);
        stateLabel.setText("  Current State: I0");
        logArea.append("→ Starting at I0\n");
    }

    private void togglePause() {
        if (!running) return;
        paused = !paused;
        if (paused) {
            timer.stop();
            pauseBtn.setText("▶ Resume");
            setStatus("Paused at step " + currentStep + "/" + transitionSequence.size(), false);
        } else {
            timer.start();
            pauseBtn.setText("⏸ Pause");
            setStatus("Simulation running...", false);
        }
    }

    private void resetSimulation() {
        timer.stop();
        running = false;
        paused = false;
        currentStep = 0;
        startBtn.setEnabled(dfa != null);
        pauseBtn.setEnabled(false);
        pauseBtn.setText("⏸ Pause");
        progressBar.setValue(0);
        canvas.clearHighlights();
        stateLabel.setText("  Current State: —");
        logArea.setText("");
        setStatus("Simulation reset.", false);
    }

    private void stepSimulation() {
        if (dfa == null) return;
        if (currentStep >= transitionSequence.size()) {
            setStatus("Simulation complete!", false);
            return;
        }
        timer.stop();
        running = false;
        paused = false;
        pauseBtn.setEnabled(false);
        startBtn.setEnabled(true);
        advanceStep();
    }

    private void advanceStep() {
        if (currentStep >= transitionSequence.size()) {
            timer.stop();
            running = false;
            startBtn.setEnabled(true);
            pauseBtn.setEnabled(false);
            canvas.clearHighlights();
            setStatus("✓ Simulation complete! All " + transitionSequence.size() + " transitions traversed.", false);
            stateLabel.setText("  Current State: Done");
            return;
        }

        int[] trans = transitionSequence.get(currentStep);
        String sym = symbolSequence.get(currentStep);
        int fromId = trans[0];
        int toId   = trans[1];

        canvas.highlightState(toId);
        canvas.highlightTransition(fromId, sym);

        State toState = dfa.getState(toId);
        stateLabel.setText("  Current State: I" + toId + "  (via '" + sym + "' from I" + fromId + ")");
        logArea.append("  I" + fromId + " --[" + sym + "]--> I" + toId + "\n");
        logArea.setCaretPosition(logArea.getDocument().getLength()); // auto-scroll

        currentStep++;
        progressBar.setValue(currentStep);
        setStatus("Step " + currentStep + " / " + transitionSequence.size() +
            "  |  I" + fromId + " → I" + toId + " on '" + sym + "'", false);
    }

    private void setStatus(String msg, boolean isError) {
        statusLabel.setText("  " + msg);
        statusLabel.setForeground(isError ? new Color(255, 100, 100) : new Color(100, 180, 255));
    }

    private JButton createSimButton(String text, Color bg, Color fg) {
        JButton btn = new JButton(text);
        btn.setBackground(Color.WHITE);
        btn.setForeground(Color.BLACK);
        btn.setFont(new Font("Monospaced", Font.BOLD, 13));
        btn.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(fg.darker(), 1),
            BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { if (btn.isEnabled()) btn.setBackground(new Color(220, 220, 220)); }
            @Override public void mouseExited(MouseEvent e)  { btn.setBackground(Color.WHITE); }
        });
        btn.setOpaque(true);
        btn.setBorderPainted(true);
        return btn;
    }
}
