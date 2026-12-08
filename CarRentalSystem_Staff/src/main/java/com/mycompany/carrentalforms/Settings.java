package com.mycompany.carrentalforms;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

/**
 * Settings that BOTH apps must agree on, stored once in the shared database
 * (table app_settings) instead of being copied into each app's source code.
 *
 *   vip_threshold = completed rentals needed to become a VIP (queue priority).
 *
 * The value is cached for 30 seconds. If the table or row is missing, or MySQL cannot
 * be reached (for example in the unit tests), DEFAULT_VIP_THRESHOLD is used.
 * The same class exists in the staff app and the customer app; only the connection
 * helper differs.
 */
final class Settings {

    static final int DEFAULT_VIP_THRESHOLD = 3;
    private static final long CACHE_MS = 30_000;

    private static int vipThreshold = DEFAULT_VIP_THRESHOLD;
    private static long loadedAt = 0;
    private static Integer testOverride = null;

    private Settings() { }

    /** Completed rentals a customer needs to be a VIP. */
    static synchronized int vipThreshold() {
        if (testOverride != null) return testOverride;
        long now = System.currentTimeMillis();
        if (loadedAt == 0 || now - loadedAt > CACHE_MS) {
            loadedAt = now;                      // set first so a failing database is retried only every 30 s
            vipThreshold = readVipThreshold();
        }
        return vipThreshold;
    }

    /** Unit tests only: pin the value so no database is needed. Pass null to undo. */
    static synchronized void overrideVipThresholdForTests(Integer value) { testOverride = value; }

    private static int readVipThreshold() {
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(
                 "SELECT setting_value FROM app_settings WHERE setting_key = 'vip_threshold'");
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                int v = Integer.parseInt(rs.getString(1).trim());
                if (v >= 1) return v;
            }
        } catch (Exception | LinkageError e) {
            // table missing, bad value, or no database: fall back to the default
        }
        return DEFAULT_VIP_THRESHOLD;
    }
}
