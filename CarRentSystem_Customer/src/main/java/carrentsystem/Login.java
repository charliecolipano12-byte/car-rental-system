/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package carrentsystem;

import carrentsystem.UIStyleHelper.RoundedButton;
import carrentsystem.UIStyleHelper.RoundedPasswordField;
import carrentsystem.UIStyleHelper.RoundedTextField;
import carrentsystem.UIStyleHelper.RoundedPanel;
import java.awt.Color;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.swing.BorderFactory;
import javax.swing.JOptionPane;
import javax.swing.border.Border;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;


/**
 *
 * @author charl
 */
public class Login extends javax.swing.JFrame {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(Login.class.getName());
    private char defaultEchoChar;
   
    
        private void UI(){
        // padding inside the rounded fields
        txtUsername.setBorder(BorderFactory.createEmptyBorder(0, 14, 0, 14));
        txtPassword.setBorder(BorderFactory.createEmptyBorder(0, 14, 0, 14));

        // "Sign up" looks like a text link, not a box
        btnSignupTo.setBackground(new Color(0, 0, 0, 0));

        // the error line starts empty and clears itself when the user types
        lblError.setText(" ");
        DocumentListener clearError = new DocumentListener() {
            public void insertUpdate(DocumentEvent e)  { lblError.setText(" "); }
            public void removeUpdate(DocumentEvent e)  { lblError.setText(" "); }
            public void changedUpdate(DocumentEvent e) { lblError.setText(" "); }
        };
        txtUsername.getDocument().addDocumentListener(clearError);
        txtPassword.getDocument().addDocumentListener(clearError);

        // start with the cursor in the username field
        javax.swing.SwingUtilities.invokeLater(() -> txtUsername.requestFocusInWindow());
    }

    private void showError(String message) {
        lblError.setText(message);
    }

    public Login() {
        initComponents();
        setIconImage(new javax.swing.ImageIcon(getClass().getResource("/img/logo gamay.png")).getImage());
        defaultEchoChar = txtPassword.getEchoChar();
        txtUsername.setCaretColor(Color.BLACK);
        txtPassword.setCaretColor(Color.BLACK);
        UI();
    }
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jLabel3 = new javax.swing.JLabel();
        jLabel15 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        jLabel11 = new javax.swing.JLabel();
        jLabel13 = new javax.swing.JLabel();
        RoundedPanel = new RoundedPanel(50);
        jPanel3 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jLabel17 = new javax.swing.JLabel();
        jLabel16 = new javax.swing.JLabel();
        jLabel12 = new javax.swing.JLabel();
        chkShowPassword = new javax.swing.JCheckBox();
        jLabel4 = new javax.swing.JLabel();
        btnSignupTo = new UIStyleHelper.RoundedButton("Sign up", 5);
        txtUsername = new RoundedTextField(15,"Username or Email account" );
        txtPassword = new RoundedPasswordField(15, "Enter your password");
        jButton1 = new RoundedButton("LOGIN", 20);
        lblUserTitle = new javax.swing.JLabel();
        lblPassTitle = new javax.swing.JLabel();
        lblError = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Car Rental & Repair Services - Login");
        setPreferredSize(new java.awt.Dimension(1114, 790));
        setResizable(false);
        setSize(new java.awt.Dimension(1114, 790));

        jPanel1.setBackground(new java.awt.Color(0, 0, 0));
        jPanel1.setPreferredSize(new java.awt.Dimension(1114, 790));
        jPanel1.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel3.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/logo (1) (1).png"))); // NOI18N
        jPanel1.add(jLabel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(150, 10, 300, -1));

        jLabel15.setBackground(new java.awt.Color(255, 255, 255));
        jLabel15.setFont(new java.awt.Font("Candara", 1, 18)); // NOI18N
        jLabel15.setForeground(new java.awt.Color(255, 255, 255));
        jLabel15.setText("Drive Today . Keep Tomorrow");
        jPanel1.add(jLabel15, new org.netbeans.lib.awtextra.AbsoluteConstraints(210, 356, -1, 30));

        jLabel7.setBackground(new java.awt.Color(255, 255, 255));
        jLabel7.setFont(new java.awt.Font("Dialog", 1, 42)); // NOI18N
        jLabel7.setForeground(new java.awt.Color(255, 255, 255));
        jLabel7.setText("& ");
        jPanel1.add(jLabel7, new org.netbeans.lib.awtextra.AbsoluteConstraints(450, 260, 60, 43));

        jLabel11.setBackground(new java.awt.Color(255, 255, 255));
        jLabel11.setFont(new java.awt.Font("Dialog", 1, 42)); // NOI18N
        jLabel11.setForeground(new java.awt.Color(255, 255, 255));
        jLabel11.setText("CAR RENTAL ");
        jPanel1.add(jLabel11, new org.netbeans.lib.awtextra.AbsoluteConstraints(160, 260, 300, 43));

