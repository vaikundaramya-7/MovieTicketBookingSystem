
import java.sql.*;
import java.util.ArrayList;

public class BookingDAO {

    // Book tickets and save everything in MySQL
    public int bookTickets(
            String customerName,
            String email,
            String phone,
            int showId,
            ArrayList<Integer> seats,
            double ticketPrice) {

        if (seats == null || seats.isEmpty()) {
            System.out.println("Please select at least one seat.");
            return -1;
        }

        String customerSQL =
                "INSERT INTO customers " +
                        "(customer_name, email, phone_number) VALUES (?, ?, ?)";

        String bookingSQL =
                "INSERT INTO bookings " +
                        "(customer_id, show_id, total_amount, status) " +
                        "VALUES (?, ?, ?, 'CONFIRMED')";

        String seatSQL =
                "UPDATE show_seats SET status = 'BOOKED', booking_id = ? " +
                        "WHERE show_id = ? AND seat_number = ? AND status = 'AVAILABLE'";

        try (Connection connection = DBConnection.getConnection()) {

            if (connection == null) {
                return -1;
            }

            connection.setAutoCommit(false);

            try {
                int customerId;

                // 1. Save customer details
                try (PreparedStatement customerStatement =
                             connection.prepareStatement(
                                     customerSQL,
                                     Statement.RETURN_GENERATED_KEYS)) {

                    customerStatement.setString(1, customerName);
                    customerStatement.setString(2, email);
                    customerStatement.setString(3, phone);

                    customerStatement.executeUpdate();

                    try (ResultSet keys =
                                 customerStatement.getGeneratedKeys()) {

                        if (!keys.next()) {
                            throw new SQLException("Customer ID not generated.");
                        }

                        customerId = keys.getInt(1);
                    }
                }

                // 2. Calculate total amount
                double totalAmount = seats.size() * ticketPrice;

                // 3. Create booking
                int bookingId;

                try (PreparedStatement bookingStatement =
                             connection.prepareStatement(
                                     bookingSQL,
                                     Statement.RETURN_GENERATED_KEYS)) {

                    bookingStatement.setInt(1, customerId);
                    bookingStatement.setInt(2, showId);
                    bookingStatement.setDouble(3, totalAmount);

                    bookingStatement.executeUpdate();

                    try (ResultSet keys =
                                 bookingStatement.getGeneratedKeys()) {

                        if (!keys.next()) {
                            throw new SQLException("Booking ID not generated.");
                        }

                        bookingId = keys.getInt(1);
                    }
                }

                // 4. Mark selected seats as booked
                try (PreparedStatement seatStatement =
                             connection.prepareStatement(seatSQL)) {

                    for (int seat : seats) {

                        seatStatement.setInt(1, bookingId);
                        seatStatement.setInt(2, showId);
                        seatStatement.setInt(3, seat);

                        int updated = seatStatement.executeUpdate();

                        if (updated != 1) {
                            throw new SQLException(
                                    "Seat " + seat +
                                            " is unavailable. Booking cancelled."
                            );
                        }
                    }
                }

                // 5. Save all changes together
                connection.commit();

                System.out.println("Booking successful!");
                System.out.println("Booking ID: " + bookingId);

                return bookingId;

            } catch (SQLException e) {

                connection.rollback();

                System.out.println("Booking failed. Changes rolled back.");
                System.out.println(e.getMessage());

                return -1;

            } finally {
                connection.setAutoCommit(true);
            }

        } catch (SQLException e) {
            e.printStackTrace();
            return -1;
        }
    }

    // Cancel an existing booking
    public boolean cancelTickets(int bookingId) {

        String checkSQL =
                "SELECT show_id, status FROM bookings WHERE booking_id = ?";

        String releaseSeatsSQL =
                "UPDATE show_seats SET status = 'AVAILABLE', booking_id = NULL " +
                        "WHERE booking_id = ?";

        String cancelSQL =
                "UPDATE bookings SET status = 'CANCELLED' " +
                        "WHERE booking_id = ? AND status = 'CONFIRMED'";

        try (Connection connection = DBConnection.getConnection()) {

            if (connection == null) {
                return false;
            }

            connection.setAutoCommit(false);

            try {
                // Check whether booking exists and is active
                try (PreparedStatement checkStatement =
                             connection.prepareStatement(checkSQL)) {

                    checkStatement.setInt(1, bookingId);

                    try (ResultSet result = checkStatement.executeQuery()) {

                        if (!result.next()) {
                            throw new SQLException("Booking not found.");
                        }

                        if (!result.getString("status").equals("CONFIRMED")) {
                            throw new SQLException(
                                    "This booking is already cancelled."
                            );
                        }
                    }
                }

                // Release the seats
                try (PreparedStatement seatStatement =
                             connection.prepareStatement(releaseSeatsSQL)) {

                    seatStatement.setInt(1, bookingId);
                    seatStatement.executeUpdate();
                }

                // Update booking status
                try (PreparedStatement bookingStatement =
                             connection.prepareStatement(cancelSQL)) {

                    bookingStatement.setInt(1, bookingId);

                    if (bookingStatement.executeUpdate() != 1) {
                        throw new SQLException("Unable to cancel booking.");
                    }
                }

                connection.commit();

                System.out.println("Booking cancelled successfully!");
                return true;

            } catch (SQLException e) {

                connection.rollback();

                System.out.println("Cancellation failed: " + e.getMessage());
                return false;

            } finally {
                connection.setAutoCommit(true);
            }

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public ArrayList<String> getAllBookings() {

        ArrayList<String> bookingList = new ArrayList<>();

        String sql = """
            SELECT
                b.booking_id,
                c.customer_name,
                c.email,
                c.phone_number,
                m.movie_name,
                s.show_date,
                s.show_time,
                GROUP_CONCAT(
                    ss.seat_number
                    ORDER BY ss.seat_number
                    SEPARATOR ', '
                ) AS seats,
                b.total_amount,
                b.status
            FROM bookings b
            JOIN customers c
                ON b.customer_id = c.customer_id
            JOIN shows s
                ON b.show_id = s.show_id
            JOIN movies m
                ON s.movie_id = m.movie_id
            LEFT JOIN show_seats ss
                ON b.booking_id = ss.booking_id
            GROUP BY
                b.booking_id,
                c.customer_name,
                c.email,
                c.phone_number,
                m.movie_name,
                s.show_date,
                s.show_time,
                b.total_amount,
                b.status
            ORDER BY b.booking_id DESC
            """;

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                return bookingList;
            }

            try (PreparedStatement ps = con.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    String details =
                            "Booking ID: " + rs.getInt("booking_id")
                                    + "\nCustomer: " + rs.getString("customer_name")
                                    + "\nEmail: " + rs.getString("email")
                                    + "\nPhone: " + rs.getString("phone_number")
                                    + "\nMovie: " + rs.getString("movie_name")
                                    + "\nDate: " + rs.getDate("show_date")
                                    + "\nShow: " + rs.getString("show_time")
                                    + "\nSeats: " + rs.getString("seats")
                                    + "\nAmount: Rs. " + rs.getDouble("total_amount")
                                    + "\nStatus: " + rs.getString("status")
                                    + "\n-----------------------------";

                    bookingList.add(details);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return bookingList;
    }

}
