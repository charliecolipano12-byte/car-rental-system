/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package carrentsystem;

import javax.swing.*;
import javax.swing.plaf.basic.BasicTabbedPaneUI;
import java.awt.*;

public class MinimalTabbedPaneUI extends BasicTabbedPaneUI {

    private static final Color ACCENT    = new Color(0x6E0000);
    private static final Color TEXT_IDLE = new Color(130, 130, 130);
    private static final Color LINE      = new Color(225, 225, 225);

    @Override
    protected void installDefaults() {
        super.installDefaults();
        tabAreaInsets = new Insets(0, 0, 0, 0);
        contentBorderInsets = new Insets(1, 0, 0, 0);
        tabInsets = new Insets(8, 18, 8, 18);
        selectedTabPadInsets = new Insets(0, 0, 0, 0);
    }

    @Override
    protected void paintTabBackground(Graphics g, int tabPlacement, int tabIndex,
            int x, int y, int w, int h, boolean isSelected) {
        g.setColor(Color.WHITE);
        g.fillRect(x, y, w, h);
    }

    @Override
    protected void paintTabBorder(Graphics g, int tabPlacement, int tabIndex,
            int x, int y, int w, int h, boolean isSelected) {
        if (isSelected) {
            g.setColor(ACCENT);
            g.fillRect(x, y + h - 3, w, 3);   // maroon underline
        }
    }

    @Override
    protected void paintText(Graphics g, int tabPlacement, Font font,
            FontMetrics metrics, int tabIndex, String title,
            Rectangle textRect, boolean isSelected) {
        ((Graphics2D) g).setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setFont(font);
        g.setColor(isSelected ? Color.BLACK : TEXT_IDLE);
        g.drawString(title, textRect.x, textRect.y + metrics.getAscent());
    }

    @Override
    protected void paintFocusIndicator(Graphics g, int tabPlacement,
            Rectangle[] rects, int tabIndex, Rectangle iconRect,
            Rectangle textRect, boolean isSelected) { }

    @Override
    protected void paintContentBorderTopEdge(Graphics g, int tabPlacement,
            int selectedIndex, int x, int y, int w, int h) {
        g.setColor(LINE);
        g.drawLine(x, y, x + w - 1, y);       // thin light-gray line under the tabs
    }

    @Override protected void paintContentBorderLeftEdge(Graphics g, int tp, int si, int x, int y, int w, int h) { }
    @Override protected void paintContentBorderRightEdge(Graphics g, int tp, int si, int x, int y, int w, int h) { }
    @Override protected void paintContentBorderBottomEdge(Graphics g, int tp, int si, int x, int y, int w, int h) { }
}