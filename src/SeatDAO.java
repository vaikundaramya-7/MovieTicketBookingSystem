
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public class SeatDAO {

    // Create seats for a show
    public void createSeats(int showId, int totalSeats) {

        String sql = "INSERT IGNORE INTO show_seats " +
                "(show_id, seat_number, status) VALUES (?, ?, 'AVAILABLE')";

        try (Connection connection = DBConnection.getConnection()) {

            if (connection == null) {
                return;
            }

            try (PreparedStatement statement =
                         connection.prepareStatement(sql)) {

                for (int i = 1; i <= totalSeats; i++) {
                    statement.setInt(1, showId);
                    statement.setInt(2, i);
                    statement.addBatch();
                }

                statement.executeBatch();

                System.out.println("Seats created successfully!");

            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Get all available seats
    public ArrayList<Integer> getAvailableSeats(int showId) {

        ArrayList<Integer> seats = new ArrayList<>();

        String sql = "SELECT seat_number FROM show_seats " +
                "WHERE show_id = ? AND status = 'AVAILABLE'";

        try (Connection connection = DBConnection.getConnection()) {

            if (connection == null) {
                return seats;
            }

            try (PreparedStatement statement =
                         connection.prepareStatement(sql)) {

                statement.setInt(1, showId);

                try (ResultSet result = statement.executeQuery()) {

                    while (result.next()) {
                        seats.add(result.getInt("seat_number"));
                    }
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return seats;
    }

    // Check the seat status
    public boolean isSeatAvailable(int showId, int seatNumber) {

        String sql = "SELECT status FROM show_seats " +
                "WHERE show_id = ? AND seat_number = ?";

        try (Connection connection = DBConnection.getConnection()) {

            if (connection == null) {
                return false;
            }

            try (PreparedStatement statement =
                         connection.prepareStatement(sql)) {

                statement.setInt(1, showId);
                statement.setInt(2, seatNumber);

                try (ResultSet result = statement.executeQuery()) {

                    return result.next()
                            && result.getString("status").equals("AVAILABLE");
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    // Test seat creation and retrieval
    public static void main(String[] args) {

        SeatDAO seatDAO = new SeatDAO();

        int showId = 1;

        seatDAO.createSeats(showId, 20);

        ArrayList<Integer> available =
                seatDAO.getAvailableSeats(showId);

        System.out.println("Available seats: " + available);
        System.out.println("Total available: " + available.size());
    }
}
