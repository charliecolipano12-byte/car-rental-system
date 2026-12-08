package carrentsystem;

import com.toedter.calendar.JCalendar;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Font;
import javax.swing.AbstractButton;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import org.netbeans.lib.awtextra.AbsoluteConstraints;

/**
 * Helpers for the "booking form" tab of Dashboard (vehicle details, dates, calendar).
 * Looks only: nothing here touches booking rules or the database.
 */
final class BookingFormStyle {

    private static final String FONT = "Segoe UI"; // falls back to Dialog where missing

    private BookingFormStyle() { }

    /**
     * Moves a component that was placed in the designer (AbsoluteLayout parent) to a new
     * position/size. Labels become left-aligned so values line up in one column.
     * Pass -1 for width/height to keep the preferred size.
     */
    static void place(JPanel parent, JComponent c, int x, int y, int w, int h) {
        parent.remove(c);
        parent.add(c, new AbsoluteConstraints(x, y, w, h), 0);
        if (c instanceof JLabel) {
            ((JLabel) c).setHorizontalAlignment(SwingConstants.LEFT);
        }
        parent.revalidate();
        parent.repaint();
    }

    /** One-line instruction under the details card, in white so it reads on the red background. */
    static JLabel addHint(JPanel parent, int x, int y, int w, int h) {
        JLabel hint = new JLabel(" ");
        hint.setFont(new Font(FONT, Font.PLAIN, 15));
        hint.setForeground(Color.WHITE);
        parent.add(hint, new AbsoluteConstraints(x, y, w, h), 0);
        return hint;
    }

    /** The big total in brand red so the amount is the first thing the eye finds on the card. */
    static void styleTotal(JLabel total) {
        total.setFont(new Font(FONT, Font.BOLD, 26));
        total.setForeground(BookingsStyle.RED);
    }

    /** Plain values on the white card (dates, days). */
    static void styleValue(JLabel value) {
        value.setFont(new Font(FONT, Font.BOLD, 18));
        value.setForeground(BookingsStyle.INK);
    }

    /** Thin light frame around the vehicle photo instead of the heavy black one. */
    static void styleVehiclePhoto(JLabel photo) {
        photo.setBorder(BorderFactory.createLineBorder(new Color(0xE3E6EC), 1));
    }

    /**
     * Calmer calendar: no week-number column, red Sundays, flat light cell borders.
     * Uses only public JCalendar properties and standard Swing, so it keeps working if
     * the jcalendar version changes; anything it cannot find is simply left as it was.
     */
    static void styleCalendar(JCalendar cal) {
        cal.setWeekOfYearVisible(false);
        cal.setDecorationBordersVisible(false);
        cal.setSundayForeground(BookingsStyle.RED);
        cal.setWeekdayForeground(BookingsStyle.INK);

        // The library re-creates/re-styles its day buttons when it draws the month, so flatten
        // them now, once more after the window has been built, and after every change.
        final Runnable flat = () -> flatten(cal.getDayChooser().getDayPanel());
        flat.run();
        javax.swing.SwingUtilities.invokeLater(flat);
        java.beans.PropertyChangeListener again = e -> javax.swing.SwingUtilities.invokeLater(flat);
        cal.addPropertyChangeListener("calendar", again);
        cal.getDayChooser().addPropertyChangeListener("day", again);
        cal.getMonthChooser().addPropertyChangeListener("month", again);
        cal.getYearChooser().addPropertyChangeListener("year", again);
    }

    private static void flatten(Container c) {
        for (Component k : c.getComponents()) {
            if (k instanceof AbstractButton) {
                AbstractButton b = (AbstractButton) k;
                b.setUI(new javax.swing.plaf.basic.BasicButtonUI()); // drops the Metal bevel
                b.setOpaque(true);
                b.setContentAreaFilled(true);
                b.setBorder(BorderFactory.createLineBorder(new Color(0xE3E6EC)));
                b.setFocusPainted(false);
            } else if (k instanceof Container) {
                flatten((Container) k);
            }
        }
    }
}
