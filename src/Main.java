
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Scanner;

public class Main {

    // Scanner used for reading user input from console
    private final static Scanner scanner = new Scanner(System.in);
    // Currently logged-in user (null when not logged in)
    private static User currentUser = null;
    // Active watchlist for the current user
    private static Watchlist currentWatchlist = null;
    // Watching history for the current user
    private static History currentHistory = null;

    // Map of all movies loaded from CSV (key: movie code string)
    private final static HashMap<String, Movie> ALLMOVIES = loadAllMovies();

    public static void main(String[] args) {
        System.out.println("================= WELCOME TO THE MOVIES =================");

        while (true) {
            if (currentUser == null) {
                showLoginMenu();
                int loginChoice = getValidChoice(1, 3);
                handleLoginMenuChoice(loginChoice);
            } else {
                showMainMenu();
                int mainChoice = getValidChoice(1, 6);
                handleMainMenuChoice(mainChoice);
            }
        }
    }

    // Load all movie information
    private static HashMap<String, Movie> loadAllMovies() {
        // Read movies.csv and construct Movie objects mapped by movie code
        HashMap<String, Movie> moviesMap = new HashMap<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(Movie.MOVIES_FILE))) {
            reader.readLine();
            String line;
            while ((line = reader.readLine()) != null) {
                String[] values = line.split(",");
                // Extract numeric id from code like "M023" and create Movie
                int id = Integer.parseInt(values[0].substring(1, 4));
                Movie movie = new Movie(id);
                moviesMap.put(values[0], movie);
            }
        } catch (IOException e) {
            System.out.println("Failed to load movies: " + e.getMessage());
        }
        return moviesMap;
    }

    // To show the login menu
    private static void showLoginMenu() {
        // Print login and registration options
        System.out.println("================= Login Menu =================");
        System.out.println("  1) Login");
        System.out.println("  2) User Registration");
        System.out.println("  3) Exit");
        System.out.print("Select an option (1-3): ");
    }

    // Login menu choice
    private static void handleLoginMenuChoice(int choice) {
        // Dispatch the selected login-menu action
        switch (choice) {
            case 1 ->
                login();
            case 2 ->
                NewUser.register(scanner);
            case 3 -> {
                System.out.println("Thank you for using our application!");
                System.exit(0);
            }
        }
    }

    // To show the main menu
    private static void showMainMenu() {
        // Display main options for a logged-in user
        System.out.println("\n================= Main Menu =================");
        System.out.println("User: " + currentUser.getUsername());
        System.out.println("---------------------------------------------");
        System.out.println("  1) Browse all movies");
        System.out.println("  2) Manage my watchlist");
        System.out.println("  3) Manage my history");
        System.out.println("  4) Get movie recommendations");
        System.out.println("  5) Change password");
        System.out.println("  6) Logout");
        System.out.print("Select an option (1-6): ");
    }

    // To choice from the main menu
    private static void handleMainMenuChoice(int choice) {
        // Route the chosen main-menu action to the corresponding method
        switch (choice) {
            case 1 ->
                Movie.browseMovies();
            case 2 ->
                manageWatchlistMenu();
            case 3 ->
                manageHistoryMenu();
            case 4 ->
                showRecommendations();
            case 5 ->
                changePassword();
            case 6 -> {
                currentUser = null;
                System.out.println("Logout successful!");
            }
        }
    }

    private static void manageWatchlistMenu() {
        // Loop for watchlist-related actions (view/add/remove)
        while (true) {
            System.out.println("\n============= Watchlist Management =============");
            System.out.println("  1) View my watchlist");
            System.out.println("  2) Add movie to watchlist");
            System.out.println("  3) Remove movie from watchlist");
            System.out.println("  4) Return to main menu");
            System.out.print("Select an option (1-4): ");

            int choice = getValidChoice(1, 4);
            switch (choice) {
                case 1 ->
                    currentWatchlist.showWatchlist(currentUser);
                case 2 -> {
                    Movie.browseMovies();
                    addToWatchlist();
                }
                case 3 -> {
                    currentWatchlist.showWatchlist(currentUser);
                    removeFromWatchlist();
                }
                case 4 -> {
                    return;
                }
            }
        }
    }

    private static void manageHistoryMenu() {
        // Loop for history-related actions (view/mark/delete)
        while (true) {
            System.out.println("\n============= History Management =============");
            System.out.println("  1) View watching history");
            System.out.println("  2) Mark movie as watched");
            System.out.println("  3) Delete movie from history");
            System.out.println("  4) Return to main menu");
            System.out.print("Select an option (1-4): ");

            int choice = getValidChoice(1, 4);
            switch (choice) {
                case 1 ->
                    currentHistory.showHistory(currentUser);
                case 2 -> {
                    Movie.browseMovies();
                    markAsWatched();
                }
                case 3 -> {
                    currentHistory.showHistory(currentUser);
                    deleteFromHistory();
                }
                case 4 -> {
                    return;
                }
            }
        }
    }

    // User login
    private static void login() {
        // Prompt for credentials and authenticate against users.csv
        System.out.println("Please input your username: ");
        String username = scanner.nextLine().trim();
        System.out.println("Please input your password: ");
        String password = scanner.nextLine().trim();

        currentUser = User.authenticate(username, password);
        if (currentUser != null) {
            currentWatchlist = new Watchlist(currentUser);
            currentHistory = new History(currentUser, currentWatchlist);
        }
    }

    private static void changePassword() {
        // Delegate password change to ChangePassword helper
        boolean ok = ChangePassword.change(currentUser, scanner);
        if (ok) {
            currentUser = null;
        }
    }

    // To add movie to the watchlist
    private static void addToWatchlist() {
        // Read an integer id and add the corresponding movie to watchlist
        System.out.print("Please enter the movie ID to add: ");

        try {
            int input = scanner.nextInt();
            currentWatchlist.addWatchlist(currentUser, input);
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }

    // To remove the movie from your watchlist
    private static void removeFromWatchlist() {
        // Read id and remove from current user's watchlist
        System.out.print("Please enter the movie ID to be removed: ");

        try {
            int input = scanner.nextInt();
            currentWatchlist.removeWatchlist(currentUser, input);
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }

    // Mark movie as watched
    private static void markAsWatched() {
        // Read id and add to user's history
        System.out.print("Please enter the movie ID to mark as watched: ");

        try {
            int input = scanner.nextInt();
            currentHistory.addHistory(currentUser, input);
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }

    // function to delete movie from history
    private static void deleteFromHistory() {
        // Read id and remove movie from user's history
        System.out.print("Please enter the movie ID to delete from history: ");

        try {
            int input = scanner.nextInt();
            currentHistory.removeHistory(currentUser, input);
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }

    // Show movie recommendations
    private static void showRecommendations() {
        // Let user pick a recommendation strategy and show results
        System.out.println("\n================ Recommendation Menu ================");
        System.out.println("  1) Based on viewing history (preferred genre & rating)");
        System.out.println("  2) Highest rated unwatched movies");
        System.out.println("  3) Most recent unwatched movies (year then rating)");
        System.out.println("  4) Filter by a specific genre");
        System.out.print("Select a strategy (1-4): ");

        int strategy = getValidChoice(1, 4);    // Recommendation strategy chosen
        String specificGenre = null;
        // If filtering by genre, ask for the genre
        if (strategy == 4) {

            System.out.println("\nSelect a genre to focus on:");
            System.out.println(String.format("  %-2d) %-11s %-2d) %-11s %-2d) %-11s", 1, "Action", 6, "Drama", 11, "Romance"));
            System.out.println(String.format("  %-2d) %-11s %-2d) %-11s %-2d) %-11s", 2, "Animation", 7, "Fantasy", 12, "Sci-Fi"));
            System.out.println(String.format("  %-2d) %-11s %-2d) %-11s %-2d) %-11s", 3, "Biography", 8, "Horror", 13, "Sport"));
            System.out.println(String.format("  %-2d) %-11s %-2d) %-11s %-2d) %-11s", 4, "Comedy", 9, "Mystery", 14, "Thriller"));
            System.out.println(String.format("  %-2d) %-11s %-2d) %-11s %-2d) %-11s", 5, "Crime", 10, "Musical", 15, "War"));
            specificGenre = switch (getValidChoice(1, 15)) {
                case 1 ->
                    "Action";
                case 2 ->
                    "Animation";
                case 3 ->
                    "Biography";
                case 4 ->
                    "Comedy";
                case 5 ->
                    "Crime";
                case 6 ->
                    "Drama";
                case 7 ->
                    "Fantasy";
                case 8 ->
                    "Horror";
                case 9 ->
                    "Mystery";
                case 10 ->
                    "Musical";
                case 11 ->
                    "Romance";
                case 12 ->
                    "Sci-Fi";
                case 13 ->
                    "Sport";
                case 14 ->
                    "Thriller";
                case 15 ->
                    "War";
                default ->
                    null;
            };
        }

        System.out.print("Please input the number of movies to recommend(max: 20): ");
        int n = getValidChoice(1, 20);

        // Get recommendations from RecommendationEngine
        RecommendationEngine engine = new RecommendationEngine();
        List<Movie> recommendations = engine.getRecommendations(currentUser, n, ALLMOVIES, strategy, specificGenre);

        // ensure not empty
        if (recommendations.isEmpty()) {
            System.out.println("Failed to find a suitable recommended movie");
            return;
        }

        System.out.println("\nMovies Recommendations:");
        int i;
        for (i = 0; i < recommendations.size(); i++) {
            System.out.println(String.format("  %-2d) %s", (i + 1), recommendations.get(i).toString()));
        }
        System.out.println("Found " + i + " movie(s) you may be interested in!");
        System.out.println();
    }

    private static int getValidChoice(int min, int max) {
        // Read and validate integer input within [min, max]
        int choice;
        while (true) {
            try {
                choice = Integer.parseInt(scanner.nextLine().trim());
                if (choice >= min && choice <= max) {
                    break;
                } else {
                    System.out.println("Invalid choice! Range: " + min + " and " + max);
                }
            } catch (NumberFormatException e) {
                System.out.println("Please input a number between " + min + " and " + max);
            }
        }
        return choice;
    }
}
