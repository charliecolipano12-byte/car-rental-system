/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package carrentsystem;
import java.awt.Font;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.concurrent.TimeUnit;
import javax.swing.ImageIcon;
import javax.swing.JOptionPane;
import javax.swing.SwingWorker;
import javax.swing.Timer;
import javax.swing.table.DefaultTableModel;

/**
 *
 * @author New User
 */
public class Dashboard extends javax.swing.JFrame {
    private Date pickupDate = null;
private Date returnDate = null;
    
   private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(Dashboard.class.getName());
   private double selectedVehiclePrice = 0.0;  
    private BookingService.Car selectedCar;      // the car row picked from the database
    private boolean vehicleReady = false;        // true only if the last pick can be booked
    private static final DateTimeFormatter DAY = DateTimeFormatter.ofPattern("MMM d, yyyy");
    private DefaultTableModel model;
    private List<BookingService.MyBooking> rows = new ArrayList<>();
    private ProfilePage profile;
    private javax.swing.JLabel lblBookingHint; 
    
   

    private void myBookingsModel(){
        model = (DefaultTableModel) tblBookings.getModel();
    tblBookings.getTableHeader().setFont(new Font("Dialog", Font.BOLD, 14));
    tblBookings.getSelectionModel().addListSelectionListener(e -> updateButton());
    tblBookings.addMouseListener(new java.awt.event.MouseAdapter() {
        @Override public void mouseClicked(java.awt.event.MouseEvent e) {
            if (e.getClickCount() == 2) showRejectReason();
        }
    });
    // Queue positions change as staff work through the queue: refresh while visible.
    Timer t = new Timer(10_000, e -> { if (isShowing()) reloadMyBookings(); });
    t.setRepeats(true);
    t.start();
    }
    
    private void dbError(Exception ex) {
    logger.log(java.util.logging.Level.SEVERE, "Database problem", ex);
    JOptionPane.showMessageDialog(this,
            "We couldn't reach the server right now.\nPlease try again in a moment.",
            "Connection problem", JOptionPane.ERROR_MESSAGE);
}
    
    
        private void showRejectReason() {
        int r = tblBookings.getSelectedRow();
        if (r < 0 || r >= rows.size() || !"Rejected".equals(rows.get(r).status)) return;
        BookingService.MyBooking b = rows.get(r);
        try {
            String reason = BookingService.rejectReason(BookingData.currentCustomerId, b.id);
            JOptionPane.showMessageDialog(this,
                    reason == null || reason.isBlank() ? "No reason was given." : reason,
                    "Why " + b.ref + " was rejected", JOptionPane.INFORMATION_MESSAGE);
        } catch (SQLException ex) {
            dbError(ex);
        }
    }
    
