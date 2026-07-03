
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Scanner;

// Advanced Features: Functionality for creating a new user account.
public class NewUser {
    // Helper class for registering new users and validating input

    // Register a new user: collect username/password and save to CSV
    public static void register(Scanner scanner) {
        System.out.println("\n=== New user registration ===");

        String username = getValidUsername(scanner);
        String password = getValidPassword(scanner);

        // Save new user information
        saveNewUser(username, password);
    }

    // Prompt and validate username, return valid username
    private static String getValidUsername(Scanner scanner) {
        String username;
        while (true) {
            System.out.print("Please set username (3-20 characters, letters, numbers and underscore): ");
            username = scanner.nextLine().trim();

            if (username.length() < 3 || username.length() > 20) {
                System.out.println("Username length must be between 3-20 characters!");
                continue;
            }

            if (isUsernameExists(username)) {
                System.out.println("Username already exists, please use another one!");
                continue;
            }

            // Validate allowed characters
            boolean valid = true;
            for (int i = 0; i < username.length(); i++) {
                char c = username.charAt(i);
                if (!((c >= 'A' && c <= 'Z')
                        || (c >= 'a' && c <= 'z')
                        || (c >= '0' && c <= '9')
                        || c == '_')) {
                    valid = false;
                    break;
                }
            }

            if (!valid) {
                System.out.println("Username can only contain letters, numbers and underscore!");
                continue;
            }

            return username;
        }
    }

    // Prompt and validate password, return valid password
    private static String getValidPassword(Scanner scanner) {
        String password;
        while (true) {
            System.out.print("Please set the password (at least 6 characters, including letters and numbers): ");
            password = scanner.nextLine().trim();

            if (password.length() < 6) {
                System.out.println("Password length cannot be less than 6 characters!");
                continue;
            }

            boolean valid = true;
            for (int i = 0; i < password.length(); i++) {
                char c = password.charAt(i);
                if (!((c >= 'A' && c <= 'Z')
                        || (c >= 'a' && c <= 'z')
                        || (c >= '0' && c <= '9'))) {
                    valid = false;
                    break;
                }
            }

            if (!valid) {
                System.out.println("Password can only contain letters and numbers!");
                continue;
            }

            System.out.print("Please enter the password again to confirm: ");
            String confirmPassword = scanner.nextLine().trim();

            if (!password.equals(confirmPassword)) {
                System.out.println("The two passwords entered are inconsistent!");
                continue;
            }

            return password;
        }
    }

    // Save the new user to the CSV file
    private static void saveNewUser(String username, String password) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(User.USERS_FILE, true))) {
            String newUserLine = username + "," + password + ",,";
            writer.write(newUserLine);
            writer.newLine();
        } catch (Exception e) {
            System.out.println("Failed to save new user: " + e.getMessage());
        }
    }

    // Check whether username already exists
    private static boolean isUsernameExists(String username) {
        // Scan the users CSV file to see if the username is already taken
        try (BufferedReader reader = new BufferedReader(new FileReader(User.USERS_FILE))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] values = line.split(",");
                if (values.length > 0 && values[0].equals(username)) {
                    return true;
                }
            }
        } catch (IOException e) {
            System.out.println("Failed to check user name: " + e.getMessage());
        }
        return false;
    }

}