        jLabel13.setBackground(new java.awt.Color(255, 255, 255));
        jLabel13.setFont(new java.awt.Font("Dialog", 1, 42)); // NOI18N
        jLabel13.setForeground(new java.awt.Color(255, 255, 255));
        jLabel13.setText("REPAIR SERVICES");
        jPanel1.add(jLabel13, new org.netbeans.lib.awtextra.AbsoluteConstraints(140, 300, -1, 43));

        RoundedPanel.setBackground(new java.awt.Color(255, 255, 255));
        RoundedPanel.setPreferredSize(new java.awt.Dimension(590, 770));
        RoundedPanel.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jPanel3.setBackground(new java.awt.Color(102, 0, 0));
        jPanel3.setPreferredSize(new java.awt.Dimension(590, 3));

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 3, Short.MAX_VALUE)
        );

        RoundedPanel.add(jPanel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 50, 590, 3));

        jLabel1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/logo gamay.png"))); // NOI18N
        RoundedPanel.add(jLabel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 0, 60, -1));

        jLabel17.setFont(new java.awt.Font("Arial Narrow", 1, 18)); // NOI18N
        jLabel17.setForeground(new java.awt.Color(102, 0, 0));
        jLabel17.setText("CAR RENTAL & REPAIR SERVICES");
        RoundedPanel.add(jLabel17, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 10, -1, 30));

        jLabel16.setBackground(new java.awt.Color(51, 51, 51));
        jLabel16.setFont(new java.awt.Font("Segoe UI", 1, 38)); // NOI18N
        jLabel16.setForeground(new java.awt.Color(31, 31, 31));
        jLabel16.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel16.setText("<html>LOG <font color='#660000'>IN</font></html>");
        RoundedPanel.add(jLabel16, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 130, 140, 40));

        jLabel12.setFont(new java.awt.Font("Segoe UI", 0, 15)); // NOI18N
        jLabel12.setForeground(new java.awt.Color(95, 95, 95));
        jLabel12.setText("Access your account to manage rentals ");
        RoundedPanel.add(jLabel12, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 176, -1, 20));

        chkShowPassword.setBackground(new java.awt.Color(255, 255, 255));
        chkShowPassword.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        chkShowPassword.setForeground(new java.awt.Color(95, 95, 95));
        chkShowPassword.setText("Show Password");
        chkShowPassword.setBorder(new javax.swing.border.MatteBorder(null));
        chkShowPassword.addActionListener(this::chkShowPasswordActionPerformed);
        RoundedPanel.add(chkShowPassword, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 406, -1, -1));

        jLabel4.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel4.setForeground(new java.awt.Color(95, 95, 95));
        jLabel4.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel4.setText("I dont have an account.");
        RoundedPanel.add(jLabel4, new org.netbeans.lib.awtextra.AbsoluteConstraints(100, 548, 182, 24));

        btnSignupTo.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnSignupTo.setForeground(new java.awt.Color(198, 40, 40));
        btnSignupTo.setText("Sign up");
        btnSignupTo.setBorder(null);
        btnSignupTo.addActionListener(this::btnSignupToActionPerformed);
        RoundedPanel.add(btnSignupTo, new org.netbeans.lib.awtextra.AbsoluteConstraints(272, 548, 80, 24));

        txtUsername.setFont(new java.awt.Font("Segoe UI", 0, 16)); // NOI18N
        txtUsername.setBorder(null);
        txtUsername.addActionListener(this::txtUsernameActionPerformed);
        RoundedPanel.add(txtUsername, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 256, 400, 50));

        txtPassword.setFont(new java.awt.Font("Segoe UI", 0, 16)); // NOI18N
        txtPassword.setBorder(null);
        txtPassword.addActionListener(this::txtPasswordActionPerformed);
        RoundedPanel.add(txtPassword, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 348, 400, 50));

        jButton1.setBackground(new java.awt.Color(153, 51, 0));
        jButton1.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jButton1.setForeground(new java.awt.Color(255, 255, 255));
        jButton1.setText("LOGIN");
        jButton1.setBorder(null);
        jButton1.addActionListener(this::jButton1ActionPerformed);
        RoundedPanel.add(jButton1, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 470, 400, 52));

        lblUserTitle.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblUserTitle.setForeground(new java.awt.Color(31, 31, 31));
        lblUserTitle.setText("Username or Email");
        RoundedPanel.add(lblUserTitle, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 232, 400, 20));

        lblPassTitle.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblPassTitle.setForeground(new java.awt.Color(31, 31, 31));
        lblPassTitle.setText("Password");
        RoundedPanel.add(lblPassTitle, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 324, 400, 20));

        lblError.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblError.setForeground(new java.awt.Color(198, 40, 40));
        lblError.setText("Invalid username/email or password.");
        RoundedPanel.add(lblError, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 432, 400, 22));

        jPanel1.add(RoundedPanel, new org.netbeans.lib.awtextra.AbsoluteConstraints(600, 20, 480, 720));

        jLabel5.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/cars (1).png"))); // NOI18N
        jPanel1.add(jLabel5, new org.netbeans.lib.awtextra.AbsoluteConstraints(-10, 310, -1, -1));

        jLabel2.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/tejme.jpg"))); // NOI18N
        jPanel1.add(jLabel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 1080, 830));

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, 1114, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(0, 0, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void chkShowPasswordActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_chkShowPasswordActionPerformed
              if (chkShowPassword.isSelected()) {
        txtPassword.setEchoChar((char) 0);
    } else {
        txtPassword.setEchoChar(defaultEchoChar);
    }
    }//GEN-LAST:event_chkShowPasswordActionPerformed
    
    private void btnSignupToActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSignupToActionPerformed
        this.dispose();
        Signup s = new Signup();
        s.pack();
        s.setVisible(true);
        s.setLocationRelativeTo(null);

    }//GEN-LAST:event_btnSignupToActionPerformed

    private void txtUsernameActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtUsernameActionPerformed
                txtPassword.requestFocusInWindow();   
    }//GEN-LAST:event_txtUsernameActionPerformed

    private void txtPasswordActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtPasswordActionPerformed
              jButton1.doClick();                 
    }//GEN-LAST:event_txtPasswordActionPerformed

    private void jButton1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton1ActionPerformed
           String userOrEmail = txtUsername.getText().trim();
    String password = new String(txtPassword.getPassword()).trim();

    if (userOrEmail.isEmpty() || password.isEmpty()) {
        showError("Please enter your username or email and your password.");
        (userOrEmail.isEmpty() ? txtUsername : txtPassword).requestFocusInWindow();
        return;
    }

    // The password is checked in Java against the stored hash, not inside the SQL.
    String sql = "SELECT * FROM users WHERE (username = ? OR email = ?)";

    try (Connection conn = DBConnection.getConnection();
         PreparedStatement pstmt = conn.prepareStatement(sql)) {

        pstmt.setString(1, userOrEmail);
        pstmt.setString(2, userOrEmail);

        ResultSet rs = pstmt.executeQuery();

        if (rs.next() && PasswordUtil.verify(rs.getString("password"), password.toCharArray())) {
            int userId = rs.getInt("id");

            // Accounts created before hashing existed hold a plaintext password: re-save it hashed.
            if (!PasswordUtil.isHashed(rs.getString("password"))) {
                try (PreparedStatement up = conn.prepareStatement(
                        "UPDATE users SET password = ? WHERE id = ?")) {
                    up.setString(1, PasswordUtil.encode(password.toCharArray()));
                    up.setInt(2, userId);
                    up.executeUpdate();
                }
            }
            String fullName = rs.getString("name") + " " + rs.getString("surname");
            String email = rs.getString("email");
            String phone = rs.getString("mobile");
            String licenseNo = rs.getString("license_no");

            // 1. Save ID to session
            BookingData.currentCustomerId = userId;

            // 2. Auto-sync user into 'customers' table so Staff Queue can resolve the name
            String syncSql = "INSERT INTO customers (id, full_name, phone, email, license_no) " +
                             "VALUES (?, ?, ?, ?, ?) " +
                             "ON DUPLICATE KEY UPDATE full_name = VALUES(full_name), email = VALUES(email), phone = VALUES(phone)";

            try (PreparedStatement syncStmt = conn.prepareStatement(syncSql)) {
                syncStmt.setInt(1, userId);
                syncStmt.setString(2, fullName);
                syncStmt.setString(3, phone != null ? phone : "");
                syncStmt.setString(4, email != null ? email : "");
                syncStmt.setString(5, licenseNo != null ? licenseNo : "");
                syncStmt.executeUpdate();
            }

            Dashboard dash = new Dashboard();
            dash.setVisible(true);
            dash.pack();
            dash.setLocationRelativeTo(null);
            this.dispose();
        } else {
            txtPassword.setText("");
            txtPassword.requestFocusInWindow();
            showError("Invalid username/email or password.");
        }

    } catch (SQLException ex) {
        logger.log(java.util.logging.Level.SEVERE, "Login failed: database error", ex);
        showError("Can't reach the database. Make sure MySQL is running (XAMPP).");
    }
    }//GEN-LAST:event_jButton1ActionPerformed
    
   
   

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel RoundedPanel;
    private javax.swing.JButton btnSignupTo;
    private javax.swing.JCheckBox chkShowPassword;
    private javax.swing.JButton jButton1;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel15;
    private javax.swing.JLabel jLabel16;
    private javax.swing.JLabel jLabel17;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JLabel lblError;
    private javax.swing.JLabel lblPassTitle;
    private javax.swing.JLabel lblUserTitle;
    private javax.swing.JPasswordField txtPassword;
    private javax.swing.JTextField txtUsername;
    // End of variables declaration//GEN-END:variables
}
