package carrentsystem;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.util.HashMap;
import java.util.Map;
import javax.swing.AbstractButton;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableColumn;

/**
 * Visual styling for the "My Bookings" tab. One call from the panel's constructor,
 * after initComponents():
 *
 *     BookingsStyle.apply(this, tblBookings, btnRefresh, btnCancel, lblTitle, lblInfo);
 *
 * It only changes looks (colours, fonts, spacing, button painting, status pills);
 * no booking logic lives here.
 */
final class BookingsStyle {

    // Palette: ink and page tones, with the brand red used sparingly.
    static final Color INK      = new Color(0x1F2430);
    static final Color MUTED    = new Color(0x6B7280);
    static final Color LINE     = new Color(0xE3E6EC);
    static final Color PAGE     = new Color(0xF4F5F8);
    static final Color RED      = new Color(0xB3121A);
    static final Color RED_DARK = new Color(0x8F0E14);
    static final Color RED_TINT = new Color(0xFBEBEC);

    private static final String FONT = "Segoe UI"; // falls back to Dialog where missing

    /** Status -> { text colour, pill colour }. */
    private static final Map<String, Color[]> STATUS = new HashMap<>();
    private static final Color[] STATUS_OTHER = { new Color(0x4B5563), new Color(0xECEEF1) };
    static {
        STATUS.put("Pending",   new Color[] { new Color(0x8A5A00), new Color(0xFFF1CF) });
        STATUS.put("Confirmed", new Color[] { new Color(0x1D4ED8), new Color(0xE2EBFF) });
        STATUS.put("On Rent",   new Color[] { new Color(0x0B6B4D), new Color(0xD9F4E8) });
        STATUS.put("Completed", new Color[] { new Color(0x4B5563), new Color(0xECEEF1) });
        STATUS.put("Rejected",  new Color[] { new Color(0xB3121A), new Color(0xFBE1E2) });
        STATUS.put("Cancelled", new Color[] { new Color(0x6B7280), new Color(0xF0F1F3) });
    }

    private BookingsStyle() { }

    // ------------------------------------------------------------------ entry point

    static void apply(JPanel root, JTable table, JButton refresh, JButton cancel,
                      JLabel title, JLabel info) {
        root.setBackground(PAGE);

        title.setText("My Bookings");
        title.setFont(new Font(FONT, Font.BOLD, 28));
        title.setForeground(INK);

        info.setFont(new Font(FONT, Font.PLAIN, 13));
        info.setForeground(MUTED);

        styleTable(table);
        stylePrimaryAction(refresh);
        styleDanger(cancel);
    }

    // ------------------------------------------------------------------ table

    private static void styleTable(JTable table) {
        table.setRowHeight(42);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setFillsViewportHeight(true);
        table.setBackground(Color.WHITE);
        table.setForeground(INK);
        table.setSelectionBackground(RED_TINT);
        table.setSelectionForeground(INK);
        table.setFont(new Font(FONT, Font.PLAIN, 14));

        JTableHeader header = table.getTableHeader();
        header.setReorderingAllowed(false);
        header.setDefaultRenderer(new HeaderRenderer());
        header.setPreferredSize(new Dimension(header.getPreferredSize().width, 40));

        JScrollPane scroll = (JScrollPane) SwingUtilities.getAncestorOfClass(JScrollPane.class, table);
        if (scroll != null) {
            scroll.setBorder(BorderFactory.createLineBorder(LINE));
            scroll.getViewport().setBackground(Color.WHITE);
        }

        // Column order from the form: Reference, Vehicle, Pickup, Return, Total, Status, Queue position
        TextRenderer text = new TextRenderer(SwingConstants.LEFT);
        for (int i = 0; i < table.getColumnModel().getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(text);
        }
        setRenderer(table, 4, new TextRenderer(SwingConstants.RIGHT));          // Total
        setRenderer(table, 5, new StatusRenderer());                             // Status
        setRenderer(table, 6, new QueueRenderer());                              // Queue position

        int[] widths = { 110, 200, 130, 130, 130, 140, 140 };
        for (int i = 0; i < widths.length && i < table.getColumnModel().getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }
    }

    private static void setRenderer(JTable table, int col, DefaultTableCellRenderer r) {
        if (col < table.getColumnModel().getColumnCount()) {
            TableColumn c = table.getColumnModel().getColumn(col);
            c.setCellRenderer(r);
        }
    }

