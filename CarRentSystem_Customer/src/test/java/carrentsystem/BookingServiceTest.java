package carrentsystem;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Plain-Java tests for the rules in BookingService and PasswordUtil (no JUnit, no database).
 * Run the main method; it prints PASS / FAIL per case.
 */
public class BookingServiceTest {

    private static int passed = 0, failed = 0;

    private static void check(String name, boolean ok) {
        System.out.println((ok ? "PASS  " : "FAIL  ") + name);
        if (ok) passed++; else failed++;
    }

    private static LocalDate d(int day) { return LocalDate.of(2026, 11, day); }

    private static BookingService.QueueEntry reg(int id) { return new BookingService.QueueEntry(id, 0); }
    private static BookingService.QueueEntry vip(int id) {
        return new BookingService.QueueEntry(id, Settings.vipThreshold());
    }

    public static void main(String[] args) {
        Settings.overrideVipThresholdForTests(3);   // no database needed for these tests
        // --- days and price ---
        check("one-day rental (pickup == return) is 1 day", BookingService.inclusiveDays(d(5), d(5)) == 1);
        check("Nov 5 to Nov 7 is 3 days", BookingService.inclusiveDays(d(5), d(7)) == 3);
        check("total = days x rate (3 x 4500)", BookingService.totalFor(4500, d(5), d(7)) == 13500.0);
        check("30-day month matches booking 21 (31 days x 1500)",
              BookingService.totalFor(1500, LocalDate.of(2026, 11, 30), LocalDate.of(2026, 12, 30)) == 46500.0);

        // --- overlap (inclusive days) ---
        check("same single day overlaps itself", BookingService.overlaps(d(5), d(5), d(5), d(5)));
        check("identical ranges overlap", BookingService.overlaps(d(5), d(8), d(5), d(8)));
        check("partial overlap", BookingService.overlaps(d(5), d(8), d(7), d(10)));
        check("contained range overlaps", BookingService.overlaps(d(1), d(30), d(10), d(12)));
        check("return day == next pickup day overlaps (the car is still out that day)",
              BookingService.overlaps(d(5), d(8), d(8), d(10)));
        check("next day does not overlap", !BookingService.overlaps(d(5), d(8), d(9), d(10)));
        check("earlier range does not overlap", !BookingService.overlaps(d(9), d(10), d(5), d(8)));

        // --- references ---
        check("ref format is BK-0007", "BK-0007".equals(BookingService.refFor(7)));
        check("ref format grows past 4 digits", "BK-12345".equals(BookingService.refFor(12345)));
        check("different ids give different refs", !BookingService.refFor(1).equals(BookingService.refFor(2)));

        // --- queue position (VIP first, then arrival order) ---
        List<BookingService.QueueEntry> q = new ArrayList<>();
        q.add(reg(1)); q.add(reg(2)); q.add(vip(3)); q.add(reg(4)); q.add(vip(5));
        check("VIP 3 is first (older VIP)", BookingService.queuePosition(q, 3) == 1);
        check("VIP 5 is second", BookingService.queuePosition(q, 5) == 2);
        check("regular 1 comes after both VIPs", BookingService.queuePosition(q, 1) == 3);
        check("regular 2 is fourth", BookingService.queuePosition(q, 2) == 4);
        check("regular 4 is last", BookingService.queuePosition(q, 4) == 5);
        check("unknown booking gives -1", BookingService.queuePosition(q, 99) == -1);
        List<BookingService.QueueEntry> only = new ArrayList<>();
        only.add(reg(10));
        check("lone booking is #1", BookingService.queuePosition(only, 10) == 1);
        check("empty queue gives -1", BookingService.queuePosition(new ArrayList<>(), 1) == -1);

        // --- car blocking ---
        check("maintenance car is blocked", new BookingService.Car(1, "X", 1000, "Maintenance").blockedReason() != null);
        check("car without a rate is blocked", new BookingService.Car(1, "X", 0, "Available").blockedReason() != null);
        check("available car with a rate is bookable", new BookingService.Car(1, "X", 1000, "Available").blockedReason() == null);

        // --- passwords ---
        String h1 = PasswordUtil.encode("secret1".toCharArray());
        String h2 = PasswordUtil.encode("secret1".toCharArray());
        check("hash is marked as hashed", PasswordUtil.isHashed(h1));
        check("hash is not the plaintext", !h1.contains("secret1"));
        check("same password gets a different salt each time", !h1.equals(h2));
        check("hash fits the old varchar(100) column too", h1.length() <= 100);
        check("correct password verifies", PasswordUtil.verify(h1, "secret1".toCharArray()));
        check("wrong password is rejected", !PasswordUtil.verify(h1, "secret2".toCharArray()));
        check("legacy plaintext still verifies", PasswordUtil.verify("1234", "1234".toCharArray()));
        check("legacy plaintext wrong password rejected", !PasswordUtil.verify("1234", "12345".toCharArray()));
        check("legacy plaintext is not 'hashed'", !PasswordUtil.isHashed("1234"));
        check("garbled hash is rejected, not a crash", !PasswordUtil.verify("pbkdf2$abc$zz$zz", "x".toCharArray()));
        check("null stored value is rejected", !PasswordUtil.verify(null, "x".toCharArray()));

        System.out.println();
        System.out.println(passed + " passed, " + failed + " failed");
        if (failed > 0) System.exit(1);
    }
}
