package carrentsystem;

import java.awt.GridLayout;
import java.sql.SQLException;
import java.util.Set;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;

/** A "MORE" tab listing cars from the database that have no designed card. */
final class MoreCars {

    private static final Set<String> HAS_CARD = Set.of(
            "ford everest", "toyota wigo", "mitsubishi mirage", "hilux travo", "ford ranger",
            "toyota hilux", "toyota hiace", "toyota alphard", "suzuki wagon");

    private MoreCars() { }

    static void refresh(JTabbedPane tabs, Consumer<String> onPick) {
        java.util.Map<String, BookingService.Car> cars;
        try {
            cars = BookingService.allCarsByModel();
        } catch (SQLException ex) {
            return;
        }
        JPanel list = new JPanel(new GridLayout(0, 3, 12, 12));
        list.setBackground(java.awt.Color.WHITE);
        list.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        new java.util.TreeMap<>(cars).forEach((key, car) -> {
            if (HAS_CARD.contains(key)) return;
            String note = car.blockedReason() == null
                    ? String.format("\u20B1%,.2f / day", car.dailyRate)
                    : "Not available";
            JButton b = new JButton("<html><center><b>" + car.model + "</b><br>" + note
                    + "</center></html>");
            b.setPreferredSize(new java.awt.Dimension(240, 90));
            b.addActionListener(e -> onPick.accept(car.model));
            list.add(b);
        });

        int old = tabs.indexOfTab("MORE");
        boolean wasOpen = old >= 0 && tabs.getSelectedIndex() == old;
        if (old >= 0) tabs.removeTabAt(old);
        if (list.getComponentCount() == 0) return;

        JPanel top = new JPanel(new java.awt.BorderLayout());   // keeps buttons from stretching
        top.setBackground(java.awt.Color.WHITE);
        top.add(list, java.awt.BorderLayout.NORTH);
        tabs.addTab("MORE", new JScrollPane(top));
        if (wasOpen) tabs.setSelectedIndex(tabs.getTabCount() - 1);
    }
}