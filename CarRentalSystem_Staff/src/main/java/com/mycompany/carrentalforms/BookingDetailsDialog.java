/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JDialog.java to edit this template
 */
package com.mycompany.carrentalforms;

import java.awt.Color;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

/**
 *
 * @author charl
 */
public class BookingDetailsDialog extends javax.swing.JDialog {
    
    private Booking booking;
    private Staff staff;
    private boolean processed = false;
    private static final java.time.format.DateTimeFormatter FMT =
            java.time.format.DateTimeFormatter.ofPattern("MMM d, yyyy h:mm a");

    public void setStaff(Staff staff) { this.staff = staff; }
    public boolean isProcessed()      { return processed; }
    private int staffId()             { return staff == null ? 0 : staff.getId(); }
    private static String nz(String s){ return (s == null || s.isBlank()) ? "-" : s; }
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(BookingDetailsDialog.class.getName());

    private void buttonColorBorder(){
    Color fill    = new Color(40, 8, 12);      // dark red-black fill
    Color hover   = new Color(70, 12, 20);     // slightly lighter when hovering
    Color outline = new Color(190, 30, 45);    // red outline
    Color text    = new Color(240, 80, 90);    // light red text

    ((RoundedUI.RoundedButton) btnConfirmBooking).setColors(fill, hover, outline);
    btnConfirmBooking.setForeground(new Color(255,255,240));
    
    ((RoundedUI.RoundedButton) btnRejectBooking).setColors(fill, hover, outline);
    btnRejectBooking.setForeground(text);
    
    ((RoundedUI.RoundedButton) btnCancel).setColors(fill, hover, outline);
    btnCancel.setForeground(text);
    
    ((RoundedUI.RoundedButton) btnViewLicense).setColors(fill, hover, outline);
    btnViewLicense.setForeground(text);
    
}
    
    private void panelBackgroundColor(){
        jPanel2.setBackground(new Color(24, 10, 13, 200));
        jPanel3.setBackground(new Color(24, 10, 13, 200));
        jPanel4.setBackground(new Color(24, 10, 13, 200));
        Color containerLine = new Color(110, 22, 30); 
        
      
        JPanel[] containers={
            jPanel2,jPanel3,jPanel4
        };
        
         for (int i = 0; i < containers.length; i++) {
        RoundedUI.RoundedPanel p = (RoundedUI.RoundedPanel) containers[i];
        p.setBorderColor(containerLine);
        p.setBorderWidth(1.5f);
    }
    }
    
    public BookingDetailsDialog(java.awt.Frame parent, boolean modal) {
        super(parent, modal);
        initComponents();
        panelBackgroundColor();
        buttonColorBorder();
        btnCancel.addActionListener(e -> dispose());
    }
    
   public void setBooking(Booking booking) {
    this.booking = booking;
    Customer c = booking.getCustomer();

    csName.setText(nz(c.getFullName()));
    showCustomerPicture(c.getId());
    csEmail.setText(nz(c.getEmail()));
    csPhoneNumber2.setText(nz(c.getPhone()));
    csLicenseNo.setText(nz(c.getLicenseNo()));
             try {
            csAddress.setText("<html>" + nz(new CustomerDAO().getAddress(c.getId())) + "</html>");
        } catch (java.sql.SQLException ex) {
            csAddress.setText("-");
            logger.log(java.util.logging.Level.WARNING, "Could not load the address", ex);
        }
        csAddress.setToolTipText(csAddress.getText().replaceAll("</?html>", ""));
        csEmail.setToolTipText(c.getEmail());
    

    if (c.isVip()) {
        lblVip.setText("★ VIP (" + c.getCompletedRentals() + " rentals)");
        lblVip.setForeground(new Color(212, 175, 55));
    } else {
        lblVip.setText(c.rentalsToVip() + " more rentals to VIP");
        lblVip.setForeground(Color.GRAY);
    }

    csBookingId.setText(booking.getId());
    csStatus.setText(booking.getStatus());
    csDateTime.setText(booking.getTimestamp().format(FMT));
    csWaiting.setText(java.time.Duration.between(
            booking.getTimestamp(), java.time.LocalDateTime.now()).toMinutes() + " min");
    carPickupDate.setText(booking.getPickup().format(FMT));
    carReturnDate.setText(booking.getReturnDate().format(FMT));
    // Inclusive calendar days, same rule as the customer app
    long days = java.time.temporal.ChronoUnit.DAYS.between(
        booking.getPickup().toLocalDate(),
        booking.getReturnDate().toLocalDate()) + 1;
    rentalDuration.setText(days + (days == 1 ? " day" : " days"));
    rentalTotalBill.setText(String.format("PHP %,.2f", booking.getTotal()));

    try {
        Car car = new CarDAO().findById(booking.getCarId());
        if (car != null) {
            showCarPicture(car.getModel());
            rentalCarModel.setText(car.getModel());
            rentalCarType.setText(car.getType());
            rentalPlateNumber.setText(car.getPlate());
            rentalCarRate.setText(String.format("PHP %,.0f", car.getDailyRate()));
            rentalDailyRate.setText(String.format("PHP %,.2f / day", car.getDailyRate()));
        }
    } catch (java.sql.SQLException ex) {
        logger.log(java.util.logging.Level.WARNING, "Could not load car details", ex);
    }
}
   
