package carrentsystem;

import javax.swing.*;
import java.awt.*;

public class UIStyleHelper {

    public static class RoundedPanel extends JPanel {
        private int cornerRadius = 30;

        public RoundedPanel(int radius) {
            super();
            this.cornerRadius = radius;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            g2.setColor(Color.WHITE);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, cornerRadius, cornerRadius);

            g2.setColor(new Color(102, 0, 0));
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, cornerRadius, cornerRadius);

            g2.dispose();
        }
}

        public static class RoundedTextField extends JTextField {
    private int cornerRadius = 15;
    private String placeholder = "";

    private boolean focused = false;

    public RoundedTextField(int radius, String placeholder) {
        super();
        setUI(new javax.swing.plaf.basic.BasicTextFieldUI());   // Nimbus would paint its own edges over ours
        this.cornerRadius = radius;
        this.placeholder = placeholder;
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(5, 12, 5, 12)); // Left padding
        addFocusListener(new java.awt.event.FocusAdapter() {
            @Override public void focusGained(java.awt.event.FocusEvent e) { focused = true; repaint(); }
            @Override public void focusLost(java.awt.event.FocusEvent e)   { focused = false; repaint(); }
        });
    }

    public void setPlaceholder(String placeholder) {
        this.placeholder = placeholder;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        float sw = focused ? 2f : 1f;
        java.awt.geom.RoundRectangle2D.Float shape = new java.awt.geom.RoundRectangle2D.Float(
                sw / 2f, sw / 2f, getWidth() - sw, getHeight() - sw, cornerRadius, cornerRadius);
        g2.setColor(Color.WHITE);
        g2.fill(shape);
        g2.setColor(focused ? new Color(198, 40, 40) : new Color(200, 200, 200));
        g2.setStroke(new BasicStroke(sw));
        g2.draw(shape);

        g2.dispose();
        

        super.paintComponent(g);

        if (getText().isEmpty() && placeholder != null) {
            Graphics2D gPlaceholder = (Graphics2D) g.create();
            gPlaceholder.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            gPlaceholder.setColor(new Color(165, 165, 165)); 
            gPlaceholder.setFont(getFont());
            
            FontMetrics fm = gPlaceholder.getFontMetrics();
            int textY = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
            gPlaceholder.drawString(placeholder, getInsets().left, textY);
            gPlaceholder.dispose();
        }
    }
}
public static class RoundedPasswordField extends JPasswordField {
    private int cornerRadius = 15;
    private String placeholder = "";

    private boolean focused = false;

    public RoundedPasswordField(int radius, String placeholder) {
        super();
        setUI(new javax.swing.plaf.basic.BasicPasswordFieldUI());
        this.cornerRadius = radius;
        this.placeholder = placeholder;
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(5, 12, 5, 12));
        addFocusListener(new java.awt.event.FocusAdapter() {
            @Override public void focusGained(java.awt.event.FocusEvent e) { focused = true; repaint(); }
            @Override public void focusLost(java.awt.event.FocusEvent e)   { focused = false; repaint(); }
        });
    }

    public void setPlaceholder(String placeholder) {
        this.placeholder = placeholder;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

   
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        float sw = focused ? 2f : 1f;
        java.awt.geom.RoundRectangle2D.Float shape = new java.awt.geom.RoundRectangle2D.Float(
                sw / 2f, sw / 2f, getWidth() - sw, getHeight() - sw, cornerRadius, cornerRadius);
        g2.setColor(Color.WHITE);
        g2.fill(shape);
        g2.setColor(focused ? new Color(198, 40, 40) : new Color(200, 200, 200));
        g2.setStroke(new BasicStroke(sw));
        g2.draw(shape);
        g2.dispose();

    
        super.paintComponent(g);


        if (getPassword().length == 0 && placeholder != null && !placeholder.isEmpty()) {
            Graphics2D gPlaceholder = (Graphics2D) g.create();
            gPlaceholder.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            gPlaceholder.setColor(new Color(165, 165, 165));
            gPlaceholder.setFont(getFont());

            FontMetrics fm = gPlaceholder.getFontMetrics();
            int textY = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
            gPlaceholder.drawString(placeholder, getInsets().left, textY);
            gPlaceholder.dispose();
        }
    }
}
    
public static class RoundedButton extends JButton {
    private int cornerRadius = 20;

    public RoundedButton(String text, int radius) {
        super(text);
        this.cornerRadius = radius;
        setContentAreaFilled(false);
        setFocusPainted(false);
        setBorderPainted(false);
        setOpaque(false);
        setForeground(Color.WHITE);
        setBackground(new Color(204, 85, 0)); 
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        
        if (getModel().isPressed()) {
            g2.setColor(getBackground().darker());
        } else if (getModel().isRollover()) {
            g2.setColor(getBackground().brighter());
        } else {
            g2.setColor(getBackground());
        }

      
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), cornerRadius, cornerRadius);
        g2.dispose();

        super.paintComponent(g);
    }

}
       public static javax.swing.ImageIcon circleIcon(java.awt.image.BufferedImage image,
        int diameter, java.awt.Color borderColor, int borderSize) {

    java.awt.image.BufferedImage out = new java.awt.image.BufferedImage(
            diameter, diameter, java.awt.image.BufferedImage.TYPE_INT_ARGB);
    java.awt.Graphics2D g2 = out.createGraphics();
    g2.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING,
            java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
    g2.setRenderingHint(java.awt.RenderingHints.KEY_INTERPOLATION,
            java.awt.RenderingHints.VALUE_INTERPOLATION_BILINEAR);

    double d = diameter - borderSize;
    java.awt.geom.Ellipse2D circle = new java.awt.geom.Ellipse2D.Double(
            borderSize / 2.0, borderSize / 2.0, d, d);

    java.awt.Graphics2D inside = (java.awt.Graphics2D) g2.create();
    inside.clip(circle);

    if (image != null) {
        // crop the center square so the photo isn't stretched
        int s = Math.min(image.getWidth(), image.getHeight());
        int sx = (image.getWidth() - s) / 2;
        int sy = (image.getHeight() - s) / 2;
        inside.drawImage(image, 0, 0, diameter, diameter,
                sx, sy, sx + s, sy + s, null);
    } else {
        // default placeholder
        inside.setColor(new java.awt.Color(235, 200, 160));
        inside.fill(circle);
        inside.setColor(new java.awt.Color(60, 60, 70));
        inside.fillOval(diameter * 29 / 100, diameter * 12 / 100,
                diameter * 42 / 100, diameter * 42 / 100);
        inside.fillOval(diameter * 12 / 100, diameter * 58 / 100,
                diameter * 76 / 100, diameter * 70 / 100);
    }
    inside.dispose();

    g2.setColor(borderColor);
    g2.setStroke(new java.awt.BasicStroke(borderSize));
    g2.draw(circle);
    g2.dispose();

    return new javax.swing.ImageIcon(out);
}

}
