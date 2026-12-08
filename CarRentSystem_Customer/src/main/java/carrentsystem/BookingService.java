package carrentsystem;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

/**
 * All booking rules of the customer app, kept out of the Swing code so they can be
 * tested and defended on their own.
 *
 *  - The price always comes from cars.daily_rate (one source of truth, editable in the
 *    staff Fleet tab); the total is recomputed here, never trusted from the screen.
 *  - A rental covers every calendar day from pickup to return INCLUSIVE, so a one-day
 *    rental has pickup == return. The staff app's confirm() uses the same rule.
 *  - submit() runs in ONE transaction and locks the car row, so two customers cannot
 *    both pass the availability check for the same car at the same moment.
 */
final class BookingService {

    static final String PENDING = "Pending", CONFIRMED = "Confirmed",
                        ON_RENT = "On Rent", CANCELLED = "Cancelled";
    static final String MAINTENANCE = "Maintenance";

    private BookingService() { }

    // ---------- small data holders ----------

    static final class Car {
        final int id; final String model; final double dailyRate; final String status;
        Car(int id, String model, double dailyRate, String status) {
            this.id = id; this.model = model; this.dailyRate = dailyRate; this.status = status;
        }
        /** Why this car cannot be booked right now, or null if it can. */
        String blockedReason() {
            if (MAINTENANCE.equalsIgnoreCase(status)) return model + " is under maintenance right now.";
            if (dailyRate <= 0) return model + " has no daily rate set yet. Please ask the staff.";
            return null;
        }
    }

    static final class Result {
        final boolean ok; final String message; final String ref; final int position;
        private Result(boolean ok, String message, String ref, int position) {
            this.ok = ok; this.message = message; this.ref = ref; this.position = position;
        }
        static Result fail(String message) { return new Result(false, message, null, -1); }
        static Result success(String ref, int position) { return new Result(true, null, ref, position); }
    }

    static final class MyBooking {
        final int id; final String ref, vehicle, status;
        final LocalDate pickup, ret; final double total;
        final int position;        // 1-based place in the staff queue; -1 unless Pending
        final boolean cancellable;
        MyBooking(int id, String ref, String vehicle, LocalDate pickup, LocalDate ret,
                  double total, String status, int position, boolean cancellable) {
            this.id = id; this.ref = ref; this.vehicle = vehicle; this.pickup = pickup;
            this.ret = ret; this.total = total; this.status = status;
            this.position = position; this.cancellable = cancellable;
        }
    }

    /** One waiting booking, in arrival order (used for queue position). */
    static final class QueueEntry {
        final int bookingId; final int completedRentals;
        QueueEntry(int bookingId, int completedRentals) {
            this.bookingId = bookingId; this.completedRentals = completedRentals;
        }
        boolean isVip() { return completedRentals >= Settings.vipThreshold(); }
    }

    // ---------- pure rules (no database, unit-tested) ----------

    /** Calendar days from pickup to return, both included. pickup == return is 1 day. */
    static long inclusiveDays(LocalDate pickup, LocalDate ret) {
        return ChronoUnit.DAYS.between(pickup, ret) + 1;
    }

    static double totalFor(double dailyRate, LocalDate pickup, LocalDate ret) {
        return inclusiveDays(pickup, ret) * dailyRate;
    }

    /** Two inclusive day ranges overlap when each starts on or before the other ends. */
    static boolean overlaps(LocalDate aStart, LocalDate aEnd, LocalDate bStart, LocalDate bEnd) {
        return !aStart.isAfter(bEnd) && !aEnd.isBefore(bStart);
    }

    static String refFor(int bookingDbId) {
        return String.format("BK-%04d", bookingDbId);
    }

    /**
     * 1-based place of a booking in the staff queue: every VIP first, then regulars,
     * each group oldest first. {@code arrivalOrder} lists all Pending bookings oldest
     * first. Returns -1 if the booking is not in the list.
     */
    static int queuePosition(List<QueueEntry> arrivalOrder, int bookingId) {
        QueueEntry me = null;
        int vipsBeforeMe = 0, regularsBeforeMe = 0, vipsTotal = 0;
        for (QueueEntry e : arrivalOrder) {
            if (e.bookingId == bookingId) { me = e; continue; }
            if (e.isVip()) vipsTotal++;
            if (me == null) { if (e.isVip()) vipsBeforeMe++; else regularsBeforeMe++; }
        }
        if (me == null) return -1;
        if (me.isVip()) return vipsBeforeMe + 1;
        return vipsTotal + regularsBeforeMe + 1;
    }