   private void showLicense() {
    if (booking == null) return;
    try {
        String[] paths = new CustomerDAO().getLicensePaths(booking.getCustomer().getId());
        javax.swing.JPanel panel = new javax.swing.JPanel(new java.awt.GridLayout(1, 2, 10, 0));
        for (int i = 0; i < 2; i++) {
            String side = i == 0 ? "Front" : "Back";
            javax.swing.JLabel label = new javax.swing.JLabel(side + ": not available on this PC");
            if (paths != null && paths[i] != null && new java.io.File(paths[i]).isFile()) {
                java.awt.Image img = new javax.swing.ImageIcon(paths[i]).getImage();
                label.setText(null);
                label.setIcon(new javax.swing.ImageIcon(
                        img.getScaledInstance(360, -1, java.awt.Image.SCALE_SMOOTH)));
                label.setBorder(javax.swing.BorderFactory.createTitledBorder(side));
            }
            panel.add(label);
        }
        JOptionPane.showMessageDialog(this, panel,
                "License " + booking.getCustomer().getLicenseNo(), JOptionPane.PLAIN_MESSAGE);
    } catch (java.sql.SQLException ex) {
        JOptionPane.showMessageDialog(this, "Could not load the license:\n" + ex.getMessage(),
                "Database error", JOptionPane.ERROR_MESSAGE);
    }
}
   private void showCustomerPicture(int customerId) {
    int size = Math.min(customerPicture.getWidth(), customerPicture.getHeight());
    if (size <= 0) size = 100;
    java.io.File file = new java.io.File(System.getProperty("user.home"),
            ".carrental/avatars/" + customerId + ".png");
    customerPicture.setIcon(null);
    customerPicture.setText("No photo");
    customerPicture.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
    if (!file.isFile()) return;
    try {
        java.awt.image.BufferedImage img = javax.imageio.ImageIO.read(file);
        if (img == null) return;
        java.awt.image.BufferedImage out = new java.awt.image.BufferedImage(
                size, size, java.awt.image.BufferedImage.TYPE_INT_ARGB);
        java.awt.Graphics2D g = out.createGraphics();
        g.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING,
                java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(java.awt.RenderingHints.KEY_INTERPOLATION,
                java.awt.RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g.setClip(new java.awt.geom.Ellipse2D.Double(0, 0, size, size));
        int s = Math.min(img.getWidth(), img.getHeight());   // center square
        int x = (img.getWidth() - s) / 2, y = (img.getHeight() - s) / 2;
        g.drawImage(img, 0, 0, size, size, x, y, x + s, y + s, null);
        g.dispose();
        customerPicture.setText(null);
        customerPicture.setIcon(new javax.swing.ImageIcon(out));
    } catch (java.io.IOException ex) {
        logger.log(java.util.logging.Level.WARNING, "Could not load the photo", ex);
    }
}

private void showCarPicture(String model) {
    java.util.Map<String, String> files = java.util.Map.of(
            "Ford Everest", "Ford Everest Titanium.png",
            "Toyota Wigo", "Toyota wigo.png",
            "Mitsubishi Mirage", "Mitsubishi Mirage.png",
            "Suzuki Wagon", "Suzuki Every Wagon.png",
            "Toyota Alphard", "Toyota Alphard.png",
            "Toyota Hiace", "Toyota Hiace Commuter Deluxe.png",
            "Hilux Travo", "hilux travo pick up truck.png",
            "Ford Ranger", "fors.png",
            "Toyota Hilux", "hilux.png");
    csSelectedCar.setIcon(null);
    csSelectedCar.setText("No picture");
    csSelectedCar.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
    String file = files.get(model);
    java.net.URL url = file == null ? null : getClass().getResource("/img/" + file);
    if (url == null) return;
    javax.swing.ImageIcon icon = new javax.swing.ImageIcon(url);
    int w = csSelectedCar.getWidth() > 0 ? csSelectedCar.getWidth() : 140;
    int h = csSelectedCar.getHeight() > 0 ? csSelectedCar.getHeight() : 120;
    double scale = Math.min((double) w / icon.getIconWidth(), (double) h / icon.getIconHeight());
    csSelectedCar.setText(null);
    csSelectedCar.setIcon(new javax.swing.ImageIcon(icon.getImage().getScaledInstance(
            (int) (icon.getIconWidth() * scale), (int) (icon.getIconHeight() * scale),
            java.awt.Image.SCALE_SMOOTH)));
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
        jLabel13 = new javax.swing.JLabel();
        btnConfirmBooking = new RoundedUI.RoundedButton(12);
        btnRejectBooking = new RoundedUI.RoundedButton(12);
        btnCancel = new RoundedUI.RoundedButton(12);
        jLabel1 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jPanel2 = new RoundedUI.RoundedPanel(10)
        ;
        csEmail = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        csName = new javax.swing.JLabel();
        csPhoneNumber1 = new javax.swing.JLabel();
        csPhoneNumber2 = new javax.swing.JLabel();
        csAddress = new javax.swing.JLabel();
        csPhoneNumber6 = new javax.swing.JLabel();
        csLicenseNo = new javax.swing.JLabel();
        jPanel6 = new javax.swing.JPanel();
        lblVip = new javax.swing.JLabel();
        customerPicture = new javax.swing.JLabel();
        jPanel4 = new RoundedUI.RoundedPanel(10);
        rentalCarModel = new javax.swing.JLabel();
        csSelectedCar = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();
        rentalCarType = new javax.swing.JLabel();
        rentalCarRate = new javax.swing.JLabel();
        csPhoneNumber8 = new javax.swing.JLabel();
        csPhoneNumber10 = new javax.swing.JLabel();
        rentalPlateNumber = new javax.swing.JLabel();
        jPanel5 = new javax.swing.JPanel();
        jPanel3 = new RoundedUI.RoundedPanel(10);
        jLabel10 = new javax.swing.JLabel();
        jPanel7 = new javax.swing.JPanel();
        csPhoneNumber12 = new javax.swing.JLabel();
        csPhoneNumber13 = new javax.swing.JLabel();
        csPhoneNumber14 = new javax.swing.JLabel();
        csPhoneNumber15 = new javax.swing.JLabel();
        jLabel11 = new javax.swing.JLabel();
        jPanel8 = new javax.swing.JPanel();
        jPanel9 = new javax.swing.JPanel();
        csPhoneNumber16 = new javax.swing.JLabel();
        csPhoneNumber17 = new javax.swing.JLabel();
        csPhoneNumber18 = new javax.swing.JLabel();
        jLabel12 = new javax.swing.JLabel();
        csPhoneNumber19 = new javax.swing.JLabel();
        csPhoneNumber20 = new javax.swing.JLabel();
        rentalTotalBill = new javax.swing.JLabel();
        csBookingId = new javax.swing.JLabel();
        csStatus = new javax.swing.JLabel();
        csDateTime = new javax.swing.JLabel();
        csWaiting = new javax.swing.JLabel();
        carPickupDate = new javax.swing.JLabel();
        carReturnDate = new javax.swing.JLabel();
        rentalDuration = new javax.swing.JLabel();
        rentalDailyRate = new javax.swing.JLabel();
        btnViewLicense = new RoundedUI.RoundedButton(12)
        ;
        jLabel4 = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setResizable(false);

        jPanel1.setPreferredSize(new java.awt.Dimension(480, 630));
        jPanel1.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel13.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/Logo.png"))); // NOI18N
        jLabel13.setText("jLabel13");
        jPanel1.add(jLabel13, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 10, 80, 70));

        btnConfirmBooking.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnConfirmBooking.setText("Confirm ");
        btnConfirmBooking.addActionListener(this::btnConfirmBookingActionPerformed);
        jPanel1.add(btnConfirmBooking, new org.netbeans.lib.awtextra.AbsoluteConstraints(390, 540, -1, 30));

        btnRejectBooking.setText("Reject Booking");
        btnRejectBooking.addActionListener(this::btnRejectBookingActionPerformed);
        jPanel1.add(btnRejectBooking, new org.netbeans.lib.awtextra.AbsoluteConstraints(480, 540, 120, 30));

        btnCancel.setText("Cancel");
        jPanel1.add(btnCancel, new org.netbeans.lib.awtextra.AbsoluteConstraints(250, 540, -1, 30));

        jLabel1.setBackground(new java.awt.Color(255, 255, 255));
        jLabel1.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(255, 255, 255));
        jLabel1.setText("Customer Details");
        jPanel1.add(jLabel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(110, 20, -1, -1));

