package software.ulpgc.kata2.application;

import io.javalin.Javalin;
import io.javalin.http.Context;

import org.jetbrains.annotations.NotNull;
import software.ulpgc.kata2.io.MovieReader;
import software.ulpgc.kata2.model.Movie;
import software.ulpgc.kata2.tasks.HistogramBuilder;
import software.ulpgc.kata2.viewmodel.Histogram;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class WebService {
    private final MovieReader store;
    private final Javalin app;

    public WebService(MovieReader store) {
        this.store = store;
        this.app = Javalin.create();
        this.getRoutes();
    }

    public void start() {
        this.app.start(8080);
    }

    public void getRoutes() {
        app.get("/", this::home);
        app.get("/movies", this::allMovies);
        app.get("/movies/{year}", this::moviesPerYear);
        app.get("histogram", this::histogram);
    }

    private void histogram(Context context) {
        Histogram histogram = HistogramBuilder.with(store.movies())
                .title("Movies per Year")
                .build(Movie::year);
        Map<Integer, Integer> years = new TreeMap<>();
        for (Integer bin: histogram) {
            years.put(bin, histogram.count(bin));
        }
    }

    private void moviesPerYear(Context context) {
        try {
            List<Movie> movies = store.movies()
                    .filter(m -> m.year() == Integer.parseInt(context.pathParam("year")))
                    .collect(Collectors.toList());
            context.json(movies);
        } catch (NumberFormatException e) {
            context.status(400).result("Año no válido, pruebe otro");
        }
    }

    private void allMovies(Context context) {
        List<Movie> movies = store.movies()
                .limit(1000)
                .collect(Collectors.toList());
        context.json(movies);
    }

    private void home(Context context) {
        context.result("kata 6");
    }
}