    // ---------- database ----------

    /** Finds a car by its model name (the name shown on the vehicle card). */
    static Car findCar(String model) throws SQLException {
        if (model == null) return null;
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(
                 "SELECT id, model, daily_rate, status FROM cars " +
                 "WHERE LOWER(TRIM(model)) = LOWER(TRIM(?)) ORDER BY id LIMIT 1")) {
            ps.setString(1, model);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;
                return new Car(rs.getInt("id"), rs.getString("model"),
                               rs.getDouble("daily_rate"), rs.getString("status"));
            }
        }
    }

    /** Every car in the fleet, keyed by lower-case model name (used to refresh the card prices). */
    static java.util.Map<String, Car> allCarsByModel() throws SQLException {
        java.util.Map<String, Car> map = new java.util.HashMap<>();
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(
                 "SELECT id, model, daily_rate, status FROM cars ORDER BY id");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String model = rs.getString("model");
                if (model == null) continue;
                map.putIfAbsent(model.trim().toLowerCase(),
                        new Car(rs.getInt("id"), model, rs.getDouble("daily_rate"), rs.getString("status")));
            }
        }
        return map;
    }

    /** Validates and stores a new Pending booking. All checks and the insert are one transaction. */
    static Result submit(int customerId, int carId, LocalDate pickup, LocalDate ret) {
        if (customerId <= 0)           return Result.fail("Please log in again before booking.");
        if (pickup == null || ret == null) return Result.fail("Please pick both a pickup and a return date.");
        if (ret.isBefore(pickup))      return Result.fail("The return date cannot be before the pickup date.");
        if (pickup.isBefore(LocalDate.now())) return Result.fail("The pickup date cannot be in the past.");

        try (Connection c = DBConnection.getConnection()) {
            c.setAutoCommit(false);
            try {
                String model; double rate; String carStatus;
                // Lock the car row: bookings for the same car are checked one after the other.
                try (PreparedStatement ps = c.prepareStatement(
                        "SELECT model, daily_rate, status FROM cars WHERE id = ? FOR UPDATE")) {
                    ps.setInt(1, carId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) { c.rollback(); return Result.fail("That vehicle no longer exists."); }
                        model = rs.getString("model");
                        rate = rs.getDouble("daily_rate");
                        carStatus = rs.getString("status");
                    }
                }
                String blocked = new Car(carId, model, rate, carStatus).blockedReason();
                if (blocked != null) { c.rollback(); return Result.fail(blocked); }

                // Same customer, same car, overlapping days, still alive => duplicate.
                String dup = firstOverlap(c, carId, customerId, true, pickup, ret,
                                          "('Pending','Confirmed','On Rent')");
                if (dup != null) {
                    c.rollback();
                    return Result.fail("You already have a booking for this car on overlapping dates ("
                                       + dup + "). Cancel it first or choose other dates.");
                }
                // Anyone's Confirmed / On Rent booking on those days => car not available.
                String taken = firstOverlap(c, carId, 0, false, pickup, ret, "('Confirmed','On Rent')");
                if (taken != null) {
                    c.rollback();
                    return Result.fail("This car is already booked for those dates (" + taken
                                       + "). Please choose other dates or another vehicle.");
                }

                int newId;
                try (PreparedStatement ps = c.prepareStatement(
                        "INSERT INTO bookings (customer_id, car_id, pickup_date, return_date, total, status, note) " +
                        "VALUES (?, ?, ?, ?, ?, 'Pending', ?)", Statement.RETURN_GENERATED_KEYS)) {
                    ps.setInt(1, customerId);
                    ps.setInt(2, carId);
                    ps.setTimestamp(3, Timestamp.valueOf(pickup.atStartOfDay()));
                    ps.setTimestamp(4, Timestamp.valueOf(ret.atStartOfDay()));
                    ps.setDouble(5, totalFor(rate, pickup, ret));
                    ps.setString(6, "Booked: " + model);
                    ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) { keys.next(); newId = keys.getInt(1); }
                }
                // Same reference format as the staff app, derived from the unique row id.
                String ref = refFor(newId);
                try (PreparedStatement ps = c.prepareStatement(
                        "UPDATE bookings SET booking_ref = ? WHERE id = ?")) {
                    ps.setString(1, ref);
                    ps.setInt(2, newId);
                    ps.executeUpdate();
                }
                c.commit();
                return Result.success(ref, queuePosition(loadQueue(c), newId));
            } catch (SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            }
        } catch (SQLException e) {
            return Result.fail("Database error: " + e.getMessage());
        }
    }

    /** The customer's own bookings, newest first, with queue position for Pending ones. */
    static List<MyBooking> listForCustomer(int customerId) throws SQLException {
        List<MyBooking> out = new ArrayList<>();
        try (Connection c = DBConnection.getConnection()) {
            List<QueueEntry> queue = loadQueue(c);
            try (PreparedStatement ps = c.prepareStatement(
                    "SELECT b.id, b.booking_ref, k.model, b.pickup_date, b.return_date, b.total, " +
                    "       b.status, (b.pickup_date > NOW()) AS is_future " +
                    "FROM bookings b LEFT JOIN cars k ON k.id = b.car_id " +
                    "WHERE b.customer_id = ? ORDER BY b.created_at DESC, b.id DESC")) {
                ps.setInt(1, customerId);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        int id = rs.getInt("id");
                        String status = rs.getString("status");
                        boolean pending = PENDING.equals(status);
                        boolean cancellable = pending || (CONFIRMED.equals(status) && rs.getBoolean("is_future"));
                        String model = rs.getString("model");
                        out.add(new MyBooking(id, rs.getString("booking_ref"),
                                model == null ? "(removed car)" : model,
                                rs.getTimestamp("pickup_date").toLocalDateTime().toLocalDate(),
                                rs.getTimestamp("return_date").toLocalDateTime().toLocalDate(),
                                rs.getDouble("total"), status,
                                pending ? queuePosition(queue, id) : -1, cancellable));
                    }
                }
            }
        }
        return out;
    }

    /**
     * Cancels the customer's own booking. Only a Pending booking, or a Confirmed one that
     * has not started yet, can be cancelled. The status check is part of the UPDATE, so if
     * staff confirmed or rejected it a moment earlier this simply returns false.
     */
    static boolean cancel(int customerId, int bookingDbId) throws SQLException {
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(
                 "UPDATE bookings SET status = 'Cancelled', " +
                 "note = CONCAT(COALESCE(note, ''), ' | Cancelled by customer') " +
                 "WHERE id = ? AND customer_id = ? " +
                 "AND (status = 'Pending' OR (status = 'Confirmed' AND pickup_date > NOW()))")) {
            ps.setInt(1, bookingDbId);
            ps.setInt(2, customerId);
            return ps.executeUpdate() == 1;
        }
    }
    
        /** The reason staff typed when rejecting this customer's booking. */
    static String rejectReason(int customerId, int bookingDbId) throws SQLException {
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(
                 "SELECT note FROM bookings WHERE id = ? AND customer_id = ? AND status = 'Rejected'")) {
            ps.setInt(1, bookingDbId);
            ps.setInt(2, customerId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getString(1) : null;
            }
        }
    }

    // ---------- helpers ----------

    /** Ref of the first booking on this car whose days overlap the given range, else null. */
    private static String firstOverlap(Connection c, int carId, int customerId, boolean sameCustomerOnly,
                                       LocalDate pickup, LocalDate ret, String statusList) throws SQLException {
        String sql = "SELECT booking_ref FROM bookings WHERE car_id = ? " +
                     (sameCustomerOnly ? "AND customer_id = ? " : "") +
                     "AND status IN " + statusList + " " +
                     "AND DATE(pickup_date) <= ? AND DATE(return_date) >= ? ORDER BY id LIMIT 1";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            int i = 1;
            ps.setInt(i++, carId);
            if (sameCustomerOnly) ps.setInt(i++, customerId);
            ps.setDate(i++, java.sql.Date.valueOf(ret));      // existing starts on/before my return
            ps.setDate(i, java.sql.Date.valueOf(pickup));     // existing ends on/after my pickup
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getString(1) : null;
            }
        }
    }

    /** All Pending bookings, oldest first (ties broken by id), with each customer's VIP count. */
    private static List<QueueEntry> loadQueue(Connection c) throws SQLException {
        List<QueueEntry> list = new ArrayList<>();
        try (PreparedStatement ps = c.prepareStatement(
                "SELECT b.id, COALESCE(cu.completed_rentals, 0) AS done " +
                "FROM bookings b LEFT JOIN customers cu ON cu.id = b.customer_id " +
                "WHERE b.status = 'Pending' ORDER BY b.created_at, b.id");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(new QueueEntry(rs.getInt("id"), rs.getInt("done")));
        }
        return list;
    }
}