        jLabel3.setBackground(new java.awt.Color(255, 255, 255));
        jLabel3.setForeground(new java.awt.Color(255, 255, 255));
        jLabel3.setText("Complete information of the customer and their booking.");
        jPanel1.add(jLabel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(110, 50, 360, -1));

        jPanel2.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        csEmail.setForeground(new java.awt.Color(255, 255, 255));
        csEmail.setText("<csEmail>");
        jPanel2.add(csEmail, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 90, 190, 20));

        jLabel5.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel5.setForeground(new java.awt.Color(240, 80, 90));
        jLabel5.setText("- Personal Info's -");
        jPanel2.add(jLabel5, new org.netbeans.lib.awtextra.AbsoluteConstraints(2, 1, -1, -1));

        csName.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        csName.setForeground(new java.awt.Color(255, 255, 255));
        csName.setText("<Name>");
        jPanel2.add(csName, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 30, 110, -1));

        csPhoneNumber1.setForeground(new java.awt.Color(200, 200, 205));
        csPhoneNumber1.setText("Address:");
        jPanel2.add(csPhoneNumber1, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 170, 90, 20));

        csPhoneNumber2.setForeground(new java.awt.Color(255, 255, 255));
        csPhoneNumber2.setText("<Phone Number>");
        jPanel2.add(csPhoneNumber2, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 60, 100, 20));

        csAddress.setForeground(new java.awt.Color(255, 255, 255));
        csAddress.setText("########");
        csAddress.setVerticalAlignment(javax.swing.SwingConstants.TOP);
        jPanel2.add(csAddress, new org.netbeans.lib.awtextra.AbsoluteConstraints(100, 170, 140, 50));

        csPhoneNumber6.setForeground(new java.awt.Color(200, 200, 205));
        csPhoneNumber6.setText("License No.");
        jPanel2.add(csPhoneNumber6, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 140, 80, 30));

        csLicenseNo.setForeground(new java.awt.Color(255, 255, 255));
        csLicenseNo.setText("########");
        jPanel2.add(csLicenseNo, new org.netbeans.lib.awtextra.AbsoluteConstraints(100, 140, 80, 30));

        jPanel6.setBackground(new java.awt.Color(110, 22, 30));
        jPanel6.setPreferredSize(new java.awt.Dimension(290, 1));

        javax.swing.GroupLayout jPanel6Layout = new javax.swing.GroupLayout(jPanel6);
        jPanel6.setLayout(jPanel6Layout);
        jPanel6Layout.setHorizontalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 290, Short.MAX_VALUE)
        );
        jPanel6Layout.setVerticalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
        );

        jPanel2.add(jPanel6, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 135, 290, 1));

        lblVip.setForeground(new java.awt.Color(255, 255, 255));
        lblVip.setText("<csEmail>");
        jPanel2.add(lblVip, new org.netbeans.lib.awtextra.AbsoluteConstraints(165, 110, 130, 20));

        customerPicture.setForeground(new java.awt.Color(255, 255, 255));
        customerPicture.setText("customer pic");
        jPanel2.add(customerPicture, new org.netbeans.lib.awtextra.AbsoluteConstraints(170, 10, 110, 90));

        jPanel1.add(jPanel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 90, 310, 230));

        jPanel4.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        rentalCarModel.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        rentalCarModel.setForeground(new java.awt.Color(255, 255, 255));
        rentalCarModel.setText("<Model>");
        jPanel4.add(rentalCarModel, new org.netbeans.lib.awtextra.AbsoluteConstraints(220, 60, -1, -1));

        csSelectedCar.setForeground(new java.awt.Color(255, 255, 255));
        csSelectedCar.setText("car picture");
        jPanel4.add(csSelectedCar, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 50, 110, 100));

        jLabel8.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel8.setForeground(new java.awt.Color(255, 255, 255));
        jLabel8.setText("Selected Car");
        jPanel4.add(jLabel8, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 10, -1, -1));

        rentalCarType.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        rentalCarType.setForeground(new java.awt.Color(255, 255, 255));
        rentalCarType.setText("<Type of Car>");
        jPanel4.add(rentalCarType, new org.netbeans.lib.awtextra.AbsoluteConstraints(130, 60, -1, -1));

        rentalCarRate.setForeground(new java.awt.Color(255, 255, 255));
        rentalCarRate.setText("########");
        jPanel4.add(rentalCarRate, new org.netbeans.lib.awtextra.AbsoluteConstraints(220, 120, 80, 20));

        csPhoneNumber8.setForeground(new java.awt.Color(200, 200, 205));
        csPhoneNumber8.setText("Daily Rate:");
        jPanel4.add(csPhoneNumber8, new org.netbeans.lib.awtextra.AbsoluteConstraints(130, 120, 80, 20));

        csPhoneNumber10.setForeground(new java.awt.Color(200, 200, 205));
        csPhoneNumber10.setText("Plate Number: ");
        jPanel4.add(csPhoneNumber10, new org.netbeans.lib.awtextra.AbsoluteConstraints(130, 90, 80, 20));

        rentalPlateNumber.setForeground(new java.awt.Color(255, 255, 255));
        rentalPlateNumber.setText("########");
        jPanel4.add(rentalPlateNumber, new org.netbeans.lib.awtextra.AbsoluteConstraints(220, 90, 80, 20));

        jPanel5.setBackground(new java.awt.Color(110, 22, 30));
        jPanel5.setPreferredSize(new java.awt.Dimension(290, 1));

        javax.swing.GroupLayout jPanel5Layout = new javax.swing.GroupLayout(jPanel5);
        jPanel5.setLayout(jPanel5Layout);
        jPanel5Layout.setHorizontalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 290, Short.MAX_VALUE)
        );
        jPanel5Layout.setVerticalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
        );

        jPanel4.add(jPanel5, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 30, 290, 1));

        jPanel1.add(jPanel4, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 370, 310, 160));

        jPanel3.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel10.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel10.setForeground(new java.awt.Color(240, 80, 90));
        jLabel10.setText("- Booking Information -");
        jPanel3.add(jLabel10, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 10, -1, -1));

        jPanel7.setBackground(new java.awt.Color(110, 22, 30));
        jPanel7.setPreferredSize(new java.awt.Dimension(290, 1));

        javax.swing.GroupLayout jPanel7Layout = new javax.swing.GroupLayout(jPanel7);
        jPanel7.setLayout(jPanel7Layout);
        jPanel7Layout.setHorizontalGroup(
            jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 240, Short.MAX_VALUE)
        );
        jPanel7Layout.setVerticalGroup(
            jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
        );

        jPanel3.add(jPanel7, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 32, 240, 1));

        csPhoneNumber12.setForeground(new java.awt.Color(200, 200, 205));
        csPhoneNumber12.setText("Total Amount:");
        jPanel3.add(csPhoneNumber12, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 370, 80, 20));

        csPhoneNumber13.setForeground(new java.awt.Color(200, 200, 205));
        csPhoneNumber13.setText("Booking ID:");
        jPanel3.add(csPhoneNumber13, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 50, 80, 20));

        csPhoneNumber14.setForeground(new java.awt.Color(200, 200, 205));
        csPhoneNumber14.setText("Status:");
        jPanel3.add(csPhoneNumber14, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 80, 80, 20));

        csPhoneNumber15.setForeground(new java.awt.Color(200, 200, 205));
        csPhoneNumber15.setText("Date / time requested:");
        jPanel3.add(csPhoneNumber15, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 110, 130, 20));

        jLabel11.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel11.setForeground(new java.awt.Color(255, 255, 255));
        jLabel11.setText("Pricing");
        jPanel3.add(jLabel11, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 290, 50, 20));

        jPanel8.setBackground(new java.awt.Color(110, 22, 30));
        jPanel8.setPreferredSize(new java.awt.Dimension(290, 1));

        javax.swing.GroupLayout jPanel8Layout = new javax.swing.GroupLayout(jPanel8);
        jPanel8.setLayout(jPanel8Layout);
        jPanel8Layout.setHorizontalGroup(
            jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 240, Short.MAX_VALUE)
        );
        jPanel8Layout.setVerticalGroup(
            jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
        );

        jPanel3.add(jPanel8, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 192, 240, -1));

        jPanel9.setBackground(new java.awt.Color(110, 22, 30));
        jPanel9.setPreferredSize(new java.awt.Dimension(290, 1));

        javax.swing.GroupLayout jPanel9Layout = new javax.swing.GroupLayout(jPanel9);
        jPanel9.setLayout(jPanel9Layout);
        jPanel9Layout.setHorizontalGroup(
            jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 240, Short.MAX_VALUE)
        );
        jPanel9Layout.setVerticalGroup(
            jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
        );

        jPanel3.add(jPanel9, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 313, 240, -1));

        csPhoneNumber16.setForeground(new java.awt.Color(200, 200, 205));
        csPhoneNumber16.setText("Waiting:");
        jPanel3.add(csPhoneNumber16, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 140, 50, 20));

        csPhoneNumber17.setForeground(new java.awt.Color(200, 200, 205));
        csPhoneNumber17.setText("Pick-up date and time:");
        jPanel3.add(csPhoneNumber17, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 200, 120, 20));

        csPhoneNumber18.setForeground(new java.awt.Color(200, 200, 205));
        csPhoneNumber18.setText("Return date and time:");
        jPanel3.add(csPhoneNumber18, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 230, 120, 20));

        jLabel12.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel12.setForeground(new java.awt.Color(255, 255, 255));
        jLabel12.setText("Rental Period");
        jPanel3.add(jLabel12, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 170, 90, 20));

        csPhoneNumber19.setForeground(new java.awt.Color(200, 200, 205));
        csPhoneNumber19.setText("Duration:");
        jPanel3.add(csPhoneNumber19, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 260, 90, 20));

        csPhoneNumber20.setForeground(new java.awt.Color(200, 200, 205));
        csPhoneNumber20.setText("Daily Rate:");
        jPanel3.add(csPhoneNumber20, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 330, 60, 20));

        rentalTotalBill.setForeground(new java.awt.Color(255, 255, 255));
        rentalTotalBill.setText("########");
        jPanel3.add(rentalTotalBill, new org.netbeans.lib.awtextra.AbsoluteConstraints(140, 370, 140, 20));

        csBookingId.setForeground(new java.awt.Color(255, 255, 255));
        csBookingId.setText("########");
        jPanel3.add(csBookingId, new org.netbeans.lib.awtextra.AbsoluteConstraints(140, 50, 80, 20));

        csStatus.setForeground(new java.awt.Color(255, 255, 255));
        csStatus.setText("########");
        jPanel3.add(csStatus, new org.netbeans.lib.awtextra.AbsoluteConstraints(140, 80, 90, 20));

        csDateTime.setForeground(new java.awt.Color(255, 255, 255));
        csDateTime.setText("########");
        jPanel3.add(csDateTime, new org.netbeans.lib.awtextra.AbsoluteConstraints(140, 110, 150, 20));

        csWaiting.setForeground(new java.awt.Color(255, 255, 255));
        csWaiting.setText("########");
        jPanel3.add(csWaiting, new org.netbeans.lib.awtextra.AbsoluteConstraints(140, 140, 100, 20));

        carPickupDate.setForeground(new java.awt.Color(255, 255, 255));
        carPickupDate.setText("########");
        jPanel3.add(carPickupDate, new org.netbeans.lib.awtextra.AbsoluteConstraints(140, 200, 140, 20));

        carReturnDate.setForeground(new java.awt.Color(255, 255, 255));
        carReturnDate.setText("########");
        jPanel3.add(carReturnDate, new org.netbeans.lib.awtextra.AbsoluteConstraints(140, 230, 140, 20));

        rentalDuration.setForeground(new java.awt.Color(255, 255, 255));
        rentalDuration.setText("########");
        jPanel3.add(rentalDuration, new org.netbeans.lib.awtextra.AbsoluteConstraints(140, 260, 100, 20));

        rentalDailyRate.setForeground(new java.awt.Color(255, 255, 255));
        rentalDailyRate.setText("########");
        jPanel3.add(rentalDailyRate, new org.netbeans.lib.awtextra.AbsoluteConstraints(140, 330, 140, 20));

        jPanel1.add(jPanel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(340, 90, 300, 440));

        btnViewLicense.setText("View License");
        btnViewLicense.addActionListener(this::btnViewLicenseActionPerformed);
        jPanel1.add(btnViewLicense, new org.netbeans.lib.awtextra.AbsoluteConstraints(220, 328, 110, 35));

        jLabel4.setIcon(new javax.swing.ImageIcon(getClass().getResource("/CrimsonBg.png"))); // NOI18N
        jLabel4.setText("jLabel4");
        jPanel1.add(jLabel4, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 650, 580));

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, 650, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, 576, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnConfirmBookingActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnConfirmBookingActionPerformed
      if (booking == null) return;
    int choice = JOptionPane.showConfirmDialog(this,
            "Confirm booking " + booking.getId() + "?", "Confirm Booking",
            JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
    if (choice != JOptionPane.YES_OPTION) return;
    try {
        String problem = new BookingDAO().confirm(booking.getDbId(), staffId());
        if (problem != null) {
            JOptionPane.showMessageDialog(this, problem, "Cannot confirm",
                    JOptionPane.WARNING_MESSAGE);
            if (BookingDAO.ALREADY_PROCESSED.equals(problem)) dispose();  // dashboard resyncs
            return;
        }
        processed = true;
        JOptionPane.showMessageDialog(this, "Booking " + booking.getId() + " confirmed.",
                "Done", JOptionPane.INFORMATION_MESSAGE);
        dispose();
    } catch (java.sql.SQLException ex) {
        JOptionPane.showMessageDialog(this,
                "Could not save to the database:\n" + ex.getMessage()
                + "\nThe booking is still in the queue.",
                "Database error", JOptionPane.ERROR_MESSAGE);
    }
    }//GEN-LAST:event_btnConfirmBookingActionPerformed

    private void btnRejectBookingActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRejectBookingActionPerformed
        if (booking == null) return;
    String reason = JOptionPane.showInputDialog(this,
            "Reason for rejecting this booking:", "Reject Booking",
            JOptionPane.QUESTION_MESSAGE);
    if (reason == null) return;
    reason = reason.trim();
    if (reason.isEmpty() || reason.length() > 255) {
        JOptionPane.showMessageDialog(this,
                "Please enter a reason (up to 255 characters).",
                "Invalid reason", JOptionPane.WARNING_MESSAGE);
        return;
    }
    try {
        boolean ok = new BookingDAO().changeStatus(booking.getDbId(),
                Booking.PENDING, Booking.REJECTED, staffId(), reason);
        if (!ok) {
            JOptionPane.showMessageDialog(this, BookingDAO.ALREADY_PROCESSED,
                    "Cannot reject", JOptionPane.WARNING_MESSAGE);
            dispose();                       // dashboard resyncs
            return;
        }
        processed = true;
        JOptionPane.showMessageDialog(this, "Booking " + booking.getId() + " rejected.",
                "Done", JOptionPane.INFORMATION_MESSAGE);
        dispose();
    } catch (java.sql.SQLException ex) {
        JOptionPane.showMessageDialog(this,
                "Could not save to the database:\n" + ex.getMessage()
                + "\nThe booking is still in the queue.",
                "Database error", JOptionPane.ERROR_MESSAGE);
    }
    }//GEN-LAST:event_btnRejectBookingActionPerformed

    private void btnViewLicenseActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnViewLicenseActionPerformed
        showLicense();        
    }//GEN-LAST:event_btnViewLicenseActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the dialog */
        java.awt.EventQueue.invokeLater(new Runnable() {
            @Override
            public void run() {
                BookingDetailsDialog dialog = new BookingDetailsDialog(new javax.swing.JFrame(), true);
                dialog.addWindowListener(new java.awt.event.WindowAdapter() {
                    @Override
                    public void windowClosing(java.awt.event.WindowEvent e) {
                        System.exit(0);
                    }
                });
                dialog.setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnCancel;
    private javax.swing.JButton btnConfirmBooking;
    private javax.swing.JButton btnRejectBooking;
    private javax.swing.JButton btnViewLicense;
    private javax.swing.JLabel carPickupDate;
    private javax.swing.JLabel carReturnDate;
    private javax.swing.JLabel csAddress;
    private javax.swing.JLabel csBookingId;
    private javax.swing.JLabel csDateTime;
    private javax.swing.JLabel csEmail;
    private javax.swing.JLabel csLicenseNo;
    private javax.swing.JLabel csName;
    private javax.swing.JLabel csPhoneNumber1;
    private javax.swing.JLabel csPhoneNumber10;
    private javax.swing.JLabel csPhoneNumber12;
    private javax.swing.JLabel csPhoneNumber13;
    private javax.swing.JLabel csPhoneNumber14;
    private javax.swing.JLabel csPhoneNumber15;
    private javax.swing.JLabel csPhoneNumber16;
    private javax.swing.JLabel csPhoneNumber17;
    private javax.swing.JLabel csPhoneNumber18;
    private javax.swing.JLabel csPhoneNumber19;
    private javax.swing.JLabel csPhoneNumber2;
    private javax.swing.JLabel csPhoneNumber20;
    private javax.swing.JLabel csPhoneNumber6;
    private javax.swing.JLabel csPhoneNumber8;
    private javax.swing.JLabel csSelectedCar;
    private javax.swing.JLabel csStatus;
    private javax.swing.JLabel csWaiting;
    private javax.swing.JLabel customerPicture;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JPanel jPanel6;
    private javax.swing.JPanel jPanel7;
    private javax.swing.JPanel jPanel8;
    private javax.swing.JPanel jPanel9;
    private javax.swing.JLabel lblVip;
    private javax.swing.JLabel rentalCarModel;
    private javax.swing.JLabel rentalCarRate;
    private javax.swing.JLabel rentalCarType;
    private javax.swing.JLabel rentalDailyRate;
    private javax.swing.JLabel rentalDuration;
    private javax.swing.JLabel rentalPlateNumber;
    private javax.swing.JLabel rentalTotalBill;
    // End of variables declaration//GEN-END:variables
}
