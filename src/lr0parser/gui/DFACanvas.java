package lr0parser.gui;

import lr0parser.model.*;
import lr0parser.util.DFALayout;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.awt.font.FontRenderContext;
import java.awt.image.ImageObserver;
import java.util.*;
import java.util.List;


public class DFACanvas extends JPanel implements MouseWheelListener, MouseListener, MouseMotionListener {

    // Color theme
    public static final Color STATE_BG        = new Color(25, 35, 60);
    public static final Color STATE_BORDER    = new Color(70, 130, 200);
    public static final Color STATE_HEADER_BG = new Color(40, 70, 130);
    public static final Color STATE_TEXT      = new Color(220, 235, 255);
    public static final Color ITEM_TEXT       = new Color(180, 210, 250);
    public static final Color COMPLETE_ITEM   = new Color(100, 220, 130);
    public static final Color ARROW_COLOR     = new Color(100, 180, 255);
    public static final Color ARROW_LABEL     = new Color(255, 220, 80);
    public static final Color HIGHLIGHT_COLOR = new Color(255, 180, 0);
    public static final Color HIGHLIGHT_GLOW  = new Color(255, 180, 0, 60);
    public static final Color ACCEPT_COLOR    = new Color(80, 220, 120);
    public static final Color BG_COLOR  = Color.WHITE;
    public static final Color GRID_COLOR = new Color(220, 220, 220); 

    private DFA dfa;
    private Set<Integer> highlightedStates = new HashSet<>();
    private Set<String> highlightedTransitions = new HashSet<>(); // "fromId-symbol"
    private Dimension contentSize = new Dimension(800, 600);

    // Zoom and pan
    private double scale = 1.0;
    private int panX = 0, panY = 0;
    private int lastMouseX, lastMouseY;
    private boolean panning = false;

    // Fonts
    private Font headerFont;
    private Font itemFont;
    private Font labelFont;

    public DFACanvas() {
        setBackground(BG_COLOR);
        setBackground(Color.WHITE);
        setPreferredSize(new Dimension(900, 600));
        //addMouseWheelListener(this);
        addMouseListener(this);
        addMouseMotionListener(this);

        headerFont = new Font("JetBrains Mono", Font.BOLD, 13);
        itemFont   = new Font("JetBrains Mono", Font.PLAIN, 12);
        labelFont  = new Font("JetBrains Mono", Font.BOLD, 11);

        // Fallback fonts
        if (!headerFont.getFamily().equals("JetBrains Mono")) {
            headerFont = new Font("Courier New", Font.BOLD, 13);
            itemFont   = new Font("Courier New", Font.PLAIN, 12);
            labelFont  = new Font("Courier New", Font.BOLD, 11);
        }
    }

    public void setDFA(DFA dfa) {
        this.dfa = dfa;
        highlightedStates.clear();
        highlightedTransitions.clear();

        // Layout
        Graphics2D g2 = (Graphics2D) getGraphics();
        if (g2 == null) {
            g2 = new BufferedImageGraphics();
        }
        g2.setFont(itemFont);
        FontMetrics fm = g2.getFontMetrics();
        contentSize = DFALayout.layout(dfa, fm);

        // Reset view
        scale = 1.0;
        panX = 0;
        panY = 0;

        revalidate();
        repaint();
    }

    public void highlightState(int stateId) {
        highlightedStates.clear();
        highlightedStates.add(stateId);
        repaint();
    }

    public void highlightTransition(int fromId, String symbol) {
        highlightedTransitions.clear();
        highlightedTransitions.add(fromId + "-" + symbol);
        repaint();
    }

    public void clearHighlights() {
        highlightedStates.clear();
        highlightedTransitions.clear();
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (dfa == null) {
            drawPlaceholder(g);
            return;
        }

        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        // Apply transform
        AffineTransform old = g2.getTransform();
        g2.translate(panX, panY);
        g2.scale(scale, scale);

        // Draw grid
        drawGrid(g2);

        // Draw transitions first (behind states)
        drawTransitions(g2);

        // Draw states
        for (State state : dfa.getStates()) {
            drawState(g2, state);
        }

        g2.setTransform(old);

        // Draw zoom indicator
        drawZoomIndicator(g);
    }

