
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public class ShowDAO {

    public ArrayList<Show> getShowsByMovie(int movieId) {

        ArrayList<Show> showList = new ArrayList<>();

        String sql = "SELECT * FROM shows WHERE movie_id = ?";

        try (Connection connection = DBConnection.getConnection()) {

            if (connection == null) {
                return showList;
            }

            try (PreparedStatement statement =
                         connection.prepareStatement(sql)) {

                statement.setInt(1, movieId);

                try (ResultSet result = statement.executeQuery()) {

                    while (result.next()) {

                        int showId = result.getInt("show_id");
                        String showTime = result.getString("show_time");
                        int totalSeats = result.getInt("total_seats");

                        Show show = new Show(
                                showId,
                                movieId,
                                showTime,
                                totalSeats
                        );

                        showList.add(show);
                    }
                }
            }

        } catch (SQLException e) {
            System.out.println("Unable to retrieve show timings!");
            e.printStackTrace();
        }

        return showList;
    }
    public static void main(String[] args) {

        ShowDAO showDAO = new ShowDAO();

        ArrayList<Show> shows = showDAO.getShowsByMovie(101);

        for (Show show : shows) {

            System.out.println("Show ID: " + show.getShowId());
            System.out.println("Time: " + show.getShowTime());
            System.out.println("Available Seats: " + show.getAvailableSeats());

            System.out.println("-------------------");
        }
    }
}
