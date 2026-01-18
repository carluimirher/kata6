package software.ulpgc.kata2.application;

import software.ulpgc.kata2.model.Movie;
import software.ulpgc.kata2.viewmodel.Histogram;
import software.ulpgc.kata2.tasks.HistogramBuilder;

import java.io.File;
import java.sql.*;
import java.util.stream.Stream;

public class Main {

    private static File database = new File("movies.db");

    public static void main(String[] args) throws SQLException {
        try (Connection connection = openConnection()) {
            importMoviesFromRemoteIfNecessary(connection);

            WebService webService = new WebService(new DatabaseStore(connection));
            webService.start();
            System.out.println("Inicio del Web Service");

            Stream<Movie> movies = new DatabaseStore(connection).movies()
                    .filter(m -> m.year() > 1900)
                    .filter(m -> m.year() < 2025);
            Histogram histogram = HistogramBuilder.with(movies)
                    .title("Movies per year")
                    .x("Year")
                    .y("Frequency")
                    .legend("Movies")
                    .build(Movie::year);
            MainFrame.create()
                    .display(histogram)
                    .setVisible(true);
        }
    }

    private static void importMoviesFromRemoteIfNecessary(Connection connection) throws SQLException {
        if (database.length() > 0) return;
        new DatabaseRecorder(connection).put(new RemoteMovieReader(Deserializer::fromTsv).movies());
    }

    private static Connection openConnection() throws SQLException {
        Connection connection = DriverManager.getConnection("jdbc:sqlite:" + database.getAbsolutePath());
        connection.setAutoCommit(false);
        return connection;
    }
}
