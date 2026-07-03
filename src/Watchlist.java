
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class Watchlist {

    private List<String> watchlist = new ArrayList<>();
    final String rowFormat = "%-3s | %-50s | %-15s | %-6s | %-6s"; // format for String.format

    public Watchlist(User user) {
        this.watchlist = user.getRawWatchlist();
    }

    // Check membership by movie code string
    public boolean inWatchlist(User user, String movieId) {
        return watchlist.contains(movieId);
    }

    // Check membership by numeric id
    public boolean inWatchlist(int id) {
        String movieId = parseMovieId(id);
        return watchlist.contains(movieId);
    }

    // Add a movie (by numeric id) to the watchlist and persist change
    public boolean addWatchlist(User user, int id) {
        String movieId = parseMovieId(id);
        Movie newMovie = new Movie(id);
        if (newMovie.getTitle() == null) {
            System.out.println("This film does not exist in the Movie List, please try again!");
            return false;
        }
        if (inWatchlist(user, movieId)) {
            System.out.println("This film " + newMovie.getTitle() + " is already in your Watchlist!");
            return false;
        }
        if (watchlist.add(movieId)) {
            update(user);
            System.out.println(movieId + " " + newMovie.getTitle() + " has been successfully added to your Watchlist!");
            return true;
        }
        return false;
    }

    // Remove by movie code string and persist change
    public boolean removeWatchlist(User user, String movieId) {
        Movie targetMovie = new Movie(Integer.parseInt(movieId.substring(1)));
        int movieIndex = watchlist.indexOf(movieId);
        if (movieIndex >= 0) {
            watchlist.remove(movieIndex);
            update(user);
            System.out.println(movieId + " " + targetMovie.getTitle() + " has been successfully removed from your Watchlist!");
            return true;
        }
        System.out.println("This movie is not in your Watchlist!");
        return false;
    }

    // Remove by numeric id and persist change
    public boolean removeWatchlist(User user, int id) {
        String movieId = parseMovieId(id);
        Movie targetMovie = new Movie(id);
        int movieIndex = watchlist.indexOf(movieId);
        if (movieIndex >= 0) {
            watchlist.remove(movieIndex);
            update(user);
            System.out.println(movieId + " " + targetMovie.getTitle() + " has been successfully removed from your Watchlist!");
            return true;
        }
        System.out.println("This movie is not in your Watchlist!");
        return false;
    }

    // Print the user's watchlist in a table layout
    public void showWatchlist(User user) {
        System.out.println();
        System.out.println("=================" + user.getUsername() + "'s Watchlist=================");
        System.out.println(String.format(rowFormat, "ID", "Title", "Genre", "Year", "Rating"));
        for (String movieId : watchlist) {
            Movie currentMovie = new Movie(Integer.parseInt(movieId.substring(1)));
            System.out.println("-> " + currentMovie.toString());
        }
        System.out.println();
    }

    // helper: convert numeric id to code string like "M001"
    private String parseMovieId(int id) {
        return String.format("M%03d", id);
    }

    @Override
    public String toString() {
        // Join codes with semicolon for CSV storage
        return String.join(";", watchlist);
    }

    // Persist the updated watchlist back to users.csv for the given user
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
                        + this.toString() + ","
                        + values[3];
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
