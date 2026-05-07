package lr0parser.gui;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;

public class GrammarInputPanel extends JPanel {

    private static final Color BG         = new Color(15, 20, 35);
    private static final Color PANEL_BG   = new Color(20, 28, 50);
    private static final Color HEADER_BG  = new Color(30, 50, 100);
    private static final Color INPUT_BG   = new Color(12, 18, 32);
    private static final Color INPUT_FG   = new Color(200, 230, 255);
    private static final Color CARET_COLOR= new Color(100, 180, 255);
    private static final Color BORDER_COL = new Color(50, 90, 160);

    private JTextArea grammarArea;
    private JButton buildButton;
    private JButton clearButton;
    private JLabel feedbackLabel;

    public GrammarInputPanel() {
        setLayout(new BorderLayout(0, 5));
        setBackground(BG);
        setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        // Header
        JLabel header = new JLabel("  GRAMMAR INPUT");
        header.setFont(new Font("Monospaced", Font.BOLD, 15));
        header.setForeground(new Color(150, 200, 255));
        header.setForeground(Color.WHITE);
        header.setBackground(HEADER_BG);
        header.setOpaque(true);
        header.setBorder(BorderFactory.createEmptyBorder(7, 10, 7, 10));
        add(header, BorderLayout.NORTH);

        // Text area
        grammarArea = new JTextArea(8, 30);
        grammarArea.setBackground(INPUT_BG);
        grammarArea.setForeground(INPUT_FG);
        grammarArea.setCaretColor(CARET_COLOR);
        grammarArea.setFont(new Font("Courier New", Font.PLAIN, 14));
        grammarArea.setLineWrap(false);
        grammarArea.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
        grammarArea.setSelectionColor(new Color(60, 100, 180));

        // Default grammar example
        grammarArea.setText("E -> E + T | T\nT -> id");

        JScrollPane scrollPane = new JScrollPane(grammarArea);
        scrollPane.setBorder(BorderFactory.createLineBorder(BORDER_COL, 1));
        scrollPane.setBackground(INPUT_BG);
        scrollPane.getViewport().setBackground(INPUT_BG);
        add(scrollPane, BorderLayout.CENTER);

        // Bottom: buttons + feedback
        JPanel bottomPanel = new JPanel(new BorderLayout(0, 4));
        bottomPanel.setBackground(BG);

        // Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 6));
        buttonPanel.setBackground(BG);

        buildButton = createButton(" Build DFA", new Color(40, 100, 60), new Color(80, 200, 120));
        clearButton = createButton(" Clear", new Color(80, 40, 40), new Color(200, 100, 100));

        //clearButton.addActionListener(e -> grammarArea.setText(""));
        

        buttonPanel.add(buildButton);
        buttonPanel.add(clearButton);
        buttonPanel.add(new JSeparator(SwingConstants.VERTICAL));
       
        feedbackLabel = new JLabel("  Ready.");
        feedbackLabel.setFont(new Font("Monospaced", Font.ITALIC, 11));
        feedbackLabel.setForeground(new Color(100, 160, 220));
        feedbackLabel.setBackground(PANEL_BG);
        feedbackLabel.setOpaque(true);
        feedbackLabel.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));

        //bottomPanel.add(hint, BorderLayout.NORTH);
        bottomPanel.add(buttonPanel, BorderLayout.CENTER);
        bottomPanel.add(feedbackLabel, BorderLayout.SOUTH);
        add(bottomPanel, BorderLayout.SOUTH);
    }

    private JButton createButton(String text, Color bg, Color fg) {
        JButton btn = new JButton(text);
        btn.setBackground(Color.WHITE);
        btn.setForeground(Color.BLACK);
        btn.setFont(new Font("Monospaced", Font.BOLD, 13));
        btn.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(fg.darker(), 1),
            BorderFactory.createEmptyBorder(5, 12, 5, 12)
        ));
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) {
                btn.setBackground(new Color(220, 220, 220));
            }
            @Override public void mouseExited(MouseEvent e) {
                btn.setBackground(Color.WHITE);
            }
        });
        btn.setOpaque(true);
        btn.setBorderPainted(true);
        return btn;
    }

    public String getGrammarText() { return grammarArea.getText(); }
    public JButton getBuildButton() { return buildButton; }
    public JButton getClearButton() {return clearButton; };
    public JTextArea getGrammarArea() { return grammarArea; }

    public void setFeedback(String msg, boolean isError) {
        feedbackLabel.setText("  " + msg);
        feedbackLabel.setForeground(isError ? new Color(255, 100, 100) : new Color(80, 200, 120));
    }
}
