
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class MovieDAO {

    public boolean addMovie(Movie movie) {

        String sql = "INSERT INTO movies " +
                "(movie_id, movie_name, genre, duration, ticket_price) " +
                "VALUES (?, ?, ?, ?, ?)";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            if (connection == null) {
                return false;
            }

            statement.setInt(1, movie.getMovieId());
            statement.setString(2, movie.getMovieName());
            statement.setString(3, movie.getGenre());
            statement.setInt(4, movie.getDuration());
            statement.setDouble(5, movie.getTicketPrice());

            int rows = statement.executeUpdate();

            return rows > 0;

        } catch (SQLException e) {
            System.out.println("Unable to insert movie!");
            e.printStackTrace();
            return false;
        }

    }

    public java.util.ArrayList<Movie> getAllMovies() {

        java.util.ArrayList<Movie> movieList =
                new java.util.ArrayList<>();

        String sql = "SELECT * FROM movies";

        try (java.sql.Connection connection =
                     DBConnection.getConnection()) {

            if (connection == null) {
                return movieList;
            }

            try (java.sql.PreparedStatement statement =
                         connection.prepareStatement(sql);

                 java.sql.ResultSet result =
                         statement.executeQuery()) {

                while (result.next()) {

                    int id = result.getInt("movie_id");
                    String name = result.getString("movie_name");
                    String genre = result.getString("genre");
                    int duration = result.getInt("duration");
                    double price = result.getDouble("ticket_price");

                    Movie movie = new Movie(
                            id,
                            name,
                            genre,
                            duration,
                            price,
                            20,
                            20
                    );

                    movieList.add(movie);
                }
            }

        } catch (java.sql.SQLException e) {
            System.out.println("Unable to retrieve movies!");
            e.printStackTrace();
        }

        return movieList;
    }


    public static void main(String[] args) {

        MovieDAO movieDAO = new MovieDAO();

        java.util.ArrayList<Movie> movies =
                movieDAO.getAllMovies();

        System.out.println("===== MOVIES FROM DATABASE =====");

        for (Movie movie : movies) {

            System.out.println("Movie ID: " + movie.getMovieId());
            System.out.println("Name: " + movie.getMovieName());
            System.out.println("Genre: " + movie.getGenre());
            System.out.println("Duration: " + movie.getDuration() + " minutes");
            System.out.println("Ticket Price: Rs. " + movie.getTicketPrice());

            System.out.println("---------------------------");
        }
    }
}