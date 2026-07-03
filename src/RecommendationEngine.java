
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// Advanced Features: a recommendation engine that supports multiple strategies
// and returns a filtered/sorted list of Movie objects.
public class RecommendationEngine {

    // Compute up to N recommendations based on selected strategy.
    // strategy: 1=by preferred genre, 2=highest rated unwatched,
    // 3=most recent unwatched (year then rating), 4=filter by specific genre.
    public List<Movie> getRecommendations(User user, int N, Map<String, Movie> allMovies, int strategy, String specificGenre) {
        List<Movie> recommendedMovies = new ArrayList<>(); // collected results
        Watchlist watchlistMovies = new Watchlist(user);
        History historyMovies = new History(user);

        // Select recommendation strategy
        switch (strategy) {
            case 1 -> {
                // Recommend movies from the user's most-watched genre
                String mostWatchedGenre = recommendByGenre(user, allMovies);
                for (Movie movie : allMovies.values()) {
                    if (movie.getGenre().equals(mostWatchedGenre)
                            && !historyMovies.inHistory(movie.getId())
                            && !watchlistMovies.inWatchlist(movie.getId())) {
                        recommendedMovies.add(movie);
                    }
                }
                sortByRatingDescending(recommendedMovies); // prefer higher rated
            }
            case 2 -> {
                // All unwatched movies sorted by rating (highest first)
                recommendedMovies = getUnwatchedMovies(user, allMovies);
                sortByRatingDescending(recommendedMovies);
            }
            case 3 -> {
                // Unwatched movies sorted by year (newest first), tie-breaker by rating
                recommendedMovies = getUnwatchedMovies(user, allMovies);
                sortByYearDescending(recommendedMovies);
            }
            case 4 -> {
                // Filter unwatched movies by a specific genre
                if (specificGenre == null) {
                    System.out.println("No genre selected. Recommend unwatched movies based on rating (highest first)");
                    recommendedMovies = getUnwatchedMovies(user, allMovies);
                }
                for (Movie movie : allMovies.values()) {
                    if (movie.getGenre().equals(specificGenre)
                            && !historyMovies.inHistory(movie.getId())
                            && !watchlistMovies.inWatchlist(movie.getId())) {
                        recommendedMovies.add(movie);
                    }
                }
                sortByRatingDescending(recommendedMovies);
            }
        }

        if (recommendedMovies.size() > N) {
            recommendedMovies = recommendedMovies.subList(0, N);
        }

        return recommendedMovies;

    }

    // Infer user's preferred genre from their watching history (most frequent)
    private String recommendByGenre(User user, Map<String, Movie> allMovies) {
        History historyMovies = new History(user);
        Map<String, Integer> genreCount = new HashMap<>();
        for (String historyEntry : historyMovies.getHistoryMovieId()) {
            int movieId = Integer.parseInt(historyEntry.substring(1));
            Movie movie = allMovies.get(user.intIdToString(movieId));

            if (movie != null) {
                String genre = movie.getGenre();
                Integer count = genreCount.get(genre);
                if (count == null) {
                    genreCount.put(genre, 1);
                } else {
                    genreCount.put(genre, count + 1);
                }
            }
        }
        String mostWatchedGenre = "";
        int maxCount = 0;
        for (Map.Entry<String, Integer> entry : genreCount.entrySet()) {
            if (entry.getValue() > maxCount) {
                mostWatchedGenre = entry.getKey();
                maxCount = entry.getValue();
            }
        }

        return mostWatchedGenre;
    }

    // Return list of movies that user hasn't watched and aren't in their watchlist
    private List<Movie> getUnwatchedMovies(User user, Map<String, Movie> allMovies) {
        History historyMovies = new History(user);
        Watchlist watchlistMovies = new Watchlist(user);
        List<Movie> unWatched = new ArrayList<>();
        for (Movie movie : allMovies.values()) {
            if (!historyMovies.inHistory(movie.getId())
                    && !(watchlistMovies.inWatchlist(movie.getId()))) {
                unWatched.add(movie);
            }
        }
        return unWatched;
    }

    // Simple selection sort by rating (descending) - small lists expected
    private void sortByRatingDescending(List<Movie> movies) {
        if (movies == null || movies.size() < 2) {
            return;
        }
        for (int i = 0; i < movies.size() - 1; i++) {
            for (int j = i + 1; j < movies.size(); j++) {
                Movie first = movies.get(i);
                Movie second = movies.get(j);
                if (first.getRating() < second.getRating()) {
                    movies.set(i, second);
                    movies.set(j, first);
                }
            }
        }
    }

    // Sort by year descending, with rating as tie-breaker
    private void sortByYearDescending(List<Movie> movies) {
        if (movies == null || movies.size() < 2) {
            return;
        }
        for (int i = 0; i < movies.size() - 1; i++) {
            for (int j = i + 1; j < movies.size(); j++) {
                Movie first = movies.get(i);
                int first_year = Integer.parseInt(first.getYear().trim());
                Movie second = movies.get(j);
                int second_year = Integer.parseInt(second.getYear().trim());
                // Swap if second is newer, or same year but higher rating
                if (first_year < second_year
                        || (first_year == second_year
                        && first.getRating() < second.getRating())) {
                    movies.set(i, second);
                    movies.set(j, first);
                }
            }
        }
    }
}
