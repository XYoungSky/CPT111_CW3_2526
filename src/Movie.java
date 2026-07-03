
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;

public class Movie {

    // CSV file used by the application
    public static final File MOVIES_FILE = new File("data/movies.csv");

    // Movie fields
    private int id;
    private String title;
    private String genre;
    private String year;
    private double rating;

    public Movie(int id) {
        // Load movie details by numeric id from the CSV file
        try (BufferedReader reader = new BufferedReader(new FileReader(MOVIES_FILE))) {
            // skip header
            reader.readLine();
            String line = reader.readLine();
            // use while loop to find the movie with the given id
            while (line != null) {
                String[] values = line.split(",");
                int parsedId = Integer.parseInt(values[0].substring(1, 4));
                if (parsedId == id) {
                    this.id = parsedId;
                    this.title = values[1];
                    this.genre = values[2];
                    this.year = values[3];
                    this.rating = Double.parseDouble(values[4]);
                    break;
                }
                line = reader.readLine();
            }
        } catch (IOException ioe) {
            System.out.println(ioe.getMessage());
        }
    }

    public Movie(String title) {
        // Load movie details by title from the CSV file
        try (BufferedReader reader = new BufferedReader(new FileReader(MOVIES_FILE))) {
            // skip header
            reader.readLine();
            String line = reader.readLine();
            while (line != null) {
                String[] values = line.split(",");
                if (values[1].equals(title)) {
                    this.id = Integer.parseInt(values[0].substring(1, 4));
                    this.title = values[1];
                    this.genre = values[2];
                    this.year = values[3];
                    this.rating = Double.parseDouble(values[4]);
                    break;
                }
                line = reader.readLine();
            }
        } catch (IOException ioe) {
            System.out.println(ioe.getMessage());
        }
    }

    // some functional getters
    public int getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getGenre() {
        return genre;
    }

    public String getYear() {
        return year;
    }

    public double getRating() {
        return rating;
    }

    @Override
    public String toString() {
        // Format movie details as a single table row for display
        final String rowFormat = "%-3s | %-50s | %-15s | %-6s | %-6s";
        return String.format(rowFormat,
                getId(), getTitle(), getGenre(), getYear(), getRating());
    }

    public static void browseMovies() {
        // Print all movies in a table format read from the CSV file
        final String rowFormat = "%-3s | %-50s | %-15s | %-6s | %-6s";
        System.out.println();
        System.out.println("Here is the movie list:");
        try (BufferedReader reader = new BufferedReader(new FileReader(MOVIES_FILE))) {
            // skip header
            reader.readLine();
            String line;
            System.out.println(String.format(rowFormat, "ID", "Title", "Genre", "Year", "Rating"));
            while ((line = reader.readLine()) != null) {
                Movie movie = new Movie(Integer.parseInt(line.substring(1, 4)));
                System.out.println(movie.toString());
            }
        } catch (IOException ioe) {
            System.out.println(ioe.getMessage());
        }
        System.out.println();
    }
}