    private void drawGrid(Graphics2D g2) {
        g2.setColor(GRID_COLOR);
        g2.setStroke(new BasicStroke(0.5f));
        int gridSize = 40;
        int visW = (int)(getWidth() / scale) + gridSize * 2;
        int visH = (int)(getHeight() / scale) + gridSize * 2;
        int offX = (int)(-panX / scale) - gridSize;
        int offY = (int)(-panY / scale) - gridSize;

        for (int x = offX - (offX % gridSize); x < offX + visW; x += gridSize) {
            g2.drawLine(x, offY, x, offY + visH);
        }
        for (int y = offY - (offY % gridSize); y < offY + visH; y += gridSize) {
            g2.drawLine(offX, y, offX + visW, y);
        }
    }

    private void drawState(Graphics2D g2, State state) {
        int x = state.getX();
        int y = state.getY();
        int w = state.getWidth();
        int h = state.getHeight();

        boolean isHighlighted = highlightedStates.contains(state.getId());
        boolean isAccepting = isAcceptingState(state);

        // Glow effect for highlighted state
        if (isHighlighted) {
            for (int i = 12; i > 0; i -= 2) {
                g2.setColor(new Color(255, 180, 0, 15));
                g2.setStroke(new BasicStroke(i));
                g2.drawRoundRect(x - i/2, y - i/2, w + i, h + i, 12, 12);
            }
        }

        // State background
        g2.setColor(STATE_BG);
        g2.fillRoundRect(x, y, w, h, 10, 10);

        // Header background
        Color headerColor = isHighlighted ? new Color(180, 100, 0) :
                            isAccepting   ? new Color(30, 90, 40)  :
                            isReduceState(state) ? new Color(80, 40, 100) :STATE_HEADER_BG;
        g2.setColor(headerColor);
        g2.fillRoundRect(x, y, w, DFALayout.HEADER_HEIGHT, 10, 10);
        g2.fillRect(x, y + DFALayout.HEADER_HEIGHT - 5, w, 5);

        // Border
        Color borderColor = isHighlighted ? HIGHLIGHT_COLOR :
                            isAccepting   ? ACCEPT_COLOR    : STATE_BORDER;
        g2.setColor(borderColor);
        g2.setStroke(new BasicStroke(isHighlighted ? 2.5f : 1.5f));
        g2.drawRoundRect(x, y, w, h, 10, 10);

        // Double border for accepting state
        if (isAccepting) {
            g2.setColor(new Color(ACCEPT_COLOR.getRed(), ACCEPT_COLOR.getGreen(), ACCEPT_COLOR.getBlue(), 100));
            g2.setStroke(new BasicStroke(1f));
            g2.drawRoundRect(x + 3, y + 3, w - 6, h - 6, 8, 8);
        }

        // State name in header
        g2.setFont(headerFont);
        g2.setColor(isHighlighted ? HIGHLIGHT_COLOR : STATE_TEXT);
        FontMetrics hfm = g2.getFontMetrics();
        String name = state.getName();
        if (isAccepting) 
        	name += "  [acc]";
        else if(isReduceState(state)) 
        	name += "  [reduce]";
        	
        int nameX = x + (w - hfm.stringWidth(name)) / 2;
        g2.drawString(name, nameX, y + DFALayout.HEADER_HEIGHT - 5);

        // Divider line
        g2.setColor(STATE_BORDER.darker());
        g2.setStroke(new BasicStroke(0.8f));
        g2.drawLine(x + 4, y + DFALayout.HEADER_HEIGHT, x + w - 4, y + DFALayout.HEADER_HEIGHT);

        // Items
        g2.setFont(itemFont);
        FontMetrics ifm = g2.getFontMetrics();
        int iy = y + DFALayout.HEADER_HEIGHT + DFALayout.FONT_SIZE + 2;

        for (Item item : state.getItems()) {
            boolean complete = item.isComplete();
            g2.setColor(complete ? COMPLETE_ITEM : ITEM_TEXT);
            g2.drawString(item.toDisplayString(), x + DFALayout.STATE_PADDING, iy);
            iy += DFALayout.FONT_SIZE + 4;
        }
    }

    private void drawTransitions(Graphics2D g2) {
        for (State from : dfa.getStates()) {
            // Don't draw outgoing arrows from accepting states
            if (isAcceptingState(from)) continue;

            for (Map.Entry<String, State> entry : from.getTransitions().entrySet()) {
                String symbol = entry.getKey();
                State to = entry.getValue();

                boolean isHighlighted = highlightedTransitions.contains(from.getId() + "-" + symbol);
                drawArrow(g2, from, to, symbol, isHighlighted);
            }
        }
    }

