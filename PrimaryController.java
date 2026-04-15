package photos.app;

import java.io.IOException;
import java.util.ArrayList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Alert;
import javafx.scene.control.TextField;
import photos.model.PersistenceManager;
import photos.model.User;

/**
 * Controller for the Primary Login screen. This class handles user
 * authentication and redirects the application to either the Admin Dashboard or
 * the User Home screen based on the input credentials. It also manages the
 * initial data synchronization between persistence and the global application
 * state.
 *
 * * @author Youssef Elkamhawy
 */
public class PrimaryController {

    /**
     * TextField where the user enters their username for authentication.
     */
    @FXML
    private TextField usernameField;

    /**
     * Handles the login button action. Validates input, checks for the 'admin'
     * keyword, or verifies the existence of a regular user in the system. Loads
     * the appropriate FXML view upon success.
     *
     * * @throws IOException If there is an error loading the subsequent FXML
     * views.
     */
    @FXML
    private void handleLogin() throws IOException {
        String username = usernameField.getText().trim();

        if (username.isEmpty()) {
            new Alert(Alert.AlertType.ERROR, "Please enter a username.").show();
            return;
        }

        // 1. Load users from disk using the central list in App
        ArrayList<User> users = PersistenceManager.load();
        App.userList = users; // Keep the global list in sync

        // 2. Admin Check
        if (username.equalsIgnoreCase("admin")) {
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("Admin.fxml"));
                App.scene.setRoot(loader.load());

                // Initialize AdminController with the shared user list
                AdminController controller = loader.getController();
                controller.initAdmin(users);
                return;
            } catch (Exception e) {
                e.printStackTrace();
                new Alert(Alert.AlertType.ERROR, "Could not load Admin.fxml!").show();
                return;
            }
        }

        // 3. Regular User Check
        User foundUser = null;
        for (User u : users) {
            if (u.username.equalsIgnoreCase(username)) {
                foundUser = u;
                break;
            }
        }

        if (foundUser != null) {
            try {
                // Load UserHome view for valid regular users
                FXMLLoader loader = new FXMLLoader(getClass().getResource("UserHome.fxml"));
                App.scene.setRoot(loader.load());

                // Pass user data to the UserHomeController
                UserHomeController controller = loader.getController();
                controller.initUser(username, users);

            } catch (Exception e) {
                e.printStackTrace();
                System.out.println("Path attempted: " + getClass().getResource("UserHome.fxml"));
                new Alert(Alert.AlertType.ERROR, "Error loading UserHome.fxml. Ensure it is in the correct resources folder!").show();
            }
        } else {
            new Alert(Alert.AlertType.ERROR, "User \"" + username + "\" not found!").show();
        }
    }
}
