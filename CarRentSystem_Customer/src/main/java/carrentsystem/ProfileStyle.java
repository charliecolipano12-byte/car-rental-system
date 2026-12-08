package carrentsystem;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.AbstractBorder;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.plaf.basic.BasicTextFieldUI;

/** Lays out and styles the My Profile tab. Reuses the designer's components. */
final class ProfileStyle {

    private static final Color PAGE = new Color(0xF4F5F9), LINE = new Color(0xE3E6EC),
            FIELD_LINE = new Color(0xC9CDD6), INK = new Color(0x20232E),
            MUTED = new Color(0x6B7080), OFF = new Color(0xD6D9E0), RED = new Color(180, 20, 30);

    private ProfileStyle() { }

    static void apply(JPanel page,JLabel banner,
                      JLabel avatar, JLabel name, JLabel atUsername, JLabel vip, JLabel rentals,
                      JButton changePhoto, JButton removePhoto,
                      JLabel username, JLabel fullName, JLabel license, JLabel memberSince,
                      JTextField email, JTextField mobile, JTextField address,
                      JTextField city, JTextField province,
                      JButton save, JButton discard, JButton password) {
        page.removeAll();
        page.setLayout(null);
        page.setBackground(PAGE);
        add(page, banner, 0, 41, 1160, 50);

        add(page, label("My Profile", 28, Font.BOLD, INK), 28, 101, 400, 38);
        add(page, label("View your account details and keep your contact information up to date.",
                14, Font.PLAIN, MUTED), 28, 139, 700, 20);

        // ---------- left card ----------
        JPanel left = new Card();
        add(page, left, 28, 175, 300, 468);

        add(left, center(avatar, 14, Font.PLAIN, INK), 71, 25, 158, 158);
        add(left, center(name, 20, Font.BOLD, INK), 10, 197, 280, 28);
        add(left, center(atUsername, 14, Font.PLAIN, MUTED), 10, 222, 280, 20);
        add(left, center(vip, 13, Font.BOLD, RED), 88, 250, 124, 25);
        add(left, center(rentals, 14, Font.PLAIN, MUTED), 10, 279, 280, 22);
        add(left, button(changePhoto, false), 40, 319, 220, 40);
        add(left, button(removePhoto, false), 40, 367, 220, 40);
        add(left, center(new JLabel("PNG, JPG, GIF or BMP, up to 8 MB."), 12, Font.PLAIN, MUTED),
                10, 414, 280, 16);
        add(left, center(new JLabel("It is cropped to a square."), 12, Font.PLAIN, MUTED),
                10, 429, 280, 16);

        // ---------- right card ----------
        JPanel right = new Card();
        add(page, right, 348, 175, 784, 590);

        add(right, label("Account details", 18, Font.BOLD, INK), 24, 22, 300, 24);
        add(right, label("Checked by staff, so these can only be changed by contacting us.",
                12, Font.PLAIN, MUTED), 24, 45, 500, 18);

        String[] info = {"Username", "Full name", "License no.", "Member since"};
        JLabel[] values = {username, fullName, license, memberSince};
        for (int i = 0; i < values.length; i++) {
            int y = 72 + i * 34;
            add(right, label(info[i], 13, Font.BOLD, MUTED), 24, y, 130, 22);
            add(right, style(values[i], 15, Font.PLAIN, INK), 160, y, 590, 22);
            values[i].setHorizontalAlignment(SwingConstants.LEFT);
        }

        add(right, label("Contact details", 18, Font.BOLD, INK), 24, 223, 300, 24);
        add(right, label("You can edit these.", 12, Font.PLAIN, MUTED), 24, 246, 300, 18);

        String[] captions = {"Email", "Mobile", "Address", "City", "Province / ZIP"};
        JTextField[] fields = {email, mobile, address, city, province};
        for (int i = 0; i < fields.length; i++) {
            int y = 272 + i * 48;
            add(right, label(captions[i], 13, Font.BOLD, MUTED), 24, y, 130, 38);
            add(right, field(fields[i]), 160, y, 600, 38);
        }

        add(right, button(save, true), 24, 526, 175, 40);
        add(right, button(discard, false), 209, 526, 175, 40);
        add(right, button(password, false), 590, 526, 170, 40);

        page.revalidate();
        page.repaint();
    }

    private static void add(JPanel parent, JComponent c, int x, int y, int w, int h) {
        c.setBounds(x, y, w, h);
        parent.add(c);
    }

    private static JLabel style(JLabel l, int size, int weight, Color color) {
        l.setFont(new Font("Segoe UI", weight, size));
        l.setForeground(color);
        return l;
    }

    private static JLabel label(String text, int size, int weight, Color color) {
        return style(new JLabel(text), size, weight, color);
    }

    private static JLabel center(JLabel l, int size, int weight, Color color) {
        l.setHorizontalAlignment(SwingConstants.CENTER);
        return style(l, size, weight, color);
    }

    private static JTextField field(JTextField f) {
        f.setUI(new BasicTextFieldUI());      // drops the Nimbus shadow
        f.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        f.setForeground(INK);
        f.setBackground(Color.WHITE);
        f.setOpaque(false);
        f.setBorder(new CompoundBorder(new RoundLine(FIELD_LINE), new EmptyBorder(0, 11, 0, 11)));
        return f;
    }

    /** Flat rounded button. primary = red when enabled. */
    private static JButton button(JButton b, boolean primary) {
        b.setUI(new BasicButtonUI() {
            @Override public void paint(Graphics g, JComponent c) {
                boolean on = c.isEnabled();
                Graphics2D g2 = smooth(g);
                g2.setColor(primary ? (on ? RED : OFF) : (on ? Color.WHITE : PAGE));
                g2.fillRoundRect(0, 0, c.getWidth() - 1, c.getHeight() - 1, 10, 10);
                if (!primary) {
                    g2.setColor(LINE);
                    g2.drawRoundRect(0, 0, c.getWidth() - 1, c.getHeight() - 1, 10, 10);
                }
                g2.setFont(c.getFont());
                g2.setColor(primary ? Color.WHITE : (on ? INK : new Color(0xA3A8B5)));
                String text = ((AbstractButton) c).getText();
                FontMetrics m = g2.getFontMetrics();
                g2.drawString(text, (c.getWidth() - m.stringWidth(text)) / 2,
                        (c.getHeight() - m.getHeight()) / 2 + m.getAscent());
                g2.dispose();
            }
        });
        b.setFont(new Font("Segoe UI", Font.BOLD, 14));
        b.setOpaque(false);
        b.setBorder(null);
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    private static Graphics2D smooth(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        return g2;
    }

    private static final class Card extends JPanel {
        Card() {
            super(null);
            setOpaque(false);
        }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = smooth(g);
            g2.setColor(Color.WHITE);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);
            g2.setColor(LINE);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);
            g2.dispose();
        }
    }

    private static final class RoundLine extends AbstractBorder {
        private final Color color;
        RoundLine(Color color) { this.color = color; }
        @Override public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
            Graphics2D g2 = smooth(g);
            g2.setColor(color);
            g2.drawRoundRect(x, y, w - 1, h - 1, 10, 10);
            g2.dispose();
        }
    }
}
