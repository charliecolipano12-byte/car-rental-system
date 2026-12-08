package com.mycompany.carrentalforms;

/**
 * Plain-Java tests for the staff PasswordUtil (no JUnit, no database).
 * Run the main method; it prints PASS / FAIL per case.
 * The same rules are tested for the customer app in BookingServiceTest.
 */
public class PasswordUtilTest {

    private static int passed = 0, failed = 0;

    private static void check(String name, boolean ok) {
        System.out.println((ok ? "PASS  " : "FAIL  ") + name);
        if (ok) passed++; else failed++;
    }

    public static void main(String[] args) {
        String h1 = PasswordUtil.encode("secret1".toCharArray());
        String h2 = PasswordUtil.encode("secret1".toCharArray());
        check("hash is marked as hashed (pbkdf2$...)", PasswordUtil.isHashed(h1));
        check("hash is not the plaintext", !h1.contains("secret1"));
        check("same password gets a different salt each time", !h1.equals(h2));
        check("hash fits the staff.password varchar(255) column", h1.length() <= 255);
        check("correct password verifies", PasswordUtil.verify(h1, "secret1".toCharArray()));
        check("wrong password is rejected", !PasswordUtil.verify(h1, "secret2".toCharArray()));
        check("empty password is rejected", !PasswordUtil.verify(h1, new char[0]));
        check("legacy plaintext (the seed row '12345') still verifies once", PasswordUtil.verify("12345", "12345".toCharArray()));
        check("legacy plaintext wrong password rejected", !PasswordUtil.verify("12345", "54321".toCharArray()));
        check("legacy plaintext is not 'hashed'", !PasswordUtil.isHashed("12345"));
        check("garbled hash is rejected, not a crash", !PasswordUtil.verify("pbkdf2$abc$zz$zz", "x".toCharArray()));
        check("null stored value is rejected", !PasswordUtil.verify(null, "x".toCharArray()));

        Settings.overrideVipThresholdForTests(3);
        check("VIP threshold: customer isVip at the threshold", vipWith(3).isVip());
        check("VIP threshold: not VIP below the threshold", !vipWith(2).isVip());
        Settings.overrideVipThresholdForTests(5);
        check("VIP threshold follows the shared setting (5)", !vipWith(3).isVip() && vipWith(5).isVip());
        check("rentalsToVip follows the shared setting", vipWith(3).rentalsToVip() == 2);

        System.out.println();
        System.out.println(passed + " passed, " + failed + " failed");
        if (failed > 0) System.exit(1);
    }

    private static Customer vipWith(int completed) {
        Customer c = new Customer();
        c.setCompletedRentals(completed);
        return c;
    }
}
