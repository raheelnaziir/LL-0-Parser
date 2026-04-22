package lr0parser.gui;

import lr0parser.model.*;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;

public class MainWindow extends JFrame {

    private static final Color BG         = new Color(10, 15, 28);
    private static final Color HEADER_BG  = new Color(15, 22, 45);
    private static final Color ACCENT     = new Color(60, 130, 220);
    private static final Color TEXT_FG    = new Color(200, 225, 255);
    private static final Color DIVIDER    = new Color(35, 55, 100);

    private GrammarInputPanel grammarPanel;
    private DFACanvas dfaCanvas;
    private ParsingTablePanel tablePanel;
    private SimulationPanel simPanel;
    private JLabel conflictWarning;

    public MainWindow() {
        super("LR(0) Parser Simulator");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1100, 700));
        setPreferredSize(new Dimension(1400, 850));
        getContentPane().setBackground(BG);
        setLayout(new BorderLayout(0, 0));

        buildMenuBar();
        buildUI();

        pack();
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private void buildMenuBar() {
        JMenuBar menuBar = new JMenuBar();
        menuBar.setBackground(new Color(15, 22, 45));
        menuBar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, DIVIDER));

        JMenu fileMenu = createMenu("File");
        JMenuItem exitItem = createMenuItem("Exit");
        exitItem.addActionListener(e -> System.exit(0));
        fileMenu.add(exitItem);

        JMenu viewMenu = createMenu("View");
        JMenuItem zoomInItem  = createMenuItem("Zoom In  (+)");
        JMenuItem zoomOutItem = createMenuItem("Zoom Out (-)");
        JMenuItem resetItem   = createMenuItem("Reset View");
        zoomInItem .addActionListener(e -> dfaCanvas.zoomIn());
        zoomOutItem.addActionListener(e -> dfaCanvas.zoomOut());
        resetItem  .addActionListener(e -> dfaCanvas.resetView());
        viewMenu.add(zoomInItem);
        viewMenu.add(zoomOutItem);
        viewMenu.addSeparator();
        viewMenu.add(resetItem);

        JMenu helpMenu = createMenu("Help");
        JMenuItem aboutItem = createMenuItem("About");
        aboutItem.addActionListener(e -> showAbout());
        helpMenu.add(aboutItem);

        menuBar.add(fileMenu);
        menuBar.add(viewMenu);
        menuBar.add(helpMenu);
        setJMenuBar(menuBar);

        // Keyboard shortcuts
        getRootPane().registerKeyboardAction(
            e -> dfaCanvas.zoomIn(), KeyStroke.getKeyStroke('+'), JComponent.WHEN_IN_FOCUSED_WINDOW);
        getRootPane().registerKeyboardAction(
            e -> dfaCanvas.zoomOut(), KeyStroke.getKeyStroke('-'), JComponent.WHEN_IN_FOCUSED_WINDOW);
        getRootPane().registerKeyboardAction(
            e -> dfaCanvas.resetView(), KeyStroke.getKeyStroke('0'), JComponent.WHEN_IN_FOCUSED_WINDOW);
    }

    private JMenu createMenu(String text) {
        JMenu m = new JMenu(text);
        m.setForeground(new Color(160, 200, 255));
        m.setFont(new Font("Monospaced", Font.PLAIN, 12));
        return m;
    }

    private JMenuItem createMenuItem(String text) {
        JMenuItem item = new JMenuItem(text);
        item.setBackground(new Color(20, 30, 55));
        item.setForeground(new Color(180, 215, 255));
        item.setFont(new Font("Monospaced", Font.PLAIN, 12));
        return item;
    }

    private void buildUI() {
        // Top title banner
        JPanel titleBar = buildTitleBar();
        add(titleBar, BorderLayout.NORTH);

        // Main split layout
        JSplitPane mainSplit = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        mainSplit.setBackground(BG);
        mainSplit.setBorder(null);
        mainSplit.setDividerSize(5);
        mainSplit.setDividerLocation(320);
        mainSplit.setContinuousLayout(true);

        // LEFT: Grammar + Simulation
        JPanel leftPanel = new JPanel(new BorderLayout(0, 4));
        leftPanel.setBackground(BG);
        leftPanel.setPreferredSize(new Dimension(320, 0));

        grammarPanel = new GrammarInputPanel();
        dfaCanvas    = new DFACanvas();
        simPanel     = new SimulationPanel(dfaCanvas);

        grammarPanel.getBuildButton().addActionListener(e -> buildDFA());

        leftPanel.add(grammarPanel, BorderLayout.NORTH);
        leftPanel.add(simPanel, BorderLayout.CENTER);

        // RIGHT: DFA + Table (vertical split)
        JSplitPane rightSplit = new JSplitPane(JSplitPane.VERTICAL_SPLIT);
        rightSplit.setBorder(null);
        rightSplit.setBackground(BG);
        rightSplit.setDividerSize(5);
        rightSplit.setDividerLocation(500);
        rightSplit.setContinuousLayout(true);

        // DFA canvas with scroll
        JScrollPane dfaScroll = new JScrollPane(dfaCanvas);
        //dfaScroll.setBackground(DFACanvas.BG_COLOR);
        //dfaScroll.getViewport().setBackground(DFACanvas.BG_COLOR);
        dfaScroll.setBackground(Color.WHITE);
        dfaScroll.getViewport().setBackground(Color.WHITE);
        dfaScroll.setBorder(BorderFactory.createLineBorder(DIVIDER, 1));
        dfaScroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        dfaScroll.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        styleScrollBar(dfaScroll);

        // DFA zoom controls overlay
        JPanel dfaPanel = new JPanel(new BorderLayout(0, 0));
        dfaPanel.setBackground(BG);
        dfaPanel.add(buildDFAToolbar(), BorderLayout.NORTH);
        dfaPanel.add(dfaScroll, BorderLayout.CENTER);

        // Conflict warning banner (hidden by default)
        conflictWarning = new JLabel();
        conflictWarning.setFont(new Font("Monospaced", Font.BOLD, 12));
        conflictWarning.setForeground(new Color(255, 100, 80));
        conflictWarning.setBackground(new Color(60, 15, 15));
        conflictWarning.setOpaque(true);
        conflictWarning.setBorder(BorderFactory.createEmptyBorder(5, 12, 5, 12));
        conflictWarning.setVisible(false);
        dfaPanel.add(conflictWarning, BorderLayout.SOUTH);

        // Parsing table
        tablePanel = new ParsingTablePanel();

        rightSplit.setTopComponent(dfaPanel);
        rightSplit.setBottomComponent(tablePanel);

        mainSplit.setLeftComponent(leftPanel);
        mainSplit.setRightComponent(rightSplit);

        add(mainSplit, BorderLayout.CENTER);

        // Status bar
        add(buildStatusBar(), BorderLayout.SOUTH);
    }

    private JPanel buildTitleBar() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(HEADER_BG);
        panel.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, DIVIDER));

        JLabel title = new JLabel("  LR(0) Parser");
        title.setFont(new Font("Monospaced", Font.BOLD, 20));
        title.setForeground(Color.WHITE);
        title.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));

        panel.add(title, BorderLayout.WEST);
        return panel;
    }

    private JPanel buildDFAToolbar() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        bar.setBackground(new Color(18, 25, 45));
        bar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, DIVIDER));

        JLabel lbl = new JLabel("  DFA VISUALIZATION");
        lbl.setFont(new Font("Monospaced", Font.BOLD, 15));
        lbl.setForeground(Color.WHITE);
        bar.add(lbl);

        bar.add(Box.createHorizontalStrut(20));

        JButton zoomIn  = createToolbarBtn("+", "Zoom In");
        JButton zoomOut = createToolbarBtn("−", "Zoom Out");
        JButton reset   = createToolbarBtn("⊙", "Reset View");

        zoomIn .addActionListener(e -> dfaCanvas.zoomIn());
        zoomOut.addActionListener(e -> dfaCanvas.zoomOut());
        reset  .addActionListener(e -> dfaCanvas.resetView());

        bar.add(zoomIn);
        bar.add(zoomOut);
        bar.add(reset);

        return bar;
    }

    private JButton createToolbarBtn(String text, String tooltip) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Monospaced", Font.BOLD, 13));
        btn.setBackground(new Color(30, 50, 100));
        btn.setForeground(new Color(130, 180, 255));
        btn.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(50, 90, 160), 1),
            BorderFactory.createEmptyBorder(3, 8, 3, 8)
        ));
        btn.setFocusPainted(false);
        btn.setToolTipText(tooltip);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private JPanel buildStatusBar() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 3));
        bar.setBackground(new Color(10, 15, 28));
        bar.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, DIVIDER));

        return bar;
    }

    private void styleScrollBar(JScrollPane sp) {
        sp.getVerticalScrollBar().setBackground(new Color(18, 25, 45));
        sp.getHorizontalScrollBar().setBackground(new Color(18, 25, 45));
    }

    private void buildDFA() {
        String text = grammarPanel.getGrammarText().trim();
        if (text.isEmpty()) {
            grammarPanel.setFeedback("Please enter a grammar.", true);
            return;
        }

        try {
            Production.resetCounter();
            Grammar grammar = Grammar.parse(text);
            DFA dfa = new DFA(grammar);
            ParserTable table = new ParserTable(dfa);

            dfaCanvas.setDFA(dfa);
            tablePanel.setParserTable(table);
            simPanel.setDFA(dfa);

            int stateCount = dfa.getStates().size();
            int transCount = dfa.getTransitionLog().size();

            grammarPanel.setFeedback(
                "✓ Built: " + stateCount + " states, " + transCount + " transitions.",
                false
            );

            if (table.hasConflicts()) {
                StringBuilder sb = new StringBuilder("Grammar is NOT LR(0):  ");
                for (String c : table.getConflicts()) sb.append(c).append("   ");
                conflictWarning.setText(sb.toString());
                conflictWarning.setVisible(true);
            } else {
                conflictWarning.setVisible(false);
            }

        } catch (Exception ex) {
            grammarPanel.setFeedback("Error: " + ex.getMessage(), true);
            JOptionPane.showMessageDialog(this,
                "Grammar Error:\n" + ex.getMessage(),
                "Invalid Grammar", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showAbout() {
        String msg = "<html><body style='font-family:Courier New;padding:10px;'>" +
            "<b>LR(0) Parser Simulator</b><br><br>" +
            "A complete LR(0) parsing tool with:<br>" +
            "• Canonical item set construction<br>" +
            "• DFA visualization with zoom/pan<br>" +
            "• ACTION/GOTO table generation<br>" +
            "• Conflict detection<br>" +
            "• Real-time animation<br><br>" +
            "<b>Controls:</b><br>" +
            "• Mouse wheel: Zoom DFA<br>" +
            "• Right-drag: Pan DFA<br>" +
            "• +/- keys: Zoom in/out<br>" +
            "</body></html>";
        JOptionPane.showMessageDialog(this, msg, "About", JOptionPane.INFORMATION_MESSAGE);
    }
}
