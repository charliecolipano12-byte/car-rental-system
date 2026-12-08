package carrentsystem;

/** Session state for the logged-in customer. */
final class BookingData {

    /** users.id of the logged-in customer; 0 means nobody is logged in. */
    static int currentCustomerId = 0;

    private BookingData() { }

    static boolean isLoggedIn() { return currentCustomerId > 0; }

    static void clear() { currentCustomerId = 0; }
}
