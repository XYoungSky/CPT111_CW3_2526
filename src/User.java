
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class User {

    // CSV file used by the application
    public static final File USERS_FILE = new File("data/users.csv");

    // User properties and collections (raw CSV token lists)
    private String username;
    private String password;
    private ArrayList<String> watchlist;
    private ArrayList<String> history;

    // Use this private constructor for creating instance after successful auth
    private User(String username, String password) {
        this.username = username;
        this.password = password;
        // load watchlist and history for this user
        userDataUpdater(username);
    }

    // Authenticate credentials and return a User instance or null if failed
    public static User authenticate(String username, String password) {
        try (BufferedReader reader = new BufferedReader(new FileReader(USERS_FILE))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] values = line.split(",", 4);
                if (values[0].equals(username) && values[1].equals(password)) {
                    System.out.println("Login successful!");
                    return new User(username, password);
                }
            }
        } catch (IOException e) {
            System.out.println("Failed login: " + e.getMessage());
            return null;
        }
        System.out.println("Incorrect username or password. Please try again.");
        return null;
    }

    public String intIdToString(int id) {
        // Convert numeric id to string code like "M001"
        return String.format("M%03d", id);
    }

    // Getters
    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }

    // set new password
    public boolean setPassword(String newPwd) {
        // Update the in-memory password (saving to CSV handled elsewhere)
        this.password = newPwd;
        return true;
    }

    // for Watchlist class to use
    public List<String> getRawHistory() {
        userDataUpdater(this.username);
        // Return raw history token list (format: M###@timestamp ...)
        return this.history;
    }

    // for Watchlist class to use
    public List<String> getRawWatchlist() {
        userDataUpdater(this.username);
        // Return raw watchlist token list (format: M### ...)
        return this.watchlist;
    }

    // Load user data (watchlist and history) from CSV into memory
    private void userDataUpdater(String username) {
        try (BufferedReader reader = new BufferedReader(new FileReader(USERS_FILE))) {
            // skip header
            reader.readLine();
            String line = reader.readLine();
            while (line != null) {
                String[] values = line.split(",", 4);
                if (values[0].equals(username)) {
                    this.username = values[0];
                    this.password = values[1];

                    if (values.length > 2 && values[2] != null && !values[2].isEmpty()) {
                        this.watchlist = new ArrayList<>(Arrays.asList(values[2].split(";")));
                    } else {
                        this.watchlist = new ArrayList<>();
                    }
                    // handle history (values[3]) safely
                    if (values.length > 3 && values[3] != null && !values[3].isEmpty()) {
                        this.history = new ArrayList<>(Arrays.asList(values[3].split(";")));
                    } else {
                        this.history = new ArrayList<>();
                    }
                    break;
                }
                line = reader.readLine();
            }
        } catch (IOException ioe) {
            System.out.println(ioe.getMessage());
        }
    }
}