    private void drawArrow(Graphics2D g2, State from, State to, String symbol, boolean highlighted) {
        // Calculate connection points
        int fx = from.getX() + from.getWidth() / 2;
        int fy = from.getY() + from.getHeight() / 2;
        int tx = to.getX() + to.getWidth() / 2;
        int ty = to.getY() + to.getHeight() / 2;

        // Find border intersection points
        Point2D.Double startPt = getBorderPoint(from, tx - fx, ty - fy);
        Point2D.Double endPt   = getBorderPoint(to, fx - tx, fy - ty);

        if (startPt == null || endPt == null) return;

        Color arrowColor = highlighted ? HIGHLIGHT_COLOR : ARROW_COLOR;
        float strokeW = highlighted ? 2.5f : 1.5f;

        // Self-loop
        if (from == to) {
            drawSelfLoop(g2, from, symbol, arrowColor, highlighted);
            return;
        }

        // Check for reverse arrow (bidirectional)
        boolean hasBidirectional = to.getTransitions().containsValue(from);
        double cx = (startPt.x + endPt.x) / 2;
        double cy = (startPt.y + endPt.y) / 2;

        if (hasBidirectional) {
            // Curve the arrow
            double dx = endPt.x - startPt.x;
            double dy = endPt.y - startPt.y;
            double perp_x = -dy * 0.3;
            double perp_y = dx * 0.3;
            cx += perp_x;
            cy += perp_y;
        }

        // Draw curved arrow
        g2.setColor(arrowColor);
        g2.setStroke(new BasicStroke(strokeW, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

        QuadCurve2D curve = new QuadCurve2D.Double(
            startPt.x, startPt.y, cx, cy, endPt.x, endPt.y
        );
        g2.draw(curve);

        // Arrowhead
        drawArrowhead(g2, cx, cy, endPt.x, endPt.y, arrowColor);

        // Label
        double midX = (startPt.x + 2 * cx + endPt.x) / 4;
        double midY = (startPt.y + 2 * cy + endPt.y) / 4;

        g2.setFont(labelFont);
        FontMetrics lfm = g2.getFontMetrics();
        int lw = lfm.stringWidth(symbol);
        int lh = lfm.getHeight();

        // Label background
        g2.setColor(new Color(15, 20, 35, 200));
        g2.fillRoundRect((int)midX - lw/2 - 4, (int)midY - lh + 2, lw + 8, lh + 2, 6, 6);

        g2.setColor(highlighted ? HIGHLIGHT_COLOR : ARROW_LABEL);
        g2.drawString(symbol, (int)midX - lw/2, (int)midY);
    }

    private void drawSelfLoop(Graphics2D g2, State state, String symbol, Color color, boolean highlighted) {
        int cx = state.getX() + state.getWidth() / 2;
        int cy = state.getY();
        int r = 25;

        g2.setColor(color);
        g2.setStroke(new BasicStroke(highlighted ? 2.5f : 1.5f));
        g2.drawOval(cx - r, cy - r * 2, r * 2, r * 2);

        // Arrowhead at bottom of loop
        drawArrowhead(g2, cx + r, cy - r, cx, cy, color);

        // Label
        g2.setFont(labelFont);
        FontMetrics fm = g2.getFontMetrics();
        g2.setColor(new Color(15, 20, 35, 200));
        g2.fillRoundRect(cx - fm.stringWidth(symbol)/2 - 4, cy - r*2 - 16, fm.stringWidth(symbol) + 8, 16, 4, 4);
        g2.setColor(ARROW_LABEL);
        g2.drawString(symbol, cx - fm.stringWidth(symbol)/2, cy - r*2 - 3);
    }

    private void drawArrowhead(Graphics2D g2, double fromX, double fromY, double toX, double toY, Color color) {
        double angle = Math.atan2(toY - fromY, toX - fromX);
        int len = 12;
        double spread = Math.PI / 7;

        int[] xPts = {
            (int) toX,
            (int) (toX - len * Math.cos(angle - spread)),
            (int) (toX - len * Math.cos(angle + spread))
        };
        int[] yPts = {
            (int) toY,
            (int) (toY - len * Math.sin(angle - spread)),
            (int) (toY - len * Math.sin(angle + spread))
        };

        g2.setColor(color);
        g2.fillPolygon(xPts, yPts, 3);
    }

    private Point2D.Double getBorderPoint(State state, double dx, double dy) {
        int cx = state.getX() + state.getWidth() / 2;
        int cy = state.getY() + state.getHeight() / 2;
        int hw = state.getWidth() / 2;
        int hh = state.getHeight() / 2;

        if (dx == 0 && dy == 0) return new Point2D.Double(cx, cy);

        double len = Math.sqrt(dx*dx + dy*dy);
        double nx = dx / len;
        double ny = dy / len;

        double tx = (nx != 0) ? hw / Math.abs(nx) : Double.MAX_VALUE;
        double ty = (ny != 0) ? hh / Math.abs(ny) : Double.MAX_VALUE;
        double t = Math.min(tx, ty);

        return new Point2D.Double(cx + nx * t, cy + ny * t);
    }

    private boolean isAcceptingState(State state) {
        for (Item item : state.getItems()) {
            if (item.isComplete() && item.getProduction().getLhs().equals(dfa.getGrammar().getAugmentedStart())) {
                return true;
            }
        }
        return false;
    }

    private void drawPlaceholder(Graphics g) {
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Draw subtle grid
        g2.setColor(GRID_COLOR);
        g2.setStroke(new BasicStroke(0.5f));
        for (int x = 0; x < getWidth(); x += 40) g2.drawLine(x, 0, x, getHeight());
        for (int y = 0; y < getHeight(); y += 40) g2.drawLine(0, y, getWidth(), y);

        g2.setFont(new Font("Monospaced", Font.BOLD, 16));
        g2.setColor(new Color(70, 100, 160));
        String msg = "Enter a grammar and click 'Build DFA' to visualize";
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(msg, (getWidth() - fm.stringWidth(msg)) / 2, getHeight() / 2);
    }

    private void drawZoomIndicator(Graphics g) {
        g.setColor(new Color(60, 80, 120, 180));
        g.fillRoundRect(getWidth() - 90, getHeight() - 30, 80, 22, 8, 8);
        g.setColor(new Color(150, 190, 255));
        g.setFont(new Font("Monospaced", Font.PLAIN, 11));
        g.drawString(String.format("Zoom: %.0f%%", scale * 100), getWidth() - 85, getHeight() - 13);
    }

    // Zoom
    @Override
    public void mouseWheelMoved(MouseWheelEvent e) {
        double factor = e.getWheelRotation() < 0 ? 1.1 : 0.9;
        double newScale = scale * factor;
        if (newScale < 0.1 || newScale > 5.0) return;

        // Zoom toward mouse position
        int mx = e.getX();
        int my = e.getY();
        panX = (int)(mx - factor * (mx - panX));
        panY = (int)(my - factor * (my - panY));
        scale = newScale;
        repaint();
    }
    
 // ADD this new method:
    private boolean isReduceState(State state) {
        for (Item item : state.getItems()) {
            if (item.isComplete() && 
                !item.getProduction().getLhs().equals(dfa.getGrammar().getAugmentedStart())) {
                return true;
            }
        }
        return false;
    }

    public void zoomIn()  { applyZoom(1.2); }
    public void zoomOut() { applyZoom(0.8); }
    public void resetView() { scale = 1.0; panX = 0; panY = 0; repaint(); }

    private void applyZoom(double f) {
        double ns = scale * f;
        if (ns < 0.1 || ns > 5.0) return;
        int cx = getWidth() / 2, cy = getHeight() / 2;
        panX = (int)(cx - f * (cx - panX));
        panY = (int)(cy - f * (cy - panY));
        scale = ns;
        repaint();
    }

    // Panning
    @Override public void mousePressed(MouseEvent e) {
        if (SwingUtilities.isMiddleMouseButton(e) || SwingUtilities.isRightMouseButton(e)) {
            panning = true; lastMouseX = e.getX(); lastMouseY = e.getY();
        }
    }
    @Override public void mouseReleased(MouseEvent e) { panning = false; }
    @Override public void mouseDragged(MouseEvent e) {
        if (panning) {
            panX += e.getX() - lastMouseX;
            panY += e.getY() - lastMouseY;
            lastMouseX = e.getX(); lastMouseY = e.getY();
            repaint();
        }
    }
    @Override public void mouseClicked(MouseEvent e) {}
    @Override public void mouseEntered(MouseEvent e) {}
    @Override public void mouseExited(MouseEvent e) {}
    @Override public void mouseMoved(MouseEvent e) {}

    // Dummy graphics for layout
    private static class BufferedImageGraphics extends Graphics2D {
        private final java.awt.image.BufferedImage img =
            new java.awt.image.BufferedImage(1, 1, java.awt.image.BufferedImage.TYPE_INT_ARGB);
        private final Graphics2D g = img.createGraphics();
        public FontMetrics getFontMetrics(Font f) { return g.getFontMetrics(f); }
        public void setFont(Font f) { g.setFont(f); }
        public Font getFont() { return g.getFont(); }
        // Implement all abstract methods minimally
        public void draw(Shape s) {}
        public boolean drawImage(Image img, AffineTransform xform, ImageObserver obs) { return false; }
        public void drawImage(java.awt.image.BufferedImage img, java.awt.image.BufferedImageOp op, int x, int y) {}
        public void drawRenderedImage(java.awt.image.RenderedImage img, AffineTransform xform) {}
        public void drawRenderableImage(java.awt.image.renderable.RenderableImage img, AffineTransform xform) {}
        public void drawString(String str, int x, int y) {}
        public void drawString(String str, float x, float y) {}
        public void drawString(java.text.AttributedCharacterIterator it, int x, int y) {}
        public void drawString(java.text.AttributedCharacterIterator it, float x, float y) {}
        public void drawGlyphVector(java.awt.font.GlyphVector gv, float x, float y) {}
        public void fill(Shape s) {}
        public boolean hit(Rectangle rect, Shape s, boolean onStroke) { return false; }
        public GraphicsConfiguration getDeviceConfiguration() { return g.getDeviceConfiguration(); }
        public void setComposite(Composite comp) {}
        public void setPaint(Paint paint) {}
        public void setStroke(Stroke s) {}
        public void setRenderingHint(RenderingHints.Key k, Object v) {}
        public Object getRenderingHint(RenderingHints.Key k) { return null; }
        public void setRenderingHints(Map<?,?> hints) {}
        public void addRenderingHints(Map<?,?> hints) {}
        public RenderingHints getRenderingHints() { return new RenderingHints(null); }
        public void translate(int x, int y) {}
        public void translate(double tx, double ty) {}
        public void rotate(double theta) {}
        public void rotate(double theta, double x, double y) {}
        public void scale(double sx, double sy) {}
        public void shear(double shx, double shy) {}
        public void transform(AffineTransform at) {}
        public void setTransform(AffineTransform at) {}
        public AffineTransform getTransform() { return new AffineTransform(); }
        public Paint getPaint() { return Color.BLACK; }
        public Composite getComposite() { return AlphaComposite.getInstance(AlphaComposite.SRC_OVER); }
        public void setBackground(Color color) {}
        public Color getBackground() { return Color.BLACK; }
        public Stroke getStroke() { return new BasicStroke(); }
        public void clip(Shape s) {}
        public FontRenderContext getFontRenderContext() { return g.getFontRenderContext(); }
        public Graphics create() { return g.create(); }
        public Color getColor() { return Color.BLACK; }
        public void setColor(Color c) {}
        public void setPaintMode() {}
        public void setXORMode(Color c1) {}
        public FontMetrics getFontMetrics() { return g.getFontMetrics(); }
        public Rectangle getClipBounds() { return new Rectangle(0,0,10000,10000); }
        public void clipRect(int x, int y, int w, int h) {}
        public void setClip(int x, int y, int w, int h) {}
        public Shape getClip() { return null; }
        public void setClip(Shape clip) {}
        public void copyArea(int x, int y, int w, int h, int dx, int dy) {}
        public void drawLine(int x1, int y1, int x2, int y2) {}
        public void fillRect(int x, int y, int w, int h) {}
        public void clearRect(int x, int y, int w, int h) {}
        public void drawRoundRect(int x, int y, int w, int h, int aw, int ah) {}
        public void fillRoundRect(int x, int y, int w, int h, int aw, int ah) {}
        public void drawOval(int x, int y, int w, int h) {}
        public void fillOval(int x, int y, int w, int h) {}
        public void drawArc(int x, int y, int w, int h, int sa, int aa) {}
        public void fillArc(int x, int y, int w, int h, int sa, int aa) {}
        public void drawPolyline(int[] xs, int[] ys, int np) {}
        public void drawPolygon(int[] xs, int[] ys, int np) {}
        public void fillPolygon(int[] xs, int[] ys, int np) {}
        public boolean drawImage(Image img, int x, int y, ImageObserver o) { return false; }
        public boolean drawImage(Image img, int x, int y, int w, int h, ImageObserver o) { return false; }
        public boolean drawImage(Image img, int x, int y, Color bg, ImageObserver o) { return false; }
        public boolean drawImage(Image img, int x, int y, int w, int h, Color bg, ImageObserver o) { return false; }
        public boolean drawImage(Image img, int dx1, int dy1, int dx2, int dy2, int sx1, int sy1, int sx2, int sy2, ImageObserver o) { return false; }
        public boolean drawImage(Image img, int dx1, int dy1, int dx2, int dy2, int sx1, int sy1, int sx2, int sy2, Color bg, ImageObserver o) { return false; }
        public void dispose() {}
    }
}
