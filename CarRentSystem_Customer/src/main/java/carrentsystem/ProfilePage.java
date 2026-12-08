package carrentsystem;

import java.awt.Color;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.format.DateTimeFormatter;
import javax.imageio.ImageIO;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.filechooser.FileNameExtensionFilter;

/** Everything the My Profile page does: loading, saving, password and photo. */
final class ProfilePage {

    private static final Color RED = new Color(180, 20, 30);

    private final java.awt.Component owner;
    private final JLabel avatar, sidebarAvatar, sidebarName, name, atUsername, vip, rentals,
            username, fullName, license, memberSince;
    private final JTextField[] fields;          // email, mobile, address, city, province/zip
    private final JButton save, discard;
    private String[] saved = {"", "", "", "", ""};
    private boolean loaded = false;

    ProfilePage(java.awt.Component owner, JLabel avatar, JLabel sidebarAvatar, JLabel sidebarName,
                JLabel name, JLabel atUsername, JLabel vip, JLabel rentals,
                JLabel username, JLabel fullName, JLabel license, JLabel memberSince,
                JTextField email, JTextField mobile, JTextField address,
                JTextField city, JTextField province,
                JButton save, JButton discard, JButton changePassword) {
        this.owner = owner;
        this.avatar = avatar;
        this.sidebarAvatar = sidebarAvatar;
        this.sidebarName = sidebarName;
        this.name = name;
        this.atUsername = atUsername;
        this.vip = vip;
        this.rentals = rentals;
        this.username = username;
        this.fullName = fullName;
        this.license = license;
        this.memberSince = memberSince;
        this.fields = new JTextField[] {email, mobile, address, city, province};
        this.save = save;
        this.discard = discard;

        DocumentListener watcher = new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { updateButtons(); }
            @Override public void removeUpdate(DocumentEvent e) { updateButtons(); }
            @Override public void changedUpdate(DocumentEvent e) { updateButtons(); }
        };
        for (JTextField f : fields) f.getDocument().addDocumentListener(watcher);

