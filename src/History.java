
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// History manages a user's viewed-movies history.
public class History {

    // Map of movieId -> watch date
    private final Map<String, LocalDate> HISTORY = new HashMap<>();

    // Optional watchlist to remove watched movies from the user's watchlist
    private final Watchlist WATCHLIST;

    // Format used when printing table rows for display
    private final String rowFormat = "%-3s | %-50s | %-15s | %-6s | %-6s [%-9s]";

    // Constructor that initializes history from user data and accepts a watchlist for updates.
    public History(User user, Watchlist watchlist) {
        for (String historyWithTime : user.getRawHistory()) {
            String[] tmpHistoryData = historyWithTime.split("@");
            HISTORY.put(tmpHistoryData[0], LocalDate.parse(tmpHistoryData[1]));
        }
        this.WATCHLIST = watchlist;
    }

    // Constructor that initializes history from user data without a watchlist.
    // Only used for recommendation engine where watchlist modification is not needed.
    public History(User user) {
        for (String historyWithTime : user.getRawHistory()) {
            String[] tmpHistoryData = historyWithTime.split("@");
            HISTORY.put(tmpHistoryData[0], LocalDate.parse(tmpHistoryData[1]));
        }
        this.WATCHLIST = null;  // not needed when we won't modify the watchlist
    }

    public boolean inHistory(String movieId) {
        return HISTORY.containsKey(movieId);
    }

    // Integer overload for convenience: converts an int to the movie ID format and checks presence in history.
    public boolean inHistory(int id) {
        String movieId = parseMovieId(id);
        return HISTORY.containsKey(movieId);
    }

    // Add a movie to the user's history and persist changes.
    public boolean addHistory(User user, int id) {
        String movieId = parseMovieId(id);
        Movie newMovie = new Movie(Integer.parseInt(movieId.substring(1)));

        // Check if movie exists
        if (newMovie.getTitle() == null) {
            System.out.println("This film ID does not exist in the Movie List, please try again!");
            return false;
        }
        boolean movieInHistory = inHistory(movieId);
        boolean movieInWatchlist = (WATCHLIST != null) && WATCHLIST.inWatchlist(user, movieId);

        // If the movie is in the watchlist, remove it from there
        if (movieInWatchlist) {
            // remove the movie from watchlist now that it has been watched
            WATCHLIST.removeWatchlist(user, movieId);
        }

        // Add or update the movie in history with today's date
        LocalDate today = LocalDate.now();
        if (!movieInHistory) {
            HISTORY.put(movieId, today);
            update(user);
            System.out.println("Thanks for watching " + newMovie.getTitle() + "!");
            return true;
        }

        // If already in history, update the watch date and inform the user of the last watch date
        LocalDate lastWatch = HISTORY.get(movieId);
        HISTORY.put(movieId, today);
        update(user);
        System.out.println("You watched " + newMovie.getTitle() + " on [" + lastWatch + "]. Thanks for watching again!");
        return true;
    }

    // Remove a movie from the user's history and persist changes.
    public boolean removeHistory(User user, int id) {
        String movieId = parseMovieId(id);
        Movie targetMovie = new Movie(id);
        if (HISTORY.containsKey(movieId)) {
            HISTORY.remove(movieId);
            update(user);
            System.out.println(parseMovieId(targetMovie.getId()) + " " + targetMovie.getTitle() + " has been successfully removed from your viewing history!");
            return true;
        }
        System.out.println("The film is not in your viewing history, please try again!");
        return false;
    }

    // Print the user's viewing history in a simple table format.
    public void showHistory(User user) {
        System.out.println();
        System.out.println("=================" + user.getUsername() + "'s History=================");
        System.out.println(String.format(rowFormat, "ID", "Title", "Genre", "Year", "Rating", "WatchDate"));
        for (String movieId : HISTORY.keySet()) {
            Movie currentMovie = new Movie(Integer.parseInt(movieId.substring(1)));
            System.out.println(currentMovie.toString() + "[" + HISTORY.get(movieId) + "]");
        }
        System.out.println();
    }

    // Return a list of movie ID strings currently in the history.
    public List<String> getHistoryMovieId() {
        List<String> movieIds = new ArrayList<>();
        for (String s : HISTORY.keySet()) {
            movieIds.add(s);
        }
        return movieIds;
    }

    // helper
    private String parseMovieId(int id) {
        return String.format("M%03d", id);
    }

    // Serialize history map into the storage format used in the users CSV.
    // Each entry becomes "Mxxx@YYYY-MM-DD" and entries are joined with ";".
    @Override
    public String toString() {
        List<String> historyList = new ArrayList<>();
        for (String s : HISTORY.keySet()) {
            String tmp = s + "@" + HISTORY.get(s);
            historyList.add(tmp);
        }
        return String.join(";", historyList);
    }

    // Persist the current history state for the given user into `data/users.csv`.
    public void update(User user) {
        List<String> lines = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(new FileReader(User.USERS_FILE))) {
            String line;
            while ((line = reader.readLine()) != null) {
                lines.add(line);
            }
        } catch (IOException e) {
            System.out.println(e.getMessage());
            return;
        }

        for (int i = 1; i < lines.size(); i++) {
            String line = lines.get(i);
            String[] values = line.split(",", 4);
            if (values[0].equals(user.getUsername())) {
                String userLine = user.getUsername() + ","
                        + user.getPassword() + ","
                        + values[2] + ","
                        + this.toString();

                lines.set(i, userLine);
                break;
            }
        }

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(User.USERS_FILE))) {
            for (String line : lines) {
                writer.write(line);
                writer.newLine();
            }
        } catch (IOException e) {
            System.out.println(e.getMessage());
        }
    }
}
