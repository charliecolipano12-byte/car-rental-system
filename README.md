# Queue-Based Car Rental Booking System

A Java Swing car rental system that uses a **priority queue built from linked lists** to process booking requests fairly. It was made for the Data Structures and Algorithms mini-system project at St. John Paul II College of Davao (Section 2553A).

The system has two applications that share one MySQL database:

- **Customer app:** create an account, view available cars, submit a booking with pickup and return dates, and track or cancel it.
- **Staff app:** view the booking queue, process the next booking, confirm or reject it, manage rentals, history and fleet.

## How the queue works

- New bookings are saved as **Pending** in MySQL and join the queue.
- The queue is two singly linked lists, **VIP** and **Regular**, coded by the group without `java.util.PriorityQueue` or `java.util.LinkedList`.
- A customer with **3 or more completed rentals** is VIP and is served first. Inside each list, bookings are served first-in, first-out.
- The queue is rebuilt from the Pending bookings in the database, so no request is lost when the Staff app closes.
- The Staff app refreshes the queue automatically every 5 seconds. The Refresh Queue button is kept for refreshing at once.

| Operation | Time |
| --- | --- |
| peek, dequeue, size, isEmpty | O(1) |
| enqueue (bookings in arrival order) | O(1) |
| rebuild, toSortedList | O(n) |

## Requirements

- JDK 25
- Apache NetBeans (it includes Maven)
- XAMPP (Apache and MySQL)

The projects are Maven projects, so the MySQL connector and the other libraries download automatically on the first build. Internet access is needed once.

## Setup

1. Start **MySQL** in the XAMPP Control Panel.
2. Open phpMyAdmin, go to the **Import** tab, and import `database/schema.sql`. It creates the `carrental_user` database with its tables, sample cars, the VIP setting and one demo staff account.
3. In **each** project, open `src/main/resources`, copy `db.properties.example` to `db.properties`, and enter your own MySQL settings. Do not commit `db.properties`.
4. Open `CarRentalSystem_Staff` and `CarRentSystem_Customer` in NetBeans and let Maven download the libraries.
5. Run the Staff app and the Customer app.

**Logins**
- Staff: username `staff1`, password `12345` (demo account). The password is hashed automatically the first time it is used. Change it after the first login.
- Customer: there are no customer accounts. Use **Sign up** in the Customer app to create one.

The `database/migrations` folder holds the two update scripts for an older database. A fresh import of `schema.sql` already includes them, so skip them.

## Project structure

```
CarRentSystem_Customer/      Customer application (Maven)
CarRentalSystem_Staff/       Staff application (Maven), includes BookingQueue.java
database/schema.sql          MySQL schema, sample cars, demo staff account
database/migrations/         Older update scripts (not needed for a fresh import)
```

## Tests

The tests are in `CarRentalSystem_Staff/src/test/java/com/mycompany/carrentalforms`:

- `BookingQueueTest.java` checks the queue, including 2,000 random queues compared with `java.util.PriorityQueue`.
- `PasswordUtilTest.java` checks the password hashing.

## Team

Data Structures and Algorithms, Section 2553A. Instructor: John Patrick Eleria.

James Evander E. Cabangal, John Gabriel M. Manayon, John Francis E. Hontucan, Michael Roch T. Arcipe, Wendelyn N. Escudero, Jhastine M. Santiago, Charlie C. Colipano, John Ray G. Gripo. Group leader: Julio Noe L. Troyo.

## License

This is a school project. Add a license here if the group decides to share the code for reuse.