    private void reloadMyBookings() {
    if (!BookingData.isLoggedIn()) { model.setRowCount(0); rows = new ArrayList<>(); return; }
    final int customerId = BookingData.currentCustomerId;
    new SwingWorker<List<BookingService.MyBooking>, Void>() {
        @Override protected List<BookingService.MyBooking> doInBackground() throws SQLException {
            return BookingService.listForCustomer(customerId);
        }
        @Override protected void done() {
            try {
                show(get());
            } catch (Exception ex) {
               logger.log(java.util.logging.Level.SEVERE, "Could not load bookings", ex);
lblInfo.setText("We couldn't load your bookings right now. Please try Refresh in a moment.");
            }
        }
    }.execute();
}
    private void show(List<BookingService.MyBooking> list) {
    int keepId = selectedId();
    rows = list;
    model.setRowCount(0);
    int reselect = -1;
    for (int i = 0; i < list.size(); i++) {
        BookingService.MyBooking b = list.get(i);
        model.addRow(new Object[] {
            b.ref, b.vehicle, b.pickup.format(DAY), b.ret.format(DAY),
            String.format("\u20B1%,.2f", b.total), b.status,
            b.position > 0 ? "#" + b.position : "-" });
        if (b.id == keepId) reselect = i;
    }
    if (reselect >= 0) tblBookings.setRowSelectionInterval(reselect, reselect);
    lblInfo.setText(list.isEmpty()
            ? "You have no bookings yet."
            : "Queue position counts Pending bookings ahead of yours: VIP customers first, then by arrival time.");
    updateButton();
}
    private int selectedId() {
    int r = tblBookings.getSelectedRow();
    return (r >= 0 && r < rows.size()) ? rows.get(r).id : -1;
}

private void updateButton() {
    int r = tblBookings.getSelectedRow();
    btnCancelAction.setEnabled(r >= 0 && r < rows.size() && rows.get(r).cancellable);
}

private void cancelSelected() {
    int r = tblBookings.getSelectedRow();
    if (r < 0 || r >= rows.size()) return;
    BookingService.MyBooking b = rows.get(r);
    int ok = JOptionPane.showConfirmDialog(this,
            "Cancel booking " + b.ref + " (" + b.vehicle + ")?", "Cancel booking",
            JOptionPane.YES_NO_OPTION);
    if (ok != JOptionPane.YES_OPTION) return;
    try {
        if (BookingService.cancel(BookingData.currentCustomerId, b.id)) {
            JOptionPane.showMessageDialog(this, "Booking " + b.ref + " was cancelled.");
        } else {
            JOptionPane.showMessageDialog(this,
                    "This booking can no longer be cancelled. The staff may have already handled it.",
                    "Cannot cancel", JOptionPane.WARNING_MESSAGE);
        }
    } catch (SQLException ex) {
        dbError(ex);
    }
    reloadMyBookings();
}
    /**
     * Called by every vehicle card. The price, the car id and its availability come from the
     * database (cars table), not from numbers typed into this class, so a rate or status
     * changed in the staff Fleet tab shows up here. The last parameter is ignored.
     */
    public void updateAppointmentDetails(String carName, javax.swing.ImageIcon carImage, String capacity, String stars, double ignoredPrice) {
        vehicleReady = false;
        BookingService.Car car;
        try {
            car = BookingService.findCar(carName);
        } catch (java.sql.SQLException ex) {
           dbError(ex);
            return;
        }
        if (car == null) {
            JOptionPane.showMessageDialog(this, carName + " is no longer in our fleet.",
                    "Vehicle unavailable", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String blocked = car.blockedReason();
        if (blocked != null) {
            JOptionPane.showMessageDialog(this, blocked, "Vehicle unavailable", JOptionPane.WARNING_MESSAGE);
            return;
        }

        this.selectedCar = car;
        this.selectedVehiclePrice = car.dailyRate;

        lblVehicleNameDisplay.setText(car.model);
        lblVehicleImageDisplay.setIcon(carImage);
        lblVehicleCapacityDisplay.setText(capacity.trim());
        lblVehicleStarsDisplay.setText(stars.trim());
        lblVehiclePriceDisplay.setText(String.format("\u20B1%,.2f", car.dailyRate));

        resetDateSelection();       // the old total belonged to the previous car's rate
        vehicleReady = true;
    }

    /** Goes to the booking form, but only if the card the customer clicked can be booked. */
    private void openBookingTab() {
        if (vehicleReady) dbtab.setSelectedIndex(1);
    }

    private void resetDateSelection() {
        pickupDate = null;
        returnDate = null;
        lblRentalDate.setText("--");
        lblReturnDate.setText("--");
        lblDuration.setText("0 Days");
        lblTotalAmount.setText("\u20B10.00");
        refreshBookingHint();
    }

   

    /** The price on each vehicle card is read from the cars table, so staff rate changes show up. */
    private void refreshCardPrices() {
            MoreCars.refresh(vehicleTab, name -> {
            updateAppointmentDetails(name, null, "See staff", "-", 0);
            openBookingTab();
        });
        
        java.util.Map<String, BookingService.Car> cars;
        try {
            cars = BookingService.allCarsByModel();
        } catch (java.sql.SQLException ex) {
            return;   // keep whatever the cards show; the booking form re-checks the database anyway
        }
        setCardPrice(jLabel130, cars.get("ford everest"));
        setCardPrice(jLabel131, cars.get("toyota wigo"));
        setCardPrice(jLabel132, cars.get("mitsubishi mirage"));
        setCardPrice(jLabel119, cars.get("suzuki wagon"));
        setCardPrice(jLabel120, cars.get("toyota alphard"));
        setCardPrice(jLabel118, cars.get("toyota hiace"));
        setCardPrice(jLabel121, cars.get("hilux travo"));
        setCardPrice(jLabel123, cars.get("ford ranger"));
        setCardPrice(jLabel122, cars.get("toyota hilux"));
    }

    private void setCardPrice(javax.swing.JLabel label, BookingService.Car car) {
        if (car == null) label.setText("Unavailable");
        else if (car.blockedReason() != null) label.setText(car.dailyRate <= 0 ? "Price on request" : "Unavailable");
        else label.setText(String.format("\u20B1%,.0f / day", car.dailyRate));
    }

    private javax.swing.JButton sidebarButton(String text) {
        javax.swing.JButton b = new javax.swing.JButton(text);
        b.setBackground(new java.awt.Color(0, 70, 110));
        b.setFont(new java.awt.Font("Tahoma", 1, 18));
        b.setForeground(java.awt.Color.WHITE);
        b.setBorder(javax.swing.BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.RAISED));
        b.setFocusPainted(false);
        return b;
    }

   public void updatePaymentDisplay(int days, double rentalRate, double insRate, double deliveryFee) {
  

}


private void setupCalendarDateSelection() {

  Date today = new Date();
    bookingCalendar.setMinSelectableDate(today);

    bookingCalendar.getDayChooser().addPropertyChangeListener("day", new PropertyChangeListener() {
        @Override
        public void propertyChange(PropertyChangeEvent evt) {
            Date selectedDate = bookingCalendar.getDate();
            if (selectedDate == null) return;

           
            if (pickupDate == null || (pickupDate != null && returnDate != null)) {
                pickupDate = selectedDate;
                returnDate = null; 
                
                lblRentalDate.setText(formatDate(pickupDate));
                lblReturnDate.setText("--"); 
                lblDuration.setText("0 Days");
                lblTotalAmount.setText("₱0.00");
                
                updatePaymentDisplay(0, selectedVehiclePrice, 500.0, 200.0);
            } 
           
            else if (returnDate == null) {
                if (selectedDate.before(pickupDate)) {
                    JOptionPane.showMessageDialog(null, 
                        "Return Date cannot be before Rental Date!", 
                        "Invalid Selection", 
                        JOptionPane.WARNING_MESSAGE);
                    return;
                }

                returnDate = selectedDate;
                lblReturnDate.setText(formatDate(returnDate));

                long diffInMillis = returnDate.getTime() - pickupDate.getTime();
                long totalDays = TimeUnit.DAYS.convert(diffInMillis, TimeUnit.MILLISECONDS) + 1;

                lblDuration.setText(totalDays + (totalDays == 1 ? " Day" : " Days"));

                double totalCost = totalDays * selectedVehiclePrice;
                lblTotalAmount.setText(String.format("₱%,.2f", totalCost));

                updatePaymentDisplay((int) totalDays, selectedVehiclePrice, 500.0, 200.0);
                refreshBookingHint();
            }
        }
    });
    
    
}

// Helper method to format Date objects (e.g., "Sept 20")
private String formatDate(Date date) {
    SimpleDateFormat sdf = new SimpleDateFormat("MMM dd");
    return sdf.format(date);
}

    private void clearTransaction(){
    pickupDate = null;
    returnDate = null;

    // 2. Reset all 4 display labels
    lblRentalDate.setText("--");
    lblReturnDate.setText("--"); // Added missing return date reset
    lblDuration.setText("0 Days");
    lblTotalAmount.setText("₱0.00");

    // 3. Reset total calculation back to 0 days
    updatePaymentDisplay(0, selectedVehiclePrice, 500.0, 200.0);
    refreshBookingHint();
    }
    
    private void styleBookingForm() {
    // Buttons on the red background
    BookingsStyle.styleSolidOnDark(jButton1);   // PROCEED
    BookingsStyle.styleGhostOnDark(jButton2);   // CLEAR
    BookingsStyle.styleGhostOnDark(jButton3);   // BACK

    BookingFormStyle.styleVehiclePhoto(lblVehicleImageDisplay);
    BookingFormStyle.styleValue(lblRentalDate);
    BookingFormStyle.styleValue(lblReturnDate);
    BookingFormStyle.styleValue(lblDuration);
    BookingFormStyle.styleTotal(lblTotalAmount);

    // Calendar, moved down a little to make room for the hint
    BookingFormStyle.styleCalendar(bookingCalendar);
    BookingFormStyle.place(jPanel10, bookingCalendar, 80, 484, 1000, 220);
    lblBookingHint = BookingFormStyle.addHint(jPanel10, 80, 456, 1000, 24);
    refreshBookingHint();
}

/** PROCEED works only with two dates; the hint says what to do next. */
private void refreshBookingHint() {
    if (lblBookingHint == null) return;
    boolean ready = pickupDate != null && returnDate != null;
    jButton1.setEnabled(ready);
    lblBookingHint.setText(
        pickupDate == null ? "Click a day on the calendar to set your pickup date."
        : returnDate == null ? "Now click your return date."
        : "All set. Press PROCEED to send your booking.");
}
        
        //Constructor
     public Dashboard() {
        initComponents();
        setIconImage(new javax.swing.ImageIcon(getClass().getResource("/img/logo gamay.png")).getImage());
        setupCalendarDateSelection();
        setLocationRelativeTo(null);
        vehicleTab.setUI(new MinimalTabbedPaneUI());
        vehicleTab.setBackground(java.awt.Color.WHITE);
        vehicleTab.setFont(new java.awt.Font("Arial", java.awt.Font.BOLD, 15));
        refreshCardPrices();
        myBookingsModel();
        styleBookingForm();
        BookingsStyle.apply(MyBookings, tblBookings, btnRefreshAction, btnCancelAction, lblTitle, lblInfo);
        BookingsStyle.styleSidebar(btnRentCar, btnMyBookings);
        BookingsStyle.setActive(btnRentCar, btnMyBookings);
        
                // keep the sidebar highlight in step with the page that is showing
        dbtab.addChangeListener(e -> {
            int i = dbtab.getSelectedIndex();
            btnRentCar.putClientProperty("active", i == 0 || i == 1);   // Rent a Car + booking form
            btnMyBookings.putClientProperty("active", i == 2);          // My Bookings
            btnRentCar.repaint();
            btnMyBookings.repaint();
        });

                profile = new ProfilePage(this,
                lblAvatar, lblSidebarAvatar, jLabel31,
                lblProfileName, lblAvatarUsername, lblVipStatus, lblCompleteRentals,
                lblProfileUsername, lblProfileFullname, lblProfileLicense, lblMembersince,
                jTextField2, jTextField3, jTextField4, jTextField5, jTextField1,
                jButton5, jButton6, jButton4);
        ProfileStyle.apply(customerProfile,jLabel1,
                lblAvatar, lblProfileName, lblAvatarUsername, lblVipStatus, lblCompleteRentals,
                btnChangeProfilePhoto, btnRemoveProfilePhoto,
                lblProfileUsername, lblProfileFullname, lblProfileLicense, lblMembersince,
                jTextField2, jTextField3, jTextField4, jTextField5, jTextField1,
                jButton5, jButton6, jButton4);
        profile.load();
    }
     
     
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jLabel6 = new javax.swing.JLabel();
        jLabel9 = new javax.swing.JLabel();
        sidePanel = new javax.swing.JPanel();
        jLabel31 = new javax.swing.JLabel();
        jPanel2 = new javax.swing.JPanel();
        lblSidebarAvatar = new javax.swing.JLabel();
        btnMyBookings = new javax.swing.JButton();
        btnRentCar = new javax.swing.JButton();
        btnlogout = new javax.swing.JButton();
        jLabel74 = new javax.swing.JLabel();
        jLabel75 = new javax.swing.JLabel();
        jLabel79 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jLabel81 = new javax.swing.JLabel();
        jLabel78 = new javax.swing.JLabel();
        mainPanel = new javax.swing.JPanel();
        dbtab = new javax.swing.JTabbedPane();
        RENTAL = new javax.swing.JPanel();
        vehicleTab = new javax.swing.JTabbedPane();
        suvCatPanel = new javax.swing.JPanel();
        jPanel18 = new javax.swing.JPanel();
        jLabel56 = new javax.swing.JLabel();
        jLabel57 = new javax.swing.JLabel();
        jLabel58 = new javax.swing.JLabel();
        jLabel59 = new javax.swing.JLabel();
        btnever2 = new javax.swing.JButton();
        jLabel130 = new javax.swing.JLabel();
        jLabel148 = new javax.swing.JLabel();
        lblEverestPhoto1 = new javax.swing.JLabel();
        jPanel19 = new javax.swing.JPanel();
        jLabel60 = new javax.swing.JLabel();
        jLabel61 = new javax.swing.JLabel();
        jLabel62 = new javax.swing.JLabel();
        jLabel63 = new javax.swing.JLabel();
        jLabel64 = new javax.swing.JLabel();
        jLabel65 = new javax.swing.JLabel();
        jLabel142 = new javax.swing.JLabel();
        btnwigo2 = new javax.swing.JButton();
        jLabel131 = new javax.swing.JLabel();
        lblWigoPhoto1 = new javax.swing.JLabel();
        jPanel20 = new javax.swing.JPanel();
        jLabel66 = new javax.swing.JLabel();
        jLabel68 = new javax.swing.JLabel();
        jLabel69 = new javax.swing.JLabel();
        jLabel143 = new javax.swing.JLabel();
        btnmirage2 = new javax.swing.JButton();
        jLabel132 = new javax.swing.JLabel();
        lblMiragePhoto1 = new javax.swing.JLabel();
        vanCatPanel = new javax.swing.JPanel();
        jPanel7 = new javax.swing.JPanel();
        jLabel13 = new javax.swing.JLabel();
        jLabel14 = new javax.swing.JLabel();
        jLabel15 = new javax.swing.JLabel();
        jLabel22 = new javax.swing.JLabel();
        jLabel21 = new javax.swing.JLabel();
        jLabel18 = new javax.swing.JLabel();
        jLabel119 = new javax.swing.JLabel();
        btnwagon = new javax.swing.JButton();
        jLabel139 = new javax.swing.JLabel();
        lblWagonPhoto1 = new javax.swing.JLabel();
        jPanel11 = new javax.swing.JPanel();
        jLabel5 = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();
        jLabel12 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        jLabel23 = new javax.swing.JLabel();
        jLabel24 = new javax.swing.JLabel();
        jLabel134 = new javax.swing.JLabel();
        btnalphard = new javax.swing.JButton();
        jLabel120 = new javax.swing.JLabel();
        lblAlphardPhoto1 = new javax.swing.JLabel();
        jPanel12 = new javax.swing.JPanel();
        jLabel20 = new javax.swing.JLabel();
        jLabel19 = new javax.swing.JLabel();
        jLabel32 = new javax.swing.JLabel();
        jLabel33 = new javax.swing.JLabel();
        jLabel135 = new javax.swing.JLabel();
        jLabel118 = new javax.swing.JLabel();
        btnhice = new javax.swing.JButton();
        lblHicePhoto1 = new javax.swing.JLabel();
        jLabel136 = new javax.swing.JLabel();
        hiluxCatPanel = new javax.swing.JPanel();
        jPanel15 = new javax.swing.JPanel();
        jLabel48 = new javax.swing.JLabel();
        jLabel50 = new javax.swing.JLabel();
        jLabel51 = new javax.swing.JLabel();
        btntravo = new javax.swing.JButton();
        jLabel121 = new javax.swing.JLabel();
        jLabel145 = new javax.swing.JLabel();
        lblTravoPhoto1 = new javax.swing.JLabel();
        jPanel16 = new javax.swing.JPanel();
        jLabel52 = new javax.swing.JLabel();
        jLabel53 = new javax.swing.JLabel();
        jLabel55 = new javax.swing.JLabel();
        jLabel71 = new javax.swing.JLabel();
        jLabel72 = new javax.swing.JLabel();
        jLabel73 = new javax.swing.JLabel();
        jLabel129 = new javax.swing.JLabel();
        btnranger = new javax.swing.JButton();
        jLabel123 = new javax.swing.JLabel();
        lblRangerPhoto1 = new javax.swing.JLabel();
        jPanel21 = new javax.swing.JPanel();
        lblHiluxPhoto1 = new javax.swing.JLabel();
        jLabel76 = new javax.swing.JLabel();
        jLabel77 = new javax.swing.JLabel();
        jLabel82 = new javax.swing.JLabel();
        jLabel83 = new javax.swing.JLabel();
        jLabel138 = new javax.swing.JLabel();
        btnhilux = new javax.swing.JButton();
        jLabel122 = new javax.swing.JLabel();
        jPanel23 = new javax.swing.JPanel();
        jLabel28 = new javax.swing.JLabel();
        jPanel25 = new javax.swing.JPanel();
        jLabel11 = new javax.swing.JLabel();
        TRANSACTION = new javax.swing.JPanel();
        jPanel10 = new javax.swing.JPanel();
        jLabel113 = new javax.swing.JLabel();
        lblVehicleNameDisplay = new javax.swing.JLabel();
        jLabel16 = new javax.swing.JLabel();
        jLabel17 = new javax.swing.JLabel();
        jLabel25 = new javax.swing.JLabel();
        lblVehiclePriceDisplay = new javax.swing.JLabel();
        lblVehicleCapacityDisplay = new javax.swing.JLabel();
        lblVehicleStarsDisplay = new javax.swing.JLabel();
        jButton1 = new javax.swing.JButton();
        bookingCalendar = new com.toedter.calendar.JCalendar();
        jButton2 = new javax.swing.JButton();
        jPanel13 = new UIStyleHelper.RoundedPanel(30);
        jLabel26 = new javax.swing.JLabel();
        jLabel49 = new javax.swing.JLabel();
        lblRentalDate = new javax.swing.JLabel();
        lblReturnDate = new javax.swing.JLabel();
        jPanel22 = new javax.swing.JPanel();
        jLabel45 = new javax.swing.JLabel();
        jLabel27 = new javax.swing.JLabel();
        comboboxReturn = new javax.swing.JComboBox<>();
        comboboxPick = new javax.swing.JComboBox<>();
        jPanel26 = new javax.swing.JPanel();
        jLabel39 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        lblTotalAmount = new javax.swing.JLabel();
        lblDuration = new javax.swing.JLabel();
        jPanel24 = new javax.swing.JPanel();
        lblVehicleImageDisplay = new javax.swing.JLabel();
        jLabel30 = new javax.swing.JLabel();
        jButton3 = new javax.swing.JButton();
        jLabel29 = new javax.swing.JLabel();
        MyBookings = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblBookings = new javax.swing.JTable();
        lblTitle = new javax.swing.JLabel();
        btnRefreshAction = new javax.swing.JButton();
        btnCancelAction = new javax.swing.JButton();
        lblInfo = new javax.swing.JLabel();
        lblSubtitle = new javax.swing.JLabel();
        customerProfile = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jLabel34 = new javax.swing.JLabel();
        jLabel35 = new javax.swing.JLabel();
        avatarPanel = new javax.swing.JPanel();
        jPanel5 = new javax.swing.JPanel();
        lblAvatar = new javax.swing.JLabel();
        lblProfileName = new javax.swing.JLabel();
        lblAvatarUsername = new javax.swing.JLabel();
        lblVipStatus = new javax.swing.JLabel();
        lblCompleteRentals = new javax.swing.JLabel();
        btnChangeProfilePhoto = new javax.swing.JButton();
        btnRemoveProfilePhoto = new javax.swing.JButton();
        lblProfileUsername1 = new javax.swing.JLabel();
        lblProfileUsername2 = new javax.swing.JLabel();
        accountDetailsPanel = new javax.swing.JPanel();
        jLabel36 = new javax.swing.JLabel();
        jLabel37 = new javax.swing.JLabel();
        jLabel38 = new javax.swing.JLabel();
        jSeparator1 = new javax.swing.JSeparator();
        jLabel40 = new javax.swing.JLabel();
        lblMembersince = new javax.swing.JLabel();
        jLabel42 = new javax.swing.JLabel();
        jLabel43 = new javax.swing.JLabel();
        jSeparator2 = new javax.swing.JSeparator();
        jSeparator3 = new javax.swing.JSeparator();
        jSeparator4 = new javax.swing.JSeparator();
        lblProfileUsername = new javax.swing.JLabel();
        lblProfileFullname = new javax.swing.JLabel();
        lblProfileLicense = new javax.swing.JLabel();
        jLabel41 = new javax.swing.JLabel();
        jLabel44 = new javax.swing.JLabel();
        jLabel46 = new javax.swing.JLabel();
        jLabel47 = new javax.swing.JLabel();
        jLabel54 = new javax.swing.JLabel();
        jLabel67 = new javax.swing.JLabel();
        jLabel70 = new javax.swing.JLabel();
        jTextField1 = new javax.swing.JTextField();
        jTextField2 = new javax.swing.JTextField();
        jTextField3 = new javax.swing.JTextField();
        jTextField4 = new javax.swing.JTextField();
        jTextField5 = new javax.swing.JTextField();
        jButton4 = new javax.swing.JButton();
        jButton5 = new javax.swing.JButton();
        jButton6 = new javax.swing.JButton();

        jLabel6.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/bg20.jpg"))); // NOI18N

        jLabel9.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/bg20.jpg"))); // NOI18N

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Car Rental & Repair Services");

        sidePanel.setBackground(new java.awt.Color(0, 0, 0));
        sidePanel.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel31.setFont(new java.awt.Font("Gadugi", 1, 18)); // NOI18N
        jLabel31.setForeground(new java.awt.Color(255, 255, 255));
        jLabel31.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        sidePanel.add(jLabel31, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 190, 140, 30));