    private static final class HeaderRenderer extends DefaultTableCellRenderer {
        HeaderRenderer() { setOpaque(true); }
        @Override public Component getTableCellRendererComponent(JTable t, Object v, boolean sel,
                boolean focus, int row, int col) {
            super.getTableCellRendererComponent(t, v, false, false, row, col);
            setBackground(new Color(0xF8F9FB));
            setForeground(MUTED);
            setFont(new Font(FONT, Font.BOLD, 12));
            setHorizontalAlignment(col == 4 ? SwingConstants.RIGHT : SwingConstants.LEFT);
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, LINE),
                    new EmptyBorder(0, 14, 0, 14)));
            return this;
        }
    }

    private static class TextRenderer extends DefaultTableCellRenderer {
        private final int align;
        TextRenderer(int align) { this.align = align; }
        @Override public Component getTableCellRendererComponent(JTable t, Object v, boolean sel,
                boolean focus, int row, int col) {
            super.getTableCellRendererComponent(t, v, sel, false, row, col);
            setHorizontalAlignment(align);
            setBackground(sel ? RED_TINT : Color.WHITE);
            setForeground(INK);
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(0xF0F1F4)),
                    new EmptyBorder(0, 14, 0, 14)));
            return this;
        }
    }

    /** "#2" in brand red for waiting bookings, a quiet dash otherwise. */
    private static final class QueueRenderer extends TextRenderer {
        QueueRenderer() { super(SwingConstants.LEFT); }
        @Override public Component getTableCellRendererComponent(JTable t, Object v, boolean sel,
                boolean focus, int row, int col) {
            super.getTableCellRendererComponent(t, v, sel, focus, row, col);
            boolean waiting = v != null && v.toString().startsWith("#");
            setForeground(waiting ? RED : new Color(0xA0A6B1));
            setFont(new Font(FONT, waiting ? Font.BOLD : Font.PLAIN, waiting ? 16 : 14));
            return this;
        }
    }

    /** Draws the status as a rounded pill behind the text. */
    private static final class StatusRenderer extends DefaultTableCellRenderer {
        private Color pill = STATUS_OTHER[1];
        private Color rowBg = Color.WHITE;

        @Override public Component getTableCellRendererComponent(JTable t, Object v, boolean sel,
                boolean focus, int row, int col) {
            super.getTableCellRendererComponent(t, v, false, false, row, col);
            Color[] c = STATUS.getOrDefault(v == null ? "" : v.toString(), STATUS_OTHER);
            setForeground(c[0]);
            pill = c[1];
            rowBg = sel ? RED_TINT : Color.WHITE;
            setFont(new Font(FONT, Font.BOLD, 12));
            setHorizontalAlignment(SwingConstants.LEFT);
            setOpaque(false);
            setBorder(new EmptyBorder(0, 24, 1, 0)); // 12 px cell gap + 12 px pill padding
            return this;
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setColor(rowBg);
            g2.fillRect(0, 0, getWidth(), getHeight() - 1);
            g2.setColor(new Color(0xF0F1F4));
            g2.fillRect(0, getHeight() - 1, getWidth(), 1);
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            FontMetrics fm = getFontMetrics(getFont());
            int h = 24, w = fm.stringWidth(getText()) + 24;
            g2.setColor(pill);
            g2.fillRoundRect(12, (getHeight() - 1 - h) / 2, w, h, h, h);
            g2.dispose();
            g.setColor(getForeground());
            super.paintComponent(g);
        }
    }

    // ------------------------------------------------------------------ buttons

    /** Neutral outlined button (Refresh). */
    static void stylePrimaryAction(JButton b) {
        b.setUI(new FlatButtonUI(Color.WHITE, new Color(0xF1F2F5), new Color(0xE6E8ED),
                LINE, new Color(0xC9CED8), INK));
        b.setText(b.getText().isEmpty() ? "Refresh" : b.getText());
    }

    /** Red outlined button for a destructive action (Cancel). Disabled state is greyed out. */
    static void styleDanger(JButton b) {
        b.setUI(new FlatButtonUI(Color.WHITE, RED_TINT, new Color(0xF6D5D7),
                RED, RED_DARK, RED));
        b.setText("Cancel booking");
        b.setToolTipText("Only Pending bookings, or Confirmed ones that haven't started, can be cancelled.");
    }

    /** Main action on the dark red background (PROCEED): white button, red text. */
    static void styleSolidOnDark(JButton b) {
        b.setUI(new FlatButtonUI(Color.WHITE, new Color(0xF3F3F5), new Color(0xE2E3E8),
                Color.WHITE, Color.WHITE, RED,
                new Color(255, 255, 255, 55), new Color(255, 255, 255, 90), new Color(255, 255, 255, 150)));
    }

    /** Secondary action on the dark red background (CLEAR, BACK): outline only. */
    static void styleGhostOnDark(JButton b) {
        b.setUI(new FlatButtonUI(new Color(255, 255, 255, 0), new Color(255, 255, 255, 45),
                new Color(255, 255, 255, 80), new Color(255, 255, 255, 190), Color.WHITE, Color.WHITE,
                new Color(255, 255, 255, 0), new Color(255, 255, 255, 70), new Color(255, 255, 255, 120)));
    }

    /**
     * Optional: flat buttons for the dark sidebar ("Rent a Car" / "My Bookings").
     * Call setActive(...) from the click handlers to mark the current page.
     */
    static void styleSidebar(JButton... buttons) {
        for (JButton b : buttons) {
            b.setUI(new FlatButtonUI(new Color(255, 255, 255, 30), new Color(255, 255, 255, 60),
                    new Color(255, 255, 255, 90), new Color(255, 255, 255, 80),
                    new Color(255, 255, 255, 160), Color.WHITE));
            b.putClientProperty("active", Boolean.FALSE);
        }
    }

    static void setActive(JButton active, JButton... others) {
        active.putClientProperty("active", Boolean.TRUE);
        active.repaint();
        for (JButton o : others) {
            o.putClientProperty("active", Boolean.FALSE);
            o.repaint();
        }
    }

    /** Flat, rounded, hover-aware button painting. */
    private static final class FlatButtonUI extends BasicButtonUI {
        private final Color fill, hover, pressed, line, lineHover, text;
        private final Color disFill, disLine, disText;

        FlatButtonUI(Color fill, Color hover, Color pressed, Color line, Color lineHover, Color text) {
            this(fill, hover, pressed, line, lineHover, text,
                 new Color(0xF3F4F6), new Color(0xE5E7EB), new Color(0xA3A9B5));
        }

        FlatButtonUI(Color fill, Color hover, Color pressed, Color line, Color lineHover, Color text,
                     Color disFill, Color disLine, Color disText) {
            this.fill = fill; this.hover = hover; this.pressed = pressed;
            this.line = line; this.lineHover = lineHover; this.text = text;
            this.disFill = disFill; this.disLine = disLine; this.disText = disText;
        }

        @Override public void installUI(JComponent c) {
            super.installUI(c);
            AbstractButton b = (AbstractButton) c;
            b.setOpaque(false);
            b.setContentAreaFilled(false);
            b.setBorderPainted(false);
            b.setFocusPainted(false);
            b.setRolloverEnabled(true);
            b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            b.setBorder(new EmptyBorder(9, 20, 9, 20));
            b.setFont(new Font(FONT, Font.BOLD, 14));
        }

        private boolean active(JComponent c) {
            return Boolean.TRUE.equals(c.getClientProperty("active"));
        }

        @Override public void paint(Graphics g, JComponent c) {
            AbstractButton b = (AbstractButton) c;
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            Color bg, ln;
            if (!b.isEnabled()) {
                bg = disFill; ln = disLine;
            } else if (active(c)) {
                bg = Color.WHITE; ln = Color.WHITE;
            } else if (b.getModel().isPressed()) {
                bg = pressed; ln = lineHover;
            } else if (b.getModel().isRollover()) {
                bg = hover; ln = lineHover;
            } else {
                bg = fill; ln = line;
            }
            int w = c.getWidth() - 1, h = c.getHeight() - 1;
            g2.setColor(bg);
            g2.fillRoundRect(0, 0, w, h, 12, 12);
            g2.setColor(ln);
            g2.setStroke(new BasicStroke(1f));
            g2.drawRoundRect(0, 0, w, h, 12, 12);
            super.paint(g2, c);
            g2.dispose();
        }

        @Override protected void paintText(Graphics g, JComponent c, Rectangle r, String s) {
            AbstractButton b = (AbstractButton) c;
            FontMetrics fm = g.getFontMetrics(b.getFont());
            Color fg = !b.isEnabled() ? disText : active(c) ? RED : text;
            g.setColor(fg);
            g.setFont(b.getFont());
            g.drawString(s, r.x, r.y + fm.getAscent());
        }
    }
}
