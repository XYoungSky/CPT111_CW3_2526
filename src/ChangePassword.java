
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

// Advanced Features: Functionality for changing a user’s password.
public class ChangePassword {

    public static boolean change(User currentUser, Scanner scanner) {
        if (currentUser == null) {
            System.out.println("You are not logged in.");
            return false;
        }

        // Verify existing password
        if (!verifyOldPassword(currentUser, scanner)) {
            return false;
        }

        // Prompt for and validate the new password
        String newPassword = getValidNewPassword(scanner);
        if (newPassword == null) {
            return false;
        }

        if (newPassword.equals(currentUser.getPassword())) {
            System.out.println("New password cannot be the same as the old password.");
            return false;
        }

        // Set the new password on the user object and persist to CSV
        currentUser.setPassword(newPassword);
        update(currentUser);

        System.out.println("Changed successful! Please login again.");

        // Return true if the object was updated in memory
        return currentUser.getPassword().equals(newPassword);
    }

    // Prompt for the current password and verify identity; returns true if correct
    private static boolean verifyOldPassword(User currentUser, Scanner scanner) {
        System.out.print("Please enter old password: ");
        String oldPassword = scanner.nextLine().trim();
        if (!oldPassword.equals(currentUser.getPassword())) {
            System.out.println("Password Wrong! Please try again!");
            return false;
        }
        return true;
    }

    // Prompt for a new password, validate characters and confirmation.
    // Returns the new password if valid, otherwise null.
    private static String getValidNewPassword(Scanner scanner) {
        System.out.print("Please enter the password (at least 6 digits, including letters and numbers): ");
        String newPassword = scanner.nextLine().trim();

        // Validate that new password contains only letters and digits
        boolean valid = true;
        if (newPassword.length() < 6) {
            System.out.println("Password length cannot be less than 6 characters!");
            return null;
        }
        for (int i = 0; i < newPassword.length(); i++) {
            char c = newPassword.charAt(i);
            if (!((c >= 'A' && c <= 'Z')
                    || (c >= 'a' && c <= 'z')
                    || (c >= '0' && c <= '9'))) {
                valid = false;
                break;
            }
        }
        if (!valid) {
            System.out.println("Password can only contain letters and numbers!");
            return null;
        }

        System.out.print("Please confirm new password: ");
        String confirmPassword = scanner.nextLine().trim();
        if (!newPassword.equals(confirmPassword)) {
            System.out.println("Passwords do not match.");
            return null;
        }

        return newPassword;
    }

    // Update the user's password in the CSV file
    public static void update(User user) {
        // Read entire CSV into memory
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

        // Update the line that matches the username (skip header at index 0)
        for (int i = 1; i < lines.size(); i++) {
            String line = lines.get(i);
            String[] values = line.split(",", 4);
            if (values[0].equals(user.getUsername())) {
                // Rebuild the CSV row with the updated password
                String userLine = user.getUsername() + ","
                        + user.getPassword() + ","
                        + values[2] + ","
                        + values[3];

                lines.set(i, userLine);
                break;
            }
        }

        // Write all lines back to the CSV file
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
