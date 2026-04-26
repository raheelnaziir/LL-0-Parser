package lr0parser.gui;

import lr0parser.model.*;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.util.*;
import java.util.List;

public class ParsingTablePanel extends JPanel {

	private static final Color BG         = Color.WHITE;
	private static final Color HEADER_BG  = new Color(220, 230, 245);
	private static final Color ROW_ODD    = Color.WHITE;
	private static final Color ROW_EVEN   = new Color(240, 245, 255);
	private static final Color CELL_FG    = Color.BLACK;
	private static final Color HEADER_FG  = new Color(20, 50, 120);
	private static final Color ACCEPT_FG  = new Color(0, 140, 60);
	private static final Color SHIFT_FG   = new Color(0, 80, 180);
	private static final Color REDUCE_FG  = new Color(160, 100, 0);
	private static final Color CONFLICT_FG= new Color(200, 0, 0);
	private static final Color SECTION_HDR= new Color(180, 200, 230);
	private static final Color DIVIDER    = new Color(150, 180, 220);

    private JTable table;
    private JLabel statusLabel;

    public ParsingTablePanel() {
        setLayout(new BorderLayout(0, 0));
        setBackground(BG);

        JLabel title = new JLabel("  LR(0) PARSING TABLE");
        title.setFont(new Font("Monospaced", Font.BOLD, 15));
        title.setForeground(new Color(20, 50, 120));
        title.setBackground(new Color(200, 215, 240));
        title.setOpaque(true);
        title.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
        add(title, BorderLayout.NORTH);

        table = new JTable();
        table.setBackground(ROW_ODD);
        //table.setBackground(Color.WHITE);
        table.setForeground(CELL_FG);
        table.setFont(new Font("Monospaced", Font.PLAIN, 12));
        table.setRowHeight(24);
        table.setGridColor(new Color(40, 60, 100));
        table.setShowGrid(true);
        table.getTableHeader().setBackground(HEADER_BG);
        table.getTableHeader().setForeground(HEADER_FG);
        table.getTableHeader().setFont(new Font("Monospaced", Font.BOLD, 12));
        table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        table.setSelectionBackground(new Color(60, 100, 180, 120));

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBackground(Color.WHITE);
        scroll.getViewport().setBackground(Color.WHITE);
        scroll.setBorder(BorderFactory.createEmptyBorder(4, 4, 4, 4));
        add(scroll, BorderLayout.CENTER);

        statusLabel = new JLabel("  Build a grammar to generate the parsing table.");
        statusLabel.setFont(new Font("Monospaced", Font.ITALIC, 11));
        statusLabel.setForeground(new Color(40, 80, 160));
        statusLabel.setBackground(new Color(220, 230, 245));
        statusLabel.setOpaque(true);
        statusLabel.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        add(statusLabel, BorderLayout.SOUTH);
    }

    public void setParserTable(ParserTable pt) {
        List<String> terminals   = pt.getTerminals();
        List<String> nonTerminals= pt.getNonTerminals();
        DFA dfa = pt.getActionTable().isEmpty() ? null : null;

        int numStates = pt.getActionTable().size();

        // Build column headers: State | ACTION cols... | GOTO cols...
        int totalCols = 1 + terminals.size() + nonTerminals.size();
        String[] columnNames = new String[totalCols];
        columnNames[0] = "State";
        for (int i = 0; i < terminals.size(); i++) {
            columnNames[1 + i] = terminals.get(i);
        }
        for (int i = 0; i < nonTerminals.size(); i++) {
            columnNames[1 + terminals.size() + i] = nonTerminals.get(i);
        }

        // Build rows
        Object[][] data = new Object[numStates][totalCols];
        for (int s = 0; s < numStates; s++) {
            data[s][0] = "I" + s;
            for (int t = 0; t < terminals.size(); t++) {
                String action = pt.getAction(s, terminals.get(t));
                data[s][1 + t] = action.isEmpty() ? "" : action;
            }
            for (int n = 0; n < nonTerminals.size(); n++) {
                int g = pt.getGoto(s, nonTerminals.get(n));
                data[s][1 + terminals.size() + n] = (g >= 0) ? String.valueOf(g) : "";
            }
        }

        DefaultTableModel model = new DefaultTableModel(data, columnNames) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table.setModel(model);

        // Custom renderer
        DefaultTableCellRenderer renderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object val,
                    boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(t, val, sel, foc, row, col);
                String v = val == null ? "" : val.toString();
                setHorizontalAlignment(CENTER);
                setForeground(Color.BLACK);
                setFont(new Font("Courier New", Font.PLAIN, 12));
                setBackground(row % 2 == 0 ? ROW_EVEN : ROW_ODD);
                setBorder(BorderFactory.createEmptyBorder(0, 6, 0, 6));

                if (col == 0) {
                    setFont(new Font("Courier New", Font.BOLD, 12));
                    setBackground(HEADER_BG);
                }

                if (v.contains("CONFLICT")) {
                    setFont(new Font("Courier New", Font.BOLD, 11));
                }

                if (sel) setBackground(new Color(180, 200, 240));
                return this;
            }
        };

        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(renderer);
            table.getColumnModel().getColumn(i).setPreferredWidth(i == 0 ? 60 : 70);
        }

        // Column header with section labels
        JTableHeader header = table.getTableHeader();
        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object val,
                    boolean sel, boolean foc, int row, int col) {
                JLabel lbl = new JLabel(val == null ? "" : val.toString(), SwingConstants.CENTER);
                lbl.setFont(new Font("Monospaced", Font.BOLD, 12));
                lbl.setOpaque(true);

                if (col == 0) {
                    lbl.setBackground(HEADER_BG);
                    lbl.setForeground(new Color(20, 50, 120));
                } else if (col <= terminals.size()) {
                    lbl.setBackground(new Color(30, 50, 100));
                    lbl.setForeground(new Color(150, 200, 255));
                } else {
                    lbl.setBackground(new Color(30, 70, 50));
                    lbl.setForeground(new Color(150, 220, 180));
                }
                lbl.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 2, 1, DIVIDER),
                    BorderFactory.createEmptyBorder(4, 6, 4, 6)
                ));
                return lbl;
            }
        });

        // Update status
        if (pt.hasConflicts()) {
            StringBuilder sb = new StringBuilder(" CONFLICTS: ");
            for (String c : pt.getConflicts()) sb.append(c).append("  |  ");
            statusLabel.setText(sb.toString());
            //statusLabel.setForeground(new Color(255, 100, 100));
            statusLabel.setForeground(Color.RED);
        } else {
            statusLabel.setText("   Grammar is LR(0) — No conflicts detected.  " +
                "Legend:  s=shift  r=reduce  acc=accept  numbers=goto");
            statusLabel.setForeground(new Color(80, 200, 120));
            statusLabel.setFont(new Font("Monospaced", Font.BOLD, 12));
            //statusLabel.setForeground(Color.RED);
        }

        table.revalidate();
        repaint();
    }
}
