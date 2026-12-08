/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JDialog.java to edit this template
 */
package com.mycompany.carrentalforms;

/**
 *
 * @author charl
 */
public class ManageStaffDialog extends javax.swing.JDialog {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(ManageStaffDialog.class.getName());

        private final StaffDAO dao = new StaffDAO();
    private Staff me;
    private java.util.List<Staff> rows = new java.util.ArrayList<>();

    public ManageStaffDialog(java.awt.Frame parent, Staff me) {
        super(parent, "Manage staff", true);
        this.me = me;
        initComponents();
        tblStaff.setModel(new javax.swing.table.DefaultTableModel(
                new String[] {"Username", "Full name", "Role"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        });
        tblStaff.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        tblStaff.setRowHeight(26);
        setLocationRelativeTo(parent);
        reload();
    }

    private interface Task { void go() throws java.sql.SQLException; }

    private void run(Task task) {
        try {
            task.go();
        } catch (java.sql.SQLException ex) {
            warn(ex.getErrorCode() == 1062 ? "That username is already taken."
                    : "Database error: " + ex.getMessage());
        }
        reload();
    }

    private void reload() {
        try {
            rows = dao.listAll();
        } catch (java.sql.SQLException ex) {
            warn("Could not load staff: " + ex.getMessage());
            return;
        }
        javax.swing.table.DefaultTableModel model =
                (javax.swing.table.DefaultTableModel) tblStaff.getModel();
        model.setRowCount(0);
        for (Staff s : rows) {
            model.addRow(new Object[] {s.getUsername(), s.getFullName(), s.getRole()});
        }
    }

    private Staff selected() {
        int r = tblStaff.getSelectedRow();
        if (r < 0) {
            warn("Select a staff member first.");
            return null;
        }
        return rows.get(r);
    }

    private void addStaff() throws java.sql.SQLException {
        javax.swing.JTextField username = new javax.swing.JTextField();
        javax.swing.JTextField fullName = new javax.swing.JTextField();
        javax.swing.JPasswordField password = new javax.swing.JPasswordField();
        javax.swing.JComboBox<String> role =
                new javax.swing.JComboBox<>(new String[] {"STAFF", "ADMIN"});
        Object[] form = {"Username:", username, "Full name:", fullName,
                         "Password (8+ characters):", password, "Role:", role};
        if (!confirm(form, "Add staff")) return;

        String user = username.getText().trim();
        String name = fullName.getText().trim();
        if (user.isEmpty() || name.isEmpty() || password.getPassword().length < 8) {
            warn("Fill in all fields. The password needs at least 8 characters.");
            return;
        }
        dao.add(user, name, password.getPassword(), (String) role.getSelectedItem());
    }

    private void editStaff() throws java.sql.SQLException {
        Staff s = selected();
        if (s == null) return;
        javax.swing.JTextField fullName = new javax.swing.JTextField(s.getFullName());
        javax.swing.JComboBox<String> role =
                new javax.swing.JComboBox<>(new String[] {"STAFF", "ADMIN"});
        role.setSelectedItem(s.getRole().toUpperCase());
        role.setEnabled(s.getId() != me.getId());   // an admin cannot demote themselves
        if (!confirm(new Object[] {"Full name:", fullName, "Role:", role},
                "Edit " + s.getUsername())) return;

        if (fullName.getText().trim().isEmpty()) {
            warn("Full name is required.");
            return;
        }
        dao.update(s.getId(), fullName.getText().trim(), (String) role.getSelectedItem());
    }

    private void resetPassword() throws java.sql.SQLException {
        Staff s = selected();
        if (s == null) return;
        javax.swing.JPasswordField password = new javax.swing.JPasswordField();
        if (!confirm(new Object[] {"New password (8+ characters):", password},
                "Reset password for " + s.getUsername())) return;
        if (password.getPassword().length < 8) {
            warn("The password needs at least 8 characters.");
            return;
        }
        dao.setPassword(s.getId(), password.getPassword());
        javax.swing.JOptionPane.showMessageDialog(this, "Password changed.");
    }

    private void deleteStaff() throws java.sql.SQLException {
        Staff s = selected();
        if (s == null) return;
        if (s.getId() == me.getId()) {
            warn("You cannot delete your own account.");
            return;
        }
        if (!confirm("Delete " + s.getFullName() + "?", "Delete staff")) return;
        if (!dao.delete(s.getId())) {
            warn("This person has handled bookings, so they are kept for the history.\n"
                    + "Use Reset password to stop them logging in.");
        }
    }

    private boolean confirm(Object message, String title) {
        return javax.swing.JOptionPane.showConfirmDialog(this, message, title,
                javax.swing.JOptionPane.OK_CANCEL_OPTION,
                javax.swing.JOptionPane.PLAIN_MESSAGE) == javax.swing.JOptionPane.OK_OPTION;
    }

    private void warn(String message) {
        javax.swing.JOptionPane.showMessageDialog(this, message, "Manage staff",
                javax.swing.JOptionPane.WARNING_MESSAGE);
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblStaff = new javax.swing.JTable();
        btnDelete = new javax.swing.JButton();
        btnAdd = new javax.swing.JButton();
        btnEdit = new javax.swing.JButton();
        btnResetpassword = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);

        jPanel1.setPreferredSize(new java.awt.Dimension(560, 360));

        jScrollPane1.setPreferredSize(new java.awt.Dimension(536, 290));

        tblStaff.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        jScrollPane1.setViewportView(tblStaff);

        btnDelete.setText("Delete");
        btnDelete.setPreferredSize(new java.awt.Dimension(90, 32));
        btnDelete.addActionListener(this::btnDeleteActionPerformed);

        btnAdd.setText("Add");
        btnAdd.setPreferredSize(new java.awt.Dimension(90, 32));
        btnAdd.addActionListener(this::btnAddActionPerformed);

        btnEdit.setText("Edit");
        btnEdit.setPreferredSize(new java.awt.Dimension(90, 32));
        btnEdit.addActionListener(this::btnEditActionPerformed);

        btnResetpassword.setText("Reset password");
        btnResetpassword.setPreferredSize(new java.awt.Dimension(140, 32));
        btnResetpassword.addActionListener(this::btnResetpasswordActionPerformed);

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(btnAdd, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(65, 65, 65)
                        .addComponent(btnEdit, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnDelete, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(55, 55, 55)
                        .addComponent(btnResetpassword, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(12, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnDelete, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnAdd, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnEdit, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnResetpassword, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(20, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnAddActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAddActionPerformed
        run(this::addStaff);
    }//GEN-LAST:event_btnAddActionPerformed

    private void btnEditActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEditActionPerformed
        run(this::editStaff);
    }//GEN-LAST:event_btnEditActionPerformed

    private void btnDeleteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDeleteActionPerformed
        run(this::deleteStaff);
    }//GEN-LAST:event_btnDeleteActionPerformed

    private void btnResetpasswordActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnResetpasswordActionPerformed
        run(this::resetPassword);
    }//GEN-LAST:event_btnResetpasswordActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAdd;
    private javax.swing.JButton btnDelete;
    private javax.swing.JButton btnEdit;
    private javax.swing.JButton btnResetpassword;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable tblStaff;
    // End of variables declaration//GEN-END:variables
}