        jPanel2.setOpaque(false);
        jPanel2.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jPanel2MouseClicked(evt);
            }
        });
        jPanel2.setLayout(new javax.swing.BoxLayout(jPanel2, javax.swing.BoxLayout.LINE_AXIS));
        jPanel2.add(lblSidebarAvatar);

        sidePanel.add(jPanel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(70, 20, 180, 170));

        btnMyBookings.setFont(new java.awt.Font("Gadugi", 1, 24)); // NOI18N
        btnMyBookings.setText("My Bookings");
        btnMyBookings.addActionListener(this::btnMyBookingsActionPerformed);
        sidePanel.add(btnMyBookings, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 310, 220, 50));

        btnRentCar.setFont(new java.awt.Font("Gadugi", 1, 24)); // NOI18N
        btnRentCar.setText("Rent a Car");
        btnRentCar.addActionListener(this::btnRentCarActionPerformed);
        sidePanel.add(btnRentCar, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 250, 220, 50));

        btnlogout.setBackground(new java.awt.Color(102, 0, 0));
        btnlogout.setFont(new java.awt.Font("Tahoma", 1, 18)); // NOI18N
        btnlogout.setForeground(new java.awt.Color(255, 255, 255));
        btnlogout.setText("LOG OUT");
        btnlogout.setBorder(javax.swing.BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.RAISED));
        btnlogout.addActionListener(this::btnlogoutActionPerformed);
        sidePanel.add(btnlogout, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 670, 260, 60));
        sidePanel.add(jLabel74, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 460, -1, -1));

        jLabel75.setBackground(new java.awt.Color(255, 255, 255));
        jLabel75.setFont(new java.awt.Font("Segoe UI", 1, 28)); // NOI18N
        jLabel75.setForeground(new java.awt.Color(255, 255, 255));
        jLabel75.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel75.setText("& REPAIR SERVICES");
        sidePanel.add(jLabel75, new org.netbeans.lib.awtextra.AbsoluteConstraints(-1, 590, 290, 43));

        jLabel79.setBackground(new java.awt.Color(255, 255, 255));
        jLabel79.setFont(new java.awt.Font("Segoe UI", 1, 28)); // NOI18N
        jLabel79.setForeground(new java.awt.Color(255, 255, 255));
        jLabel79.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel79.setText("  CAR RENTAL ");
        sidePanel.add(jLabel79, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 550, 290, 43));

        jLabel2.setText("jLabel2");
        sidePanel.add(jLabel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(-70, 70, -1, 940));

        jLabel81.setBackground(new java.awt.Color(255, 255, 255));
        jLabel81.setFont(new java.awt.Font("Dialog", 1, 36)); // NOI18N
        jLabel81.setForeground(new java.awt.Color(255, 255, 255));
        jLabel81.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/logo (1) (2) (1).png"))); // NOI18N
        sidePanel.add(jLabel81, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 380, 180, 170));

        jLabel78.setBackground(new java.awt.Color(255, 255, 255));
        jLabel78.setFont(new java.awt.Font("Dialog", 1, 36)); // NOI18N
        jLabel78.setForeground(new java.awt.Color(255, 255, 255));
        jLabel78.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/7118f278-078b-4c21-a071-1e7eb4c4a498.jpg"))); // NOI18N
        sidePanel.add(jLabel78, new org.netbeans.lib.awtextra.AbsoluteConstraints(-90, -30, 380, 930));

        mainPanel.setBackground(new java.awt.Color(255, 255, 255));
        mainPanel.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        dbtab.setPreferredSize(new java.awt.Dimension(1453, 828));

        RENTAL.setBackground(new java.awt.Color(255, 255, 255));
        RENTAL.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        vehicleTab.setBackground(new java.awt.Color(255, 255, 255));
        vehicleTab.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N

        suvCatPanel.setBackground(new java.awt.Color(255, 255, 255));
        suvCatPanel.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jPanel18.setBackground(new java.awt.Color(255, 255, 255));
        jPanel18.setBorder(javax.swing.BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.LOWERED, java.awt.Color.lightGray, java.awt.Color.lightGray, java.awt.Color.white, java.awt.Color.lightGray));
        jPanel18.setInheritsPopupMenu(true);
        jPanel18.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel56.setFont(new java.awt.Font("Franklin Gothic Medium Cond", 1, 18)); // NOI18N
        jLabel56.setText("SUV");
        jPanel18.add(jLabel56, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 20, -1, 20));

        jLabel57.setFont(new java.awt.Font("Franklin Gothic Medium Cond", 1, 36)); // NOI18N
        jLabel57.setForeground(new java.awt.Color(153, 0, 0));
        jLabel57.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel57.setText("Ford Everest ");
        jPanel18.add(jLabel57, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 178, 310, 46));

        jLabel58.setFont(new java.awt.Font("Franklin Gothic Medium Cond", 1, 18)); // NOI18N
        jLabel58.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel58.setText("4-6 person");
        jPanel18.add(jLabel58, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 226, 310, 22));
        jPanel18.add(jLabel59, new org.netbeans.lib.awtextra.AbsoluteConstraints(230, 10, 250, 40));

        btnever2.setBackground(new java.awt.Color(102, 0, 0));
        btnever2.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        btnever2.setForeground(new java.awt.Color(255, 255, 255));
        btnever2.setText("RENT NOW");
        btnever2.addActionListener(this::btnever2ActionPerformed);
        jPanel18.add(btnever2, new org.netbeans.lib.awtextra.AbsoluteConstraints(65, 284, 180, 48));

        jLabel130.setFont(new java.awt.Font("Tahoma", 1, 18)); // NOI18N
        jLabel130.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel130.setText("₱4,500 / day");
        jPanel18.add(jLabel130, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 250, 310, 24));

        jLabel148.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        jLabel148.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel148.setText("AUTOMATIC");
        jPanel18.add(jLabel148, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 158, 310, 20));

        lblEverestPhoto1.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        lblEverestPhoto1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblEverestPhoto1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/Ford Everest Titanium.png"))); // NOI18N
        jPanel18.add(lblEverestPhoto1, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 36, 310, 120));

        suvCatPanel.add(jPanel18, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 40, 310, 340));

        jPanel19.setBackground(new java.awt.Color(255, 255, 255));
        jPanel19.setBorder(javax.swing.BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.LOWERED, java.awt.Color.lightGray, java.awt.Color.lightGray, java.awt.Color.white, java.awt.Color.lightGray));
        jPanel19.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());
        jPanel19.add(jLabel60, new org.netbeans.lib.awtextra.AbsoluteConstraints(410, 230, 200, 110));

        jLabel61.setFont(new java.awt.Font("Franklin Gothic Medium Cond", 1, 18)); // NOI18N
        jLabel61.setText("VAN");
        jPanel19.add(jLabel61, new org.netbeans.lib.awtextra.AbsoluteConstraints(400, 210, 70, 20));

        jLabel62.setFont(new java.awt.Font("Franklin Gothic Medium Cond", 1, 18)); // NOI18N
        jLabel62.setText("SUV");
        jPanel19.add(jLabel62, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 20, -1, -1));

        jLabel63.setFont(new java.awt.Font("Franklin Gothic Medium Cond", 1, 36)); // NOI18N
        jLabel63.setForeground(new java.awt.Color(153, 0, 0));
        jLabel63.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel63.setText("Toyota wigo");
        jPanel19.add(jLabel63, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 178, 310, 46));

        jLabel64.setFont(new java.awt.Font("Franklin Gothic Medium Cond", 1, 18)); // NOI18N
        jLabel64.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel64.setText("4-6 person");
        jPanel19.add(jLabel64, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 226, 310, 22));
        jPanel19.add(jLabel65, new org.netbeans.lib.awtextra.AbsoluteConstraints(210, 10, 250, 40));

        jLabel142.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        jLabel142.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel142.setText("AUTOMATIC");
        jPanel19.add(jLabel142, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 158, 310, 20));

        btnwigo2.setBackground(new java.awt.Color(102, 0, 0));
        btnwigo2.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        btnwigo2.setForeground(new java.awt.Color(255, 255, 255));
        btnwigo2.setText("RENT NOW");
        btnwigo2.addActionListener(this::btnwigo2ActionPerformed);
        jPanel19.add(btnwigo2, new org.netbeans.lib.awtextra.AbsoluteConstraints(65, 284, 180, 48));

        jLabel131.setFont(new java.awt.Font("Tahoma", 1, 18)); // NOI18N
        jLabel131.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel131.setText("₱3,500 / day");
        jPanel19.add(jLabel131, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 250, 310, 24));

        lblWigoPhoto1.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        lblWigoPhoto1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblWigoPhoto1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/Toyota wigo.png"))); // NOI18N
        jPanel19.add(lblWigoPhoto1, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 36, 310, 120));

        suvCatPanel.add(jPanel19, new org.netbeans.lib.awtextra.AbsoluteConstraints(385, 40, 310, 340));

        jPanel20.setBackground(new java.awt.Color(255, 255, 255));
        jPanel20.setBorder(javax.swing.BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.LOWERED, java.awt.Color.lightGray, java.awt.Color.lightGray, java.awt.Color.white, java.awt.Color.lightGray));
        jPanel20.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel66.setFont(new java.awt.Font("Franklin Gothic Medium Cond", 1, 18)); // NOI18N
        jLabel66.setText("SUV");
        jPanel20.add(jLabel66, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 20, -1, -1));

        jLabel68.setFont(new java.awt.Font("Franklin Gothic Medium Cond", 1, 36)); // NOI18N
        jLabel68.setForeground(new java.awt.Color(153, 0, 0));
        jLabel68.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel68.setText(" Mirage");
        jPanel20.add(jLabel68, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 178, 310, 46));

        jLabel69.setFont(new java.awt.Font("Franklin Gothic Medium Cond", 1, 18)); // NOI18N
        jLabel69.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel69.setText("4-6 person");
        jPanel20.add(jLabel69, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 226, 310, 22));

        jLabel143.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        jLabel143.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel143.setText("AUTOMATIC");
        jPanel20.add(jLabel143, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 158, 310, 20));

        btnmirage2.setBackground(new java.awt.Color(102, 0, 0));
        btnmirage2.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        btnmirage2.setForeground(new java.awt.Color(255, 255, 255));
        btnmirage2.setText("RENT NOW");
        btnmirage2.addActionListener(this::btnmirage2ActionPerformed);
        jPanel20.add(btnmirage2, new org.netbeans.lib.awtextra.AbsoluteConstraints(65, 284, 180, 48));

        jLabel132.setFont(new java.awt.Font("Tahoma", 1, 18)); // NOI18N
        jLabel132.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel132.setText("₱2,500 / day");
        jPanel20.add(jLabel132, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 250, 310, 24));

        lblMiragePhoto1.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        lblMiragePhoto1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblMiragePhoto1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/Mitsubishi Mirage.png"))); // NOI18N
        jPanel20.add(lblMiragePhoto1, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 36, 310, 120));

        suvCatPanel.add(jPanel20, new org.netbeans.lib.awtextra.AbsoluteConstraints(760, 40, 310, 340));

        vehicleTab.addTab("SUV", suvCatPanel);

        vanCatPanel.setBackground(new java.awt.Color(255, 255, 255));
        vanCatPanel.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jPanel7.setBackground(new java.awt.Color(255, 255, 255));
        jPanel7.setBorder(javax.swing.BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.LOWERED, java.awt.Color.lightGray, java.awt.Color.lightGray, java.awt.Color.white, java.awt.Color.lightGray));
        jPanel7.setInheritsPopupMenu(true);
        jPanel7.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());
        jPanel7.add(jLabel13, new org.netbeans.lib.awtextra.AbsoluteConstraints(210, 10, 250, 40));
        jPanel7.add(jLabel14, new org.netbeans.lib.awtextra.AbsoluteConstraints(210, 10, 250, 40));
        jPanel7.add(jLabel15, new org.netbeans.lib.awtextra.AbsoluteConstraints(210, 10, 250, 40));

        jLabel22.setFont(new java.awt.Font("Franklin Gothic Medium Cond", 1, 36)); // NOI18N
        jLabel22.setForeground(new java.awt.Color(153, 0, 0));
        jLabel22.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel22.setText("Suzuki Wagon");
        jPanel7.add(jLabel22, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 178, 310, 46));

        jLabel21.setFont(new java.awt.Font("Franklin Gothic Medium Cond", 1, 18)); // NOI18N
        jLabel21.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel21.setText("4-6 person");
        jPanel7.add(jLabel21, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 226, 310, 22));

        jLabel18.setFont(new java.awt.Font("Franklin Gothic Medium Cond", 1, 18)); // NOI18N
        jLabel18.setText("MINIVAN");
        jPanel7.add(jLabel18, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 20, -1, 20));

        jLabel119.setFont(new java.awt.Font("Tahoma", 1, 18)); // NOI18N
        jLabel119.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel119.setText("₱1,500 / day");
        jPanel7.add(jLabel119, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 250, 310, 24));

        btnwagon.setBackground(new java.awt.Color(102, 0, 0));
        btnwagon.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        btnwagon.setForeground(new java.awt.Color(255, 255, 255));
        btnwagon.setText("RENT NOW");
        btnwagon.addActionListener(this::btnwagonActionPerformed);
        jPanel7.add(btnwagon, new org.netbeans.lib.awtextra.AbsoluteConstraints(65, 284, 180, 48));

        jLabel139.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        jLabel139.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel139.setText("AUTOMATIC");
        jPanel7.add(jLabel139, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 158, 310, 20));

        lblWagonPhoto1.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        lblWagonPhoto1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblWagonPhoto1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/Suzuki Every Wagon.png"))); // NOI18N
        jPanel7.add(lblWagonPhoto1, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 36, 310, 120));

        vanCatPanel.add(jPanel7, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 40, 310, 340));

        jPanel11.setBackground(new java.awt.Color(255, 255, 255));
        jPanel11.setBorder(javax.swing.BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.LOWERED, java.awt.Color.lightGray, java.awt.Color.lightGray, java.awt.Color.white, java.awt.Color.lightGray));
        jPanel11.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());
        jPanel11.add(jLabel5, new org.netbeans.lib.awtextra.AbsoluteConstraints(410, 230, 200, 110));

        jLabel8.setFont(new java.awt.Font("Franklin Gothic Medium Cond", 1, 18)); // NOI18N
        jLabel8.setText("VAN");
        jPanel11.add(jLabel8, new org.netbeans.lib.awtextra.AbsoluteConstraints(400, 210, 70, 20));
        jPanel11.add(jLabel12, new org.netbeans.lib.awtextra.AbsoluteConstraints(210, 10, 250, 40));

        jLabel7.setFont(new java.awt.Font("Franklin Gothic Medium Cond", 1, 18)); // NOI18N
        jLabel7.setText("VAN");
        jPanel11.add(jLabel7, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 20, -1, -1));

        jLabel23.setFont(new java.awt.Font("Franklin Gothic Medium Cond", 1, 36)); // NOI18N
        jLabel23.setForeground(new java.awt.Color(153, 0, 0));
        jLabel23.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel23.setText("Toyota Alphard");
        jPanel11.add(jLabel23, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 178, 310, 46));

        jLabel24.setFont(new java.awt.Font("Franklin Gothic Medium Cond", 1, 18)); // NOI18N
        jLabel24.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel24.setText("6-10 person");
        jPanel11.add(jLabel24, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 226, 310, 22));

        jLabel134.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        jLabel134.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel134.setText("AUTOMATIC");
        jPanel11.add(jLabel134, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 158, 310, 20));

        btnalphard.setBackground(new java.awt.Color(102, 0, 0));
        btnalphard.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        btnalphard.setForeground(new java.awt.Color(255, 255, 255));
        btnalphard.setText("RENT NOW");
        btnalphard.addActionListener(this::btnalphardActionPerformed);
        jPanel11.add(btnalphard, new org.netbeans.lib.awtextra.AbsoluteConstraints(65, 284, 180, 48));

        jLabel120.setFont(new java.awt.Font("Tahoma", 1, 18)); // NOI18N
        jLabel120.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel120.setText("₱5,500 / day");
        jPanel11.add(jLabel120, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 250, 310, 24));

        lblAlphardPhoto1.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        lblAlphardPhoto1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblAlphardPhoto1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/Toyota Alphard.png"))); // NOI18N
        jPanel11.add(lblAlphardPhoto1, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 36, 310, 120));

        vanCatPanel.add(jPanel11, new org.netbeans.lib.awtextra.AbsoluteConstraints(385, 40, 310, 340));

        jPanel12.setBackground(new java.awt.Color(255, 255, 255));
        jPanel12.setBorder(javax.swing.BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.LOWERED, java.awt.Color.lightGray, java.awt.Color.lightGray, java.awt.Color.white, java.awt.Color.lightGray));
        jPanel12.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel20.setFont(new java.awt.Font("Franklin Gothic Medium Cond", 1, 18)); // NOI18N
        jLabel20.setText("VAN");
        jPanel12.add(jLabel20, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 20, -1, -1));
        jPanel12.add(jLabel19, new org.netbeans.lib.awtextra.AbsoluteConstraints(210, 10, 250, 40));

        jLabel32.setFont(new java.awt.Font("Franklin Gothic Medium Cond", 1, 36)); // NOI18N
        jLabel32.setForeground(new java.awt.Color(153, 0, 0));
        jLabel32.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel32.setText("Toyota Hice");
        jPanel12.add(jLabel32, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 178, 310, 46));

        jLabel33.setFont(new java.awt.Font("Franklin Gothic Medium Cond", 1, 18)); // NOI18N
        jLabel33.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel33.setText("6-10 person");
        jPanel12.add(jLabel33, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 226, 310, 22));

        jLabel135.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        jLabel135.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel135.setText("AUTOMATIC");
        jPanel12.add(jLabel135, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 158, 310, 20));

        jLabel118.setFont(new java.awt.Font("Tahoma", 1, 18)); // NOI18N
        jLabel118.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel118.setText("₱4,500 / day");
        jPanel12.add(jLabel118, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 250, 310, 24));

        btnhice.setBackground(new java.awt.Color(102, 0, 0));
        btnhice.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        btnhice.setForeground(new java.awt.Color(255, 255, 255));
        btnhice.setText("RENT NOW");
        btnhice.addActionListener(this::btnhiceActionPerformed);
        jPanel12.add(btnhice, new org.netbeans.lib.awtextra.AbsoluteConstraints(65, 284, 180, 48));

        lblHicePhoto1.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        lblHicePhoto1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblHicePhoto1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/Toyota Hiace Commuter Deluxe.png"))); // NOI18N
        jPanel12.add(lblHicePhoto1, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 36, 310, 120));

        vanCatPanel.add(jPanel12, new org.netbeans.lib.awtextra.AbsoluteConstraints(760, 40, 310, 340));

        jLabel136.setFont(new java.awt.Font("Franklin Gothic Medium Cond", 1, 12)); // NOI18N
        jLabel136.setText("AUTOMATIC");
        vanCatPanel.add(jLabel136, new org.netbeans.lib.awtextra.AbsoluteConstraints(120, 170, -1, 20));

        vehicleTab.addTab("VAN", vanCatPanel);

        hiluxCatPanel.setBackground(new java.awt.Color(255, 255, 255));
        hiluxCatPanel.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jPanel15.setBackground(new java.awt.Color(255, 255, 255));
        jPanel15.setBorder(javax.swing.BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.LOWERED, java.awt.Color.lightGray, java.awt.Color.lightGray, java.awt.Color.white, java.awt.Color.lightGray));
        jPanel15.setInheritsPopupMenu(true);
        jPanel15.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel48.setFont(new java.awt.Font("Franklin Gothic Medium Cond", 1, 18)); // NOI18N
        jLabel48.setText("PICKUP");
        jPanel15.add(jLabel48, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 20, -1, 20));

        jLabel50.setFont(new java.awt.Font("Franklin Gothic Medium Cond", 1, 36)); // NOI18N
        jLabel50.setForeground(new java.awt.Color(153, 0, 0));
        jLabel50.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel50.setText("Hilux Travo");
        jPanel15.add(jLabel50, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 178, 310, 46));

        jLabel51.setFont(new java.awt.Font("Franklin Gothic Medium Cond", 1, 18)); // NOI18N
        jLabel51.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel51.setText("4-6 person");
        jPanel15.add(jLabel51, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 226, 310, 22));

        btntravo.setBackground(new java.awt.Color(102, 0, 0));
        btntravo.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        btntravo.setForeground(new java.awt.Color(255, 255, 255));
        btntravo.setText("RENT NOW");
        btntravo.addActionListener(this::btntravoActionPerformed);
        jPanel15.add(btntravo, new org.netbeans.lib.awtextra.AbsoluteConstraints(65, 284, 180, 48));

        jLabel121.setFont(new java.awt.Font("Tahoma", 1, 18)); // NOI18N
        jLabel121.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel121.setText("₱6,500 / day");
        jPanel15.add(jLabel121, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 250, 310, 24));

        jLabel145.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        jLabel145.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel145.setText("MANUAL");
        jPanel15.add(jLabel145, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 158, 310, 20));

        lblTravoPhoto1.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        lblTravoPhoto1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblTravoPhoto1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/hilux travo pick up truck.png"))); // NOI18N
        jPanel15.add(lblTravoPhoto1, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 36, 310, 120));

        hiluxCatPanel.add(jPanel15, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 40, 310, 340));

        jPanel16.setBackground(new java.awt.Color(255, 255, 255));
        jPanel16.setBorder(javax.swing.BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.LOWERED, java.awt.Color.lightGray, java.awt.Color.lightGray, java.awt.Color.white, java.awt.Color.lightGray));
        jPanel16.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());
        jPanel16.add(jLabel52, new org.netbeans.lib.awtextra.AbsoluteConstraints(410, 230, 200, 110));

        jLabel53.setFont(new java.awt.Font("Franklin Gothic Medium Cond", 1, 18)); // NOI18N
        jLabel53.setText("VAN");
        jPanel16.add(jLabel53, new org.netbeans.lib.awtextra.AbsoluteConstraints(400, 210, 70, 20));

        jLabel55.setFont(new java.awt.Font("Franklin Gothic Medium Cond", 1, 18)); // NOI18N
        jLabel55.setText("PICKUP");
        jPanel16.add(jLabel55, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 20, -1, -1));

        jLabel71.setFont(new java.awt.Font("Franklin Gothic Medium Cond", 1, 36)); // NOI18N
        jLabel71.setForeground(new java.awt.Color(153, 0, 0));
        jLabel71.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel71.setText("Ford Ranger");
        jPanel16.add(jLabel71, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 178, 310, 46));

        jLabel72.setFont(new java.awt.Font("Franklin Gothic Medium Cond", 1, 18)); // NOI18N
        jLabel72.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel72.setText("4-6 person");
        jPanel16.add(jLabel72, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 226, 310, 22));
        jPanel16.add(jLabel73, new org.netbeans.lib.awtextra.AbsoluteConstraints(210, 10, 250, 40));

        jLabel129.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        jLabel129.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel129.setText("AUTOMATIC");
        jPanel16.add(jLabel129, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 158, 310, 20));

        btnranger.setBackground(new java.awt.Color(102, 0, 0));
        btnranger.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        btnranger.setForeground(new java.awt.Color(255, 255, 255));
        btnranger.setText("RENT NOW");
        btnranger.addActionListener(this::btnrangerActionPerformed);
        jPanel16.add(btnranger, new org.netbeans.lib.awtextra.AbsoluteConstraints(65, 284, 180, 48));

        jLabel123.setFont(new java.awt.Font("Tahoma", 1, 18)); // NOI18N
        jLabel123.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel123.setText("₱3,500 / day");
        jPanel16.add(jLabel123, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 250, 310, 24));

        lblRangerPhoto1.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        lblRangerPhoto1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblRangerPhoto1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/fors.png"))); // NOI18N
        jPanel16.add(lblRangerPhoto1, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 36, 310, 120));

        hiluxCatPanel.add(jPanel16, new org.netbeans.lib.awtextra.AbsoluteConstraints(385, 40, 310, 340));

        jPanel21.setBackground(new java.awt.Color(255, 255, 255));
        jPanel21.setBorder(javax.swing.BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.LOWERED, java.awt.Color.lightGray, java.awt.Color.lightGray, java.awt.Color.white, java.awt.Color.lightGray));
        jPanel21.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        lblHiluxPhoto1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblHiluxPhoto1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/hilux.png"))); // NOI18N
        jPanel21.add(lblHiluxPhoto1, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 36, 310, 120));

        jLabel76.setFont(new java.awt.Font("Franklin Gothic Medium Cond", 1, 18)); // NOI18N
        jLabel76.setText("PICKUP");
        jPanel21.add(jLabel76, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 20, -1, -1));
        jPanel21.add(jLabel77, new org.netbeans.lib.awtextra.AbsoluteConstraints(210, 10, 250, 40));

        jLabel82.setFont(new java.awt.Font("Franklin Gothic Medium Cond", 1, 36)); // NOI18N
        jLabel82.setForeground(new java.awt.Color(153, 0, 0));
        jLabel82.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel82.setText("Toyota Hilux");
        jPanel21.add(jLabel82, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 178, 310, 46));

        jLabel83.setFont(new java.awt.Font("Franklin Gothic Medium Cond", 1, 18)); // NOI18N
        jLabel83.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel83.setText("4-6 person");
        jPanel21.add(jLabel83, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 226, 310, 22));

        jLabel138.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        jLabel138.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel138.setText("MANUAL");
        jPanel21.add(jLabel138, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 158, 310, 20));

        btnhilux.setBackground(new java.awt.Color(102, 0, 0));
        btnhilux.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        btnhilux.setForeground(new java.awt.Color(255, 255, 255));
        btnhilux.setText("RENT NOW");
        btnhilux.addActionListener(this::btnhiluxActionPerformed);
        jPanel21.add(btnhilux, new org.netbeans.lib.awtextra.AbsoluteConstraints(65, 284, 180, 48));

        jLabel122.setFont(new java.awt.Font("Tahoma", 1, 18)); // NOI18N
        jLabel122.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel122.setText("₱6,500 / day");
        jPanel21.add(jLabel122, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 250, 310, 24));

        hiluxCatPanel.add(jPanel21, new org.netbeans.lib.awtextra.AbsoluteConstraints(760, 40, 310, 340));

        vehicleTab.addTab("HILUX", hiluxCatPanel);

        RENTAL.add(vehicleTab, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 360, 1080, 460));

        jPanel23.setLayout(new javax.swing.BoxLayout(jPanel23, javax.swing.BoxLayout.LINE_AXIS));

        jLabel28.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/GIFF_DAS_1080x250_crop.gif"))); // NOI18N
        jPanel23.add(jLabel28);

        RENTAL.add(jPanel23, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 100, 1080, 250));

        jPanel25.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel11.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/bg theme.jpg"))); // NOI18N
        jLabel11.setText("jLabel11");
        jPanel25.add(jLabel11, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, -30, -1, -1));

        RENTAL.add(jPanel25, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 40, 1160, 50));

        dbtab.addTab("tab3", RENTAL);

        TRANSACTION.setBackground(new java.awt.Color(255, 255, 255));
        TRANSACTION.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jPanel10.setBackground(new java.awt.Color(255, 255, 255));
        jPanel10.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel113.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel113.setForeground(new java.awt.Color(255, 200, 200));
        jLabel113.setText("SELECTED VEHICLE:");
        jPanel10.add(jLabel113, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 100, -1, -1));

        lblVehicleNameDisplay.setFont(new java.awt.Font("Segoe UI", 1, 30)); // NOI18N
        lblVehicleNameDisplay.setForeground(new java.awt.Color(255, 255, 255));
        lblVehicleNameDisplay.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblVehicleNameDisplay.setText(" --");
        jPanel10.add(lblVehicleNameDisplay, new org.netbeans.lib.awtextra.AbsoluteConstraints(420, 126, 600, 44));

        jLabel16.setFont(new java.awt.Font("Segoe UI", 0, 15)); // NOI18N
        jLabel16.setForeground(new java.awt.Color(255, 200, 200));
        jLabel16.setText("Price per Day:");
        jPanel10.add(jLabel16, new org.netbeans.lib.awtextra.AbsoluteConstraints(420, 255, -1, -1));

        jLabel17.setFont(new java.awt.Font("Segoe UI", 0, 15)); // NOI18N
        jLabel17.setForeground(new java.awt.Color(255, 200, 200));
        jLabel17.setText("Capacity:");
        jPanel10.add(jLabel17, new org.netbeans.lib.awtextra.AbsoluteConstraints(420, 187, -1, -1));

        jLabel25.setFont(new java.awt.Font("Segoe UI", 0, 15)); // NOI18N
        jLabel25.setForeground(new java.awt.Color(255, 200, 200));
        jLabel25.setText("Ratings:");
        jPanel10.add(jLabel25, new org.netbeans.lib.awtextra.AbsoluteConstraints(420, 221, -1, -1));

        lblVehiclePriceDisplay.setFont(new java.awt.Font("Segoe UI", 1, 17)); // NOI18N
        lblVehiclePriceDisplay.setForeground(new java.awt.Color(255, 200, 200));
        lblVehiclePriceDisplay.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblVehiclePriceDisplay.setText(" --");
        jPanel10.add(lblVehiclePriceDisplay, new org.netbeans.lib.awtextra.AbsoluteConstraints(560, 252, 300, 26));

        lblVehicleCapacityDisplay.setFont(new java.awt.Font("Segoe UI", 1, 17)); // NOI18N
        lblVehicleCapacityDisplay.setForeground(new java.awt.Color(255, 200, 200));
        lblVehicleCapacityDisplay.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblVehicleCapacityDisplay.setText(" --");
        jPanel10.add(lblVehicleCapacityDisplay, new org.netbeans.lib.awtextra.AbsoluteConstraints(560, 184, 300, 26));

        lblVehicleStarsDisplay.setFont(new java.awt.Font("Segoe UI", 1, 17)); // NOI18N
        lblVehicleStarsDisplay.setForeground(new java.awt.Color(255, 200, 200));
        lblVehicleStarsDisplay.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblVehicleStarsDisplay.setText(" --");
        jPanel10.add(lblVehicleStarsDisplay, new org.netbeans.lib.awtextra.AbsoluteConstraints(560, 218, 300, 26));

        jButton1.setBackground(new java.awt.Color(153, 0, 0));
        jButton1.setFont(new java.awt.Font("Dialog", 1, 14)); // NOI18N
        jButton1.setForeground(new java.awt.Color(255, 255, 255));
        jButton1.setText("PROCEED");
        jButton1.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(153, 0, 0), 2, true));
        jButton1.addActionListener(this::jButton1ActionPerformed);
        jPanel10.add(jButton1, new org.netbeans.lib.awtextra.AbsoluteConstraints(960, 715, 120, 40));
        jPanel10.add(bookingCalendar, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 484, 1000, 220));

        jButton2.setBackground(new java.awt.Color(153, 0, 0));
        jButton2.setFont(new java.awt.Font("Dialog", 1, 14)); // NOI18N
        jButton2.setForeground(new java.awt.Color(255, 255, 255));
        jButton2.setText("CLEAR");
        jButton2.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(153, 0, 0), 2, true));
        jButton2.addActionListener(this::jButton2ActionPerformed);
        jPanel10.add(jButton2, new org.netbeans.lib.awtextra.AbsoluteConstraints(820, 715, 120, 40));

        jPanel13.setBackground(new java.awt.Color(255, 255, 255));
        jPanel13.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel26.setFont(new java.awt.Font("Segoe UI", 0, 15)); // NOI18N
        jLabel26.setForeground(new java.awt.Color(110, 110, 110));
        jLabel26.setText("Pickup Date:");
        jPanel13.add(jLabel26, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 22, 120, 20));

        jLabel49.setFont(new java.awt.Font("Segoe UI", 0, 15)); // NOI18N
        jLabel49.setForeground(new java.awt.Color(110, 110, 110));
        jLabel49.setText("Return Date:");
        jPanel13.add(jLabel49, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 90, 120, 20));

        lblRentalDate.setFont(new java.awt.Font("Tahoma", 1, 18)); // NOI18N
        lblRentalDate.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblRentalDate.setText("--");
        jPanel13.add(lblRentalDate, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 44, 200, 30));

        lblReturnDate.setFont(new java.awt.Font("Tahoma", 1, 18)); // NOI18N
        lblReturnDate.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblReturnDate.setText("--");
        jPanel13.add(lblReturnDate, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 112, 200, 30));

        jPanel22.setPreferredSize(new java.awt.Dimension(3, 140));

        javax.swing.GroupLayout jPanel22Layout = new javax.swing.GroupLayout(jPanel22);
        jPanel22.setLayout(jPanel22Layout);
        jPanel22Layout.setHorizontalGroup(
            jPanel22Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
        );
        jPanel22Layout.setVerticalGroup(
            jPanel22Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 140, Short.MAX_VALUE)
        );

        jPanel13.add(jPanel22, new org.netbeans.lib.awtextra.AbsoluteConstraints(270, 10, 3, 140));

        jLabel45.setFont(new java.awt.Font("Segoe UI", 0, 15)); // NOI18N
        jLabel45.setForeground(new java.awt.Color(110, 110, 110));
        jLabel45.setText("Pick up Time:");
        jPanel13.add(jLabel45, new org.netbeans.lib.awtextra.AbsoluteConstraints(300, 22, -1, 20));

        jLabel27.setFont(new java.awt.Font("Segoe UI", 0, 15)); // NOI18N
        jLabel27.setForeground(new java.awt.Color(110, 110, 110));
        jLabel27.setText("Return Time:");
        jPanel13.add(jLabel27, new org.netbeans.lib.awtextra.AbsoluteConstraints(300, 90, -1, 20));

        comboboxReturn.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        comboboxReturn.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "08:00 AM", "09:00 AM", "10:00 AM", "11:00 AM", "12:00 PM", "01:00 PM", "02:00 PM", "03:00 PM", "04:00 PM", "05:00 PM", "06:00 PM" }));
        comboboxReturn.addActionListener(this::comboboxReturnActionPerformed);
        jPanel13.add(comboboxReturn, new org.netbeans.lib.awtextra.AbsoluteConstraints(300, 112, 170, 34));

        comboboxPick.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        comboboxPick.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "08:00 AM", "09:00 AM", "10:00 AM", "11:00 AM", "12:00 PM", "01:00 PM", "02:00 PM", "03:00 PM", "04:00 PM", "05:00 PM", "06:00 PM" }));
        jPanel13.add(comboboxPick, new org.netbeans.lib.awtextra.AbsoluteConstraints(300, 46, 170, 34));

        jPanel26.setPreferredSize(new java.awt.Dimension(3, 140));

        javax.swing.GroupLayout jPanel26Layout = new javax.swing.GroupLayout(jPanel26);
        jPanel26.setLayout(jPanel26Layout);
        jPanel26Layout.setHorizontalGroup(
            jPanel26Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 3, Short.MAX_VALUE)
        );
        jPanel26Layout.setVerticalGroup(
            jPanel26Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 140, Short.MAX_VALUE)
        );

        jPanel13.add(jPanel26, new org.netbeans.lib.awtextra.AbsoluteConstraints(600, 10, 3, 140));

        jLabel39.setFont(new java.awt.Font("Segoe UI", 0, 15)); // NOI18N
        jLabel39.setForeground(new java.awt.Color(110, 110, 110));
        jLabel39.setText("Days Rented:");
        jPanel13.add(jLabel39, new org.netbeans.lib.awtextra.AbsoluteConstraints(640, 22, -1, 20));

        jLabel4.setFont(new java.awt.Font("Segoe UI", 0, 15)); // NOI18N
        jLabel4.setForeground(new java.awt.Color(110, 110, 110));
        jLabel4.setText("Total Amount:");
        jPanel13.add(jLabel4, new org.netbeans.lib.awtextra.AbsoluteConstraints(640, 90, -1, 20));

        lblTotalAmount.setFont(new java.awt.Font("Tahoma", 1, 18)); // NOI18N
        lblTotalAmount.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblTotalAmount.setText("--");
        jPanel13.add(lblTotalAmount, new org.netbeans.lib.awtextra.AbsoluteConstraints(640, 110, 320, 40));

        lblDuration.setFont(new java.awt.Font("Tahoma", 1, 18)); // NOI18N
        lblDuration.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblDuration.setText("--");
        jPanel13.add(lblDuration, new org.netbeans.lib.awtextra.AbsoluteConstraints(640, 44, 300, 30));

        jPanel10.add(jPanel13, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 290, 1000, 160));

        jPanel24.setBackground(new java.awt.Color(255, 255, 255));

        lblVehicleImageDisplay.setBackground(new java.awt.Color(255, 255, 255));
        lblVehicleImageDisplay.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        lblVehicleImageDisplay.setForeground(new java.awt.Color(255, 255, 255));
        lblVehicleImageDisplay.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblVehicleImageDisplay.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 0), 4, true));

        javax.swing.GroupLayout jPanel24Layout = new javax.swing.GroupLayout(jPanel24);
        jPanel24.setLayout(jPanel24Layout);
        jPanel24Layout.setHorizontalGroup(
            jPanel24Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel24Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lblVehicleImageDisplay, javax.swing.GroupLayout.DEFAULT_SIZE, 298, Short.MAX_VALUE)
                .addContainerGap())
        );
        jPanel24Layout.setVerticalGroup(
            jPanel24Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel24Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(lblVehicleImageDisplay, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );

        jPanel10.add(jPanel24, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 130, 310, 140));

        jLabel30.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/bg20.jpg"))); // NOI18N
        jPanel10.add(jLabel30, new org.netbeans.lib.awtextra.AbsoluteConstraints(-20, 580, 1200, 310));

        jButton3.setBackground(new java.awt.Color(153, 0, 0));
        jButton3.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jButton3.setForeground(new java.awt.Color(255, 255, 255));
        jButton3.setText("BACK");
        jButton3.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(153, 0, 0), 1, true));
        jButton3.addActionListener(this::jButton3ActionPerformed);
        jPanel10.add(jButton3, new org.netbeans.lib.awtextra.AbsoluteConstraints(900, 20, 180, 40));

        jLabel29.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/bg20.jpg"))); // NOI18N
        jPanel10.add(jLabel29, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, -50, 1230, 870));

        TRANSACTION.add(jPanel10, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 40, 1160, 870));

        dbtab.addTab("tab1", TRANSACTION);

        MyBookings.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        tblBookings.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Reference", "Vehicle", "Pickup", "Return", "Total", "Status", "Queue Position"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane1.setViewportView(tblBookings);

        MyBookings.add(jScrollPane1, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 157, 1100, 340));

        lblTitle.setFont(new java.awt.Font("Segoe UI", 1, 28)); // NOI18N
        lblTitle.setForeground(new java.awt.Color(31, 36, 48));
        lblTitle.setText("My Bookings");
        MyBookings.add(lblTitle, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 75, 400, 44));

        btnRefreshAction.setFont(new java.awt.Font("Gadugi", 1, 18)); // NOI18N
        btnRefreshAction.setText("Refresh");
        btnRefreshAction.addActionListener(this::btnRefreshActionActionPerformed);
        MyBookings.add(btnRefreshAction, new org.netbeans.lib.awtextra.AbsoluteConstraints(990, 75, 140, 44));

        btnCancelAction.setFont(new java.awt.Font("Gadugi", 1, 18)); // NOI18N
        btnCancelAction.setText("Cancel Booking");
        btnCancelAction.setEnabled(false);
        btnCancelAction.addActionListener(this::btnCancelActionActionPerformed);
        MyBookings.add(btnCancelAction, new org.netbeans.lib.awtextra.AbsoluteConstraints(780, 75, 190, 44));

        lblInfo.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblInfo.setText(" ");
        MyBookings.add(lblInfo, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 805, 470, 24));

        lblSubtitle.setFont(new java.awt.Font("Segoe UI", 0, 15)); // NOI18N
        lblSubtitle.setForeground(new java.awt.Color(107, 114, 128));
        lblSubtitle.setText("Track your rental requests, their status and your place in the queue.");
        MyBookings.add(lblSubtitle, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 121, 700, 22));

        dbtab.addTab("tab3", MyBookings);

        customerProfile.setBackground(new java.awt.Color(228, 228, 228));

        jLabel1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/bg theme.jpg"))); // NOI18N
        jLabel1.setText("jLabel1");

        jLabel34.setFont(new java.awt.Font("Segoe UI", 1, 28)); // NOI18N
        jLabel34.setText("My Profile");

        jLabel35.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel35.setForeground(new java.awt.Color(102, 102, 102));
        jLabel35.setText("View your account details and keep your contact information up to date.");

        avatarPanel.setBackground(new java.awt.Color(255, 255, 255));

        jPanel5.setBackground(new java.awt.Color(255, 255, 255));
        jPanel5.setLayout(new javax.swing.BoxLayout(jPanel5, javax.swing.BoxLayout.LINE_AXIS));

        lblAvatar.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jPanel5.add(lblAvatar);

        lblProfileName.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        lblProfileName.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblProfileName.setText("name name");

        lblAvatarUsername.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblAvatarUsername.setForeground(new java.awt.Color(102, 102, 102));
        lblAvatarUsername.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblAvatarUsername.setText("@username");

        lblVipStatus.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblVipStatus.setText("Vip?");

        lblCompleteRentals.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblCompleteRentals.setText("3 Completed Rentals*");

        btnChangeProfilePhoto.setText("Change photo");
        btnChangeProfilePhoto.addActionListener(this::btnChangeProfilePhotoActionPerformed);

        btnRemoveProfilePhoto.setText("Remove photo");
        btnRemoveProfilePhoto.addActionListener(this::btnRemoveProfilePhotoActionPerformed);

        lblProfileUsername1.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblProfileUsername1.setForeground(new java.awt.Color(102, 102, 102));
        lblProfileUsername1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblProfileUsername1.setText("PNG, JPG, GIF or BMP, up to 8 MB. ");

        lblProfileUsername2.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblProfileUsername2.setForeground(new java.awt.Color(102, 102, 102));
        lblProfileUsername2.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblProfileUsername2.setText("It is cropped to a square.");

        javax.swing.GroupLayout avatarPanelLayout = new javax.swing.GroupLayout(avatarPanel);
        avatarPanel.setLayout(avatarPanelLayout);
        avatarPanelLayout.setHorizontalGroup(
            avatarPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(avatarPanelLayout.createSequentialGroup()
                .addGap(34, 34, 34)
                .addGroup(avatarPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, avatarPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addComponent(btnRemoveProfilePhoto, javax.swing.GroupLayout.PREFERRED_SIZE, 230, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGroup(avatarPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, avatarPanelLayout.createSequentialGroup()
                                .addGroup(avatarPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                    .addComponent(lblAvatarUsername, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                    .addComponent(lblProfileName, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                    .addComponent(lblVipStatus, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                    .addComponent(lblCompleteRentals, javax.swing.GroupLayout.DEFAULT_SIZE, 186, Short.MAX_VALUE))
                                .addGap(34, 34, 34))
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, avatarPanelLayout.createSequentialGroup()
                                .addGroup(avatarPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                    .addComponent(jPanel5, javax.swing.GroupLayout.PREFERRED_SIZE, 210, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(btnChangeProfilePhoto, javax.swing.GroupLayout.PREFERRED_SIZE, 230, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGap(14, 14, 14))))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, avatarPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                        .addComponent(lblProfileUsername1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(lblProfileUsername2, javax.swing.GroupLayout.PREFERRED_SIZE, 260, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(35, Short.MAX_VALUE))
        );
        avatarPanelLayout.setVerticalGroup(
            avatarPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(avatarPanelLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel5, javax.swing.GroupLayout.DEFAULT_SIZE, 199, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblProfileName, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblAvatarUsername)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(lblVipStatus, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblCompleteRentals, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(btnChangeProfilePhoto, javax.swing.GroupLayout.PREFERRED_SIZE, 44, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnRemoveProfilePhoto, javax.swing.GroupLayout.PREFERRED_SIZE, 44, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblProfileUsername1)
                .addGap(0, 0, 0)
                .addComponent(lblProfileUsername2, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );

        accountDetailsPanel.setBackground(new java.awt.Color(255, 255, 255));
        accountDetailsPanel.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel36.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel36.setText("Contact Details");
        accountDetailsPanel.add(jLabel36, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 250, -1, -1));

        jLabel37.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel37.setForeground(new java.awt.Color(102, 102, 102));
        jLabel37.setText("Province / ZIP:");
        accountDetailsPanel.add(jLabel37, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 495, 110, -1));

        jLabel38.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel38.setForeground(new java.awt.Color(102, 102, 102));
        jLabel38.setText("You can edit these.");
        accountDetailsPanel.add(jLabel38, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 275, 130, -1));

        jSeparator1.setForeground(new java.awt.Color(204, 0, 0));
        accountDetailsPanel.add(jSeparator1, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 100, 340, 2));

        jLabel40.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel40.setForeground(new java.awt.Color(102, 102, 102));
        jLabel40.setText("Username:");
        accountDetailsPanel.add(jLabel40, new org.netbeans.lib.awtextra.AbsoluteConstraints(21, 80, 80, -1));

        lblMembersince.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblMembersince.setForeground(new java.awt.Color(102, 102, 102));
        lblMembersince.setText("#######");
        accountDetailsPanel.add(lblMembersince, new org.netbeans.lib.awtextra.AbsoluteConstraints(140, 200, 80, -1));

        jLabel42.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel42.setForeground(new java.awt.Color(102, 102, 102));
        jLabel42.setText("Fullname:");
        accountDetailsPanel.add(jLabel42, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 120, 80, -1));

        jLabel43.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel43.setForeground(new java.awt.Color(102, 102, 102));
        jLabel43.setText("License No. :");
        accountDetailsPanel.add(jLabel43, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 160, 100, -1));

        jSeparator2.setForeground(new java.awt.Color(204, 0, 0));
        accountDetailsPanel.add(jSeparator2, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 139, 340, 2));

        jSeparator3.setForeground(new java.awt.Color(204, 0, 0));
        accountDetailsPanel.add(jSeparator3, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 179, 340, 2));

        jSeparator4.setForeground(new java.awt.Color(204, 0, 0));
        accountDetailsPanel.add(jSeparator4, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 219, 340, 2));

        lblProfileUsername.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblProfileUsername.setForeground(new java.awt.Color(102, 102, 102));
        lblProfileUsername.setText("#######");
        accountDetailsPanel.add(lblProfileUsername, new org.netbeans.lib.awtextra.AbsoluteConstraints(140, 80, 80, -1));

        lblProfileFullname.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblProfileFullname.setForeground(new java.awt.Color(102, 102, 102));
        lblProfileFullname.setText("#######");
        accountDetailsPanel.add(lblProfileFullname, new org.netbeans.lib.awtextra.AbsoluteConstraints(140, 120, 80, -1));

        lblProfileLicense.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblProfileLicense.setForeground(new java.awt.Color(102, 102, 102));
        lblProfileLicense.setText("#######");
        accountDetailsPanel.add(lblProfileLicense, new org.netbeans.lib.awtextra.AbsoluteConstraints(140, 160, 80, -1));

        jLabel41.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel41.setText("Account Details");
        accountDetailsPanel.add(jLabel41, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 15, -1, -1));

        jLabel44.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel44.setForeground(new java.awt.Color(102, 102, 102));
        jLabel44.setText("Checked by staff, so these can only be changed by contacting us.");
        accountDetailsPanel.add(jLabel44, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 40, 430, -1));

        jLabel46.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel46.setForeground(new java.awt.Color(102, 102, 102));
        jLabel46.setText("Member since:");
        accountDetailsPanel.add(jLabel46, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 200, 110, -1));

        jLabel47.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel47.setForeground(new java.awt.Color(102, 102, 102));
        jLabel47.setText("Email:");
        accountDetailsPanel.add(jLabel47, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 320, 110, -1));

        jLabel54.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel54.setForeground(new java.awt.Color(102, 102, 102));
        jLabel54.setText("Mobile number:");
        accountDetailsPanel.add(jLabel54, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 360, 110, -1));

        jLabel67.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel67.setForeground(new java.awt.Color(102, 102, 102));
        jLabel67.setText("Address:");
        accountDetailsPanel.add(jLabel67, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 405, 110, -1));

        jLabel70.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel70.setForeground(new java.awt.Color(102, 102, 102));
        jLabel70.setText("City:");
        accountDetailsPanel.add(jLabel70, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 450, 110, -1));
        accountDetailsPanel.add(jTextField1, new org.netbeans.lib.awtextra.AbsoluteConstraints(140, 490, 410, 35));
        accountDetailsPanel.add(jTextField2, new org.netbeans.lib.awtextra.AbsoluteConstraints(140, 313, 410, 35));
        accountDetailsPanel.add(jTextField3, new org.netbeans.lib.awtextra.AbsoluteConstraints(140, 356, 410, 35));
        accountDetailsPanel.add(jTextField4, new org.netbeans.lib.awtextra.AbsoluteConstraints(140, 398, 410, 35));
        accountDetailsPanel.add(jTextField5, new org.netbeans.lib.awtextra.AbsoluteConstraints(140, 445, 410, 35));

        jButton4.setText("Change password");
        accountDetailsPanel.add(jButton4, new org.netbeans.lib.awtextra.AbsoluteConstraints(550, 540, 170, 35));

        jButton5.setText("Save changes");
        accountDetailsPanel.add(jButton5, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 540, 140, 35));

        jButton6.setText("Discard changes");
        accountDetailsPanel.add(jButton6, new org.netbeans.lib.awtextra.AbsoluteConstraints(180, 540, 140, 35));

        javax.swing.GroupLayout customerProfileLayout = new javax.swing.GroupLayout(customerProfile);
        customerProfile.setLayout(customerProfileLayout);
        customerProfileLayout.setHorizontalGroup(
            customerProfileLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE)
            .addGroup(customerProfileLayout.createSequentialGroup()
                .addGap(19, 19, 19)
                .addGroup(customerProfileLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel35)
                    .addComponent(jLabel34)
                    .addGroup(customerProfileLayout.createSequentialGroup()
                        .addComponent(avatarPanel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(accountDetailsPanel, javax.swing.GroupLayout.PREFERRED_SIZE, 750, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(44, Short.MAX_VALUE))
        );
        customerProfileLayout.setVerticalGroup(
            customerProfileLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(customerProfileLayout.createSequentialGroup()
                .addGap(41, 41, 41)
                .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 50, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jLabel34, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, 0)
                .addComponent(jLabel35, javax.swing.GroupLayout.PREFERRED_SIZE, 29, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(customerProfileLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(avatarPanel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(accountDetailsPanel, javax.swing.GroupLayout.PREFERRED_SIZE, 610, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(93, Short.MAX_VALUE))
        );

        dbtab.addTab("tab4", customerProfile);

        mainPanel.add(dbtab, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, -75, 1160, 920));

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(sidePanel, javax.swing.GroupLayout.PREFERRED_SIZE, 290, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, 0)
                .addComponent(mainPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(0, 0, 0)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(mainPanel, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE)
                    .addComponent(sidePanel, javax.swing.GroupLayout.PREFERRED_SIZE, 842, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnlogoutActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnlogoutActionPerformed
     int choice = JOptionPane.showConfirmDialog(this,
        "Do you want to log out?", "Log out",
        JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
if (choice == JOptionPane.YES_OPTION) {
    BookingData.clear();
    Login l = new Login();
    l.setVisible(true);
    l.pack();
    l.setLocationRelativeTo(null);
    this.dispose();
}
    }//GEN-LAST:event_btnlogoutActionPerformed

    private void btnever2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnever2ActionPerformed
        ImageIcon img = (ImageIcon) lblEverestPhoto1.getIcon();
        updateAppointmentDetails("Ford Everest", img, " 4-6 person", " 5/5", selectedVehiclePrice);

        openBookingTab();
    }//GEN-LAST:event_btnever2ActionPerformed

    private void btnwigo2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnwigo2ActionPerformed
        ImageIcon img = (ImageIcon) lblWigoPhoto1.getIcon();

       

        updateAppointmentDetails("Toyota Wigo", img, " 4-6 person", " 5/5", selectedVehiclePrice);

        openBookingTab();
    }//GEN-LAST:event_btnwigo2ActionPerformed

    private void btnmirage2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnmirage2ActionPerformed
        ImageIcon img = (ImageIcon) lblMiragePhoto1.getIcon();
        updateAppointmentDetails("Mitsubishi Mirage", img, jLabel69.getText().trim(), " 5/5", selectedVehiclePrice);
        openBookingTab();
    }//GEN-LAST:event_btnmirage2ActionPerformed

    private void btntravoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btntravoActionPerformed
        javax.swing.ImageIcon img = (javax.swing.ImageIcon) lblTravoPhoto1.getIcon();

       

        updateAppointmentDetails("Hilux Travo", img, " 4-6 person", " 5/5", selectedVehiclePrice);

        openBookingTab();
    }//GEN-LAST:event_btntravoActionPerformed

    private void btnrangerActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnrangerActionPerformed
        javax.swing.ImageIcon img = (javax.swing.ImageIcon) lblRangerPhoto1.getIcon();

  

        updateAppointmentDetails("Ford Ranger", img, " 4-6 person", " 5/5", selectedVehiclePrice);

        openBookingTab();
    }//GEN-LAST:event_btnrangerActionPerformed

    private void btnhiluxActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnhiluxActionPerformed
        javax.swing.ImageIcon img = (javax.swing.ImageIcon) lblHiluxPhoto1.getIcon();


        updateAppointmentDetails("Toyota Hilux", img, " 4-6 person", " 5/5", selectedVehiclePrice);

        openBookingTab();
    }//GEN-LAST:event_btnhiluxActionPerformed

    private void comboboxReturnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_comboboxReturnActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_comboboxReturnActionPerformed

    private void jButton1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton1ActionPerformed
        if (pickupDate == null || returnDate == null) {
            JOptionPane.showMessageDialog(this,
                "Please select both a pickup and return date on the calendar!",
                "Missing Dates", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (selectedCar == null || !vehicleReady) {
            JOptionPane.showMessageDialog(this, "Please choose a vehicle first.",
                "No vehicle", JOptionPane.WARNING_MESSAGE);
            dbtab.setSelectedIndex(0);
            return;
        }
        if (!BookingData.isLoggedIn()) {
            JOptionPane.showMessageDialog(this, "Please log in again before booking.",
                "Not logged in", JOptionPane.WARNING_MESSAGE);
            return;
        }

        java.time.ZoneId zone = java.time.ZoneId.systemDefault();
        java.time.LocalDate pickup = pickupDate.toInstant().atZone(zone).toLocalDate();
        java.time.LocalDate ret = returnDate.toInstant().atZone(zone).toLocalDate();

        // Rules (price from the database, availability, duplicates) live in BookingService.
        BookingService.Result res = BookingService.submit(
                BookingData.currentCustomerId, selectedCar.id, pickup, ret);
        if (!res.ok) {
            // Stay on the form so the customer can change the dates or the car.
            JOptionPane.showMessageDialog(this, res.message, "Booking not submitted",
                JOptionPane.WARNING_MESSAGE);
            return;
        }

        JOptionPane.showMessageDialog(this,
            "Booking submitted!\nReference: " + res.ref
            + "\nYou are number " + res.position + " in the queue.");
        resetDateSelection();
        
        clearTransaction();
        dbtab.setSelectedIndex(2);
    }//GEN-LAST:event_jButton1ActionPerformed

    private void jButton2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton2ActionPerformed
           clearTransaction();

    }//GEN-LAST:event_jButton2ActionPerformed

    private void jButton3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton3ActionPerformed
     dbtab.setSelectedIndex(0);
    }//GEN-LAST:event_jButton3ActionPerformed

    private void btnhiceActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnhiceActionPerformed
        javax.swing.ImageIcon img = (javax.swing.ImageIcon) lblHicePhoto1.getIcon();
        updateAppointmentDetails("Toyota Hiace", img, jLabel33.getText().trim(), " 5/5", selectedVehiclePrice);
        openBookingTab();
    }//GEN-LAST:event_btnhiceActionPerformed

    private void btnalphardActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnalphardActionPerformed
        javax.swing.ImageIcon img = (javax.swing.ImageIcon) lblAlphardPhoto1.getIcon();
        updateAppointmentDetails("Toyota Alphard", img, jLabel24.getText().trim(), " 5/5", selectedVehiclePrice);
        openBookingTab();
    }//GEN-LAST:event_btnalphardActionPerformed

    private void btnwagonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnwagonActionPerformed
        javax.swing.ImageIcon img = (javax.swing.ImageIcon) lblWagonPhoto1.getIcon();
        updateAppointmentDetails("Suzuki Wagon", img, "4-6 person", " 5/5", selectedVehiclePrice);
        openBookingTab();
    }//GEN-LAST:event_btnwagonActionPerformed

    private void btnRentCarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRentCarActionPerformed
       refreshCardPrices();
       dbtab.setSelectedIndex(0);
    }//GEN-LAST:event_btnRentCarActionPerformed

    private void btnMyBookingsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnMyBookingsActionPerformed
       reloadMyBookings();
       dbtab.setSelectedIndex(2);
    }//GEN-LAST:event_btnMyBookingsActionPerformed

    private void btnCancelActionActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCancelActionActionPerformed
        cancelSelected();
    }//GEN-LAST:event_btnCancelActionActionPerformed

    private void btnRefreshActionActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRefreshActionActionPerformed
       reloadMyBookings();
    }//GEN-LAST:event_btnRefreshActionActionPerformed

    private void jPanel2MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jPanel2MouseClicked
       profile.load();
       dbtab.setSelectedIndex(3);
    }//GEN-LAST:event_jPanel2MouseClicked

    private void btnChangeProfilePhotoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnChangeProfilePhotoActionPerformed
        profile.changePhoto();
    }//GEN-LAST:event_btnChangeProfilePhotoActionPerformed

    private void btnRemoveProfilePhotoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRemoveProfilePhotoActionPerformed
        profile.removePhoto();
    }//GEN-LAST:event_btnRemoveProfilePhotoActionPerformed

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

        /* Create and display the form */
        // Always start at the login screen, so a booking is never made without a logged-in customer.
        java.awt.EventQueue.invokeLater(() -> {
            Login login = new Login();
            login.pack();
            login.setVisible(true);
            login.setLocationRelativeTo(null);
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel MyBookings;
    private javax.swing.JPanel RENTAL;
    private javax.swing.JPanel TRANSACTION;
    private javax.swing.JPanel accountDetailsPanel;
    private javax.swing.JPanel avatarPanel;
    private com.toedter.calendar.JCalendar bookingCalendar;
    private javax.swing.JButton btnCancelAction;
    private javax.swing.JButton btnChangeProfilePhoto;
    private javax.swing.JButton btnMyBookings;
    private javax.swing.JButton btnRefreshAction;
    private javax.swing.JButton btnRemoveProfilePhoto;
    private javax.swing.JButton btnRentCar;
    private javax.swing.JButton btnalphard;
    private javax.swing.JButton btnever2;
    private javax.swing.JButton btnhice;
    private javax.swing.JButton btnhilux;
    private javax.swing.JButton btnlogout;
    private javax.swing.JButton btnmirage2;
    private javax.swing.JButton btnranger;
    private javax.swing.JButton btntravo;
    private javax.swing.JButton btnwagon;
    private javax.swing.JButton btnwigo2;
    private javax.swing.JComboBox<String> comboboxPick;
    private javax.swing.JComboBox<String> comboboxReturn;
    private javax.swing.JPanel customerProfile;
    private javax.swing.JTabbedPane dbtab;
    private javax.swing.JPanel hiluxCatPanel;
    private javax.swing.JButton jButton1;
    private javax.swing.JButton jButton2;
    private javax.swing.JButton jButton3;
    private javax.swing.JButton jButton4;
    private javax.swing.JButton jButton5;
    private javax.swing.JButton jButton6;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel113;
    private javax.swing.JLabel jLabel118;
    private javax.swing.JLabel jLabel119;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel120;
    private javax.swing.JLabel jLabel121;
    private javax.swing.JLabel jLabel122;
    private javax.swing.JLabel jLabel123;
    private javax.swing.JLabel jLabel129;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel130;
    private javax.swing.JLabel jLabel131;
    private javax.swing.JLabel jLabel132;
    private javax.swing.JLabel jLabel134;
    private javax.swing.JLabel jLabel135;
    private javax.swing.JLabel jLabel136;
    private javax.swing.JLabel jLabel138;
    private javax.swing.JLabel jLabel139;
    private javax.swing.JLabel jLabel14;
    private javax.swing.JLabel jLabel142;
    private javax.swing.JLabel jLabel143;
    private javax.swing.JLabel jLabel145;
    private javax.swing.JLabel jLabel148;
    private javax.swing.JLabel jLabel15;
    private javax.swing.JLabel jLabel16;
    private javax.swing.JLabel jLabel17;
    private javax.swing.JLabel jLabel18;
    private javax.swing.JLabel jLabel19;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel20;
    private javax.swing.JLabel jLabel21;
    private javax.swing.JLabel jLabel22;
    private javax.swing.JLabel jLabel23;
    private javax.swing.JLabel jLabel24;
    private javax.swing.JLabel jLabel25;
    private javax.swing.JLabel jLabel26;
    private javax.swing.JLabel jLabel27;
    private javax.swing.JLabel jLabel28;
    private javax.swing.JLabel jLabel29;
    private javax.swing.JLabel jLabel30;
    private javax.swing.JLabel jLabel31;
    private javax.swing.JLabel jLabel32;
    private javax.swing.JLabel jLabel33;
    private javax.swing.JLabel jLabel34;
    private javax.swing.JLabel jLabel35;
    private javax.swing.JLabel jLabel36;
    private javax.swing.JLabel jLabel37;
    private javax.swing.JLabel jLabel38;
    private javax.swing.JLabel jLabel39;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel40;
    private javax.swing.JLabel jLabel41;
    private javax.swing.JLabel jLabel42;
    private javax.swing.JLabel jLabel43;
    private javax.swing.JLabel jLabel44;
    private javax.swing.JLabel jLabel45;
    private javax.swing.JLabel jLabel46;
    private javax.swing.JLabel jLabel47;
    private javax.swing.JLabel jLabel48;
    private javax.swing.JLabel jLabel49;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel50;
    private javax.swing.JLabel jLabel51;
    private javax.swing.JLabel jLabel52;
    private javax.swing.JLabel jLabel53;
    private javax.swing.JLabel jLabel54;
    private javax.swing.JLabel jLabel55;
    private javax.swing.JLabel jLabel56;
    private javax.swing.JLabel jLabel57;
    private javax.swing.JLabel jLabel58;
    private javax.swing.JLabel jLabel59;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel60;
    private javax.swing.JLabel jLabel61;
    private javax.swing.JLabel jLabel62;
    private javax.swing.JLabel jLabel63;
    private javax.swing.JLabel jLabel64;
    private javax.swing.JLabel jLabel65;
    private javax.swing.JLabel jLabel66;
    private javax.swing.JLabel jLabel67;
    private javax.swing.JLabel jLabel68;
    private javax.swing.JLabel jLabel69;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel70;
    private javax.swing.JLabel jLabel71;
    private javax.swing.JLabel jLabel72;
    private javax.swing.JLabel jLabel73;
    private javax.swing.JLabel jLabel74;
    private javax.swing.JLabel jLabel75;
    private javax.swing.JLabel jLabel76;
    private javax.swing.JLabel jLabel77;
    private javax.swing.JLabel jLabel78;
    private javax.swing.JLabel jLabel79;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel81;
    private javax.swing.JLabel jLabel82;
    private javax.swing.JLabel jLabel83;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel10;
    private javax.swing.JPanel jPanel11;
    private javax.swing.JPanel jPanel12;
    private javax.swing.JPanel jPanel13;
    private javax.swing.JPanel jPanel15;
    private javax.swing.JPanel jPanel16;
    private javax.swing.JPanel jPanel18;
    private javax.swing.JPanel jPanel19;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel20;
    private javax.swing.JPanel jPanel21;
    private javax.swing.JPanel jPanel22;
    private javax.swing.JPanel jPanel23;
    private javax.swing.JPanel jPanel24;
    private javax.swing.JPanel jPanel25;
    private javax.swing.JPanel jPanel26;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JPanel jPanel7;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JSeparator jSeparator1;
    private javax.swing.JSeparator jSeparator2;
    private javax.swing.JSeparator jSeparator3;
    private javax.swing.JSeparator jSeparator4;
    private javax.swing.JTextField jTextField1;
    private javax.swing.JTextField jTextField2;
    private javax.swing.JTextField jTextField3;
    private javax.swing.JTextField jTextField4;
    private javax.swing.JTextField jTextField5;
    private javax.swing.JLabel lblAlphardPhoto1;
    private javax.swing.JLabel lblAvatar;
    private javax.swing.JLabel lblAvatarUsername;
    private javax.swing.JLabel lblCompleteRentals;
    private javax.swing.JLabel lblDuration;
    private javax.swing.JLabel lblEverestPhoto1;
    private javax.swing.JLabel lblHicePhoto1;
    private javax.swing.JLabel lblHiluxPhoto1;
    private javax.swing.JLabel lblInfo;
    private javax.swing.JLabel lblMembersince;
    private javax.swing.JLabel lblMiragePhoto1;
    private javax.swing.JLabel lblProfileFullname;
    private javax.swing.JLabel lblProfileLicense;
    private javax.swing.JLabel lblProfileName;
    private javax.swing.JLabel lblProfileUsername;
    private javax.swing.JLabel lblProfileUsername1;
    private javax.swing.JLabel lblProfileUsername2;
    private javax.swing.JLabel lblRangerPhoto1;
    private javax.swing.JLabel lblRentalDate;
    private javax.swing.JLabel lblReturnDate;
    private javax.swing.JLabel lblSidebarAvatar;
    private javax.swing.JLabel lblSubtitle;
    private javax.swing.JLabel lblTitle;
    private javax.swing.JLabel lblTotalAmount;
    private javax.swing.JLabel lblTravoPhoto1;
    private javax.swing.JLabel lblVehicleCapacityDisplay;
    private javax.swing.JLabel lblVehicleImageDisplay;
    private javax.swing.JLabel lblVehicleNameDisplay;
    private javax.swing.JLabel lblVehiclePriceDisplay;
    private javax.swing.JLabel lblVehicleStarsDisplay;
    private javax.swing.JLabel lblVipStatus;
    private javax.swing.JLabel lblWagonPhoto1;
    private javax.swing.JLabel lblWigoPhoto1;
    private javax.swing.JPanel mainPanel;
    private javax.swing.JPanel sidePanel;
    private javax.swing.JPanel suvCatPanel;
    private javax.swing.JTable tblBookings;
    private javax.swing.JPanel vanCatPanel;
    private javax.swing.JTabbedPane vehicleTab;
    // End of variables declaration//GEN-END:variables
}