        save.addActionListener(e -> save());
        discard.addActionListener(e -> showSaved());
        changePassword.addActionListener(e -> changePassword());
    }

    /** Reads the logged-in customer from the database and fills the page. */
    void load() {
        showPhoto(readPhoto());
        String sql = "SELECT u.*, COALESCE(c.completed_rentals, 0) AS done "
                   + "FROM users u LEFT JOIN customers c ON c.id = u.id WHERE u.id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, BookingData.currentCustomerId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return;
                String full = (text(rs, "name") + " " + text(rs, "surname")).trim();
                sidebarName.setText(full);
                name.setText(full);
                fullName.setText(full);
                username.setText(text(rs, "username"));
                atUsername.setText("@" + text(rs, "username"));
                license.setText(text(rs, "license_no"));
                memberSince.setText(joinDate(rs));

                int done = rs.getInt("done");
                boolean isVip = done >= Settings.vipThreshold();
                vip.setText(isVip ? "\u2605 VIP member" : "Regular member");
                vip.setForeground(isVip ? RED : Color.DARK_GRAY);
                vip.setBackground(new Color(0xFCEBED));
                vip.setOpaque(isVip);   // pink badge for VIPs only
                rentals.setText("Completed rentals: " + done);

                // Do not overwrite something the customer is still typing.
                if (!loaded || !isDirty()) {
                    saved = new String[] {text(rs, "email"), text(rs, "mobile"), text(rs, "address"),
                                          text(rs, "city"), text(rs, "province_zip")};
                    showSaved();
                }
                loaded = true;
            }
        } catch (SQLException ex) {
           java.util.logging.Logger.getLogger(ProfilePage.class.getName()).log(java.util.logging.Level.SEVERE, "Profile load failed", ex); 
           error("We couldn't load your profile right now. Please try again later."); 
        }
        updateButtons();
    }

    private static String text(ResultSet rs, String column) throws SQLException {
        String value = rs.getString(column);
        return value == null ? "" : value;
    }

    /** Shows "-" if the users table has no created_at column. */
    private static String joinDate(ResultSet rs) throws SQLException {
        java.sql.ResultSetMetaData meta = rs.getMetaData();
        for (int i = 1; i <= meta.getColumnCount(); i++) {
            if ("created_at".equalsIgnoreCase(meta.getColumnLabel(i))) {
                Timestamp t = rs.getTimestamp(i);
                if (t != null) {
                    return t.toLocalDateTime().format(DateTimeFormatter.ofPattern("MMM d, yyyy"));
                }
            }
        }
        return "-";
    }

    private void showSaved() {
        for (int i = 0; i < fields.length; i++) fields[i].setText(saved[i]);
        updateButtons();
    }

    private boolean isDirty() {
        for (int i = 0; i < fields.length; i++) {
            if (!fields[i].getText().equals(saved[i])) return true;
        }
        return false;
    }

    private void updateButtons() {
        boolean dirty = loaded && isDirty();
        save.setEnabled(dirty);
        discard.setEnabled(dirty);
    }

    private void save() {
        String[] v = new String[fields.length];
        for (int i = 0; i < v.length; i++) v[i] = fields[i].getText().trim();

        // Same rules as the Sign up form.
        if (!v[0].matches("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$")) {
            error("Please enter a valid email address.");
            return;
        }
        if (!v[1].matches("\\d{10,11}")) {
            error("Mobile number must be 10 to 11 digits.");
            return;
        }

        int id = BookingData.currentCustomerId;
        try (Connection conn = DBConnection.getConnection()) {
            // Customers can log in with their email, so two accounts must not share one.
            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT 1 FROM users WHERE email = ? AND id <> ?")) {
                ps.setString(1, v[0]);
                ps.setInt(2, id);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        error("That email is already used by another account.");
                        return;
                    }
                }
            }
            conn.setAutoCommit(false);   // closing without commit rolls both updates back
            try (PreparedStatement ps = conn.prepareStatement(
                    "UPDATE users SET email = ?, mobile = ?, address = ?, city = ?, "
                  + "province_zip = ? WHERE id = ?")) {
                for (int i = 0; i < v.length; i++) ps.setString(i + 1, v[i]);
                ps.setInt(6, id);
                ps.executeUpdate();
            }
            // The staff app reads contact details from the customers table.
            try (PreparedStatement ps = conn.prepareStatement(
                    "UPDATE customers SET email = ?, phone = ? WHERE id = ?")) {
                ps.setString(1, v[0]);
                ps.setString(2, v[1]);
                ps.setInt(3, id);
                ps.executeUpdate();
            }
            conn.commit();
            saved = v;
            showSaved();
            JOptionPane.showMessageDialog(owner, "Your changes were saved.");
        } catch (SQLException ex) {
            java.util.logging.Logger.getLogger(ProfilePage.class.getName()).log(java.util.logging.Level.SEVERE, "Profile save failed", ex); 
            error("We couldn't save your changes. Please try again.");
        }
    }

    private void changePassword() {
        JPasswordField current = new JPasswordField(20);
        JPasswordField fresh = new JPasswordField(20);
        JPasswordField again = new JPasswordField(20);
        Object[] form = {"Current password:", current, "New password:", fresh,
                         "Confirm new password:", again};
        if (JOptionPane.showConfirmDialog(owner, form, "Change password",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) {
            return;
        }
        // Login and Sign up trim passwords, so trim here too.
        String oldPass = new String(current.getPassword()).trim();
        String newPass = new String(fresh.getPassword()).trim();
        if (newPass.length() < 8) {
            error("The new password must be at least 8 characters.");
            return;
        }
        if (!newPass.equals(new String(again.getPassword()).trim())) {
            error("The new passwords do not match.");
            return;
        }
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement find = conn.prepareStatement("SELECT password FROM users WHERE id = ?")) {
            find.setInt(1, BookingData.currentCustomerId);
            try (ResultSet rs = find.executeQuery()) {
                if (!rs.next() || !PasswordUtil.verify(rs.getString(1), oldPass.toCharArray())) {
                    error("Your current password is wrong.");
                    return;
                }
            }
            try (PreparedStatement up = conn.prepareStatement(
                    "UPDATE users SET password = ? WHERE id = ?")) {
                up.setString(1, PasswordUtil.encode(newPass.toCharArray()));
                up.setInt(2, BookingData.currentCustomerId);
                up.executeUpdate();
            }
            JOptionPane.showMessageDialog(owner, "Password changed.");
        } catch (SQLException ex) {
            java.util.logging.Logger.getLogger(ProfilePage.class.getName()).log(java.util.logging.Level.SEVERE, "Password change failed", ex); 
            error("We couldn't change your password. Please try again.");
        }
    }

    // ---------- photo (kept as a file on this computer, no database change) ----------

    private static File photoFile() {
        return new File(System.getProperty("user.home"),
                ".carrental/avatars/" + BookingData.currentCustomerId + ".png");
    }

    private static BufferedImage readPhoto() {
        try {
            return photoFile().isFile() ? ImageIO.read(photoFile()) : null;
        } catch (IOException e) {
            return null;
        }
    }

    private void showPhoto(BufferedImage img) {
        avatar.setIcon(UIStyleHelper.circleIcon(img, 157, RED, 3));
        sidebarAvatar.setIcon(UIStyleHelper.circleIcon(img, 160, RED, 3));
    }

    void changePhoto() {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileFilter(new FileNameExtensionFilter(
                "Images", "png", "jpg", "jpeg", "gif", "bmp"));
        if (chooser.showOpenDialog(owner) != JFileChooser.APPROVE_OPTION) return;

        File file = chooser.getSelectedFile();
        if (file.length() > 8 * 1024 * 1024) {
            error("Image must be 8 MB or less.");
            return;
        }
        try {
            BufferedImage img = ImageIO.read(file);
            if (img == null) {
                error("That file is not a valid image.");
                return;
            }
            showPhoto(img);
            File target = photoFile();
            target.getParentFile().mkdirs();
            ImageIO.write(img, "png", target);
        } catch (IOException ex) {
            error("Could not open or save the image.");
        }
    }

    void removePhoto() {
        if (photoFile().isFile() && !photoFile().delete()) {
            error("Could not remove the saved photo.");
            return;
        }
        showPhoto(null);
    }

    private void error(String message) {
        JOptionPane.showMessageDialog(owner, message, "My Profile", JOptionPane.WARNING_MESSAGE);
    }
}
