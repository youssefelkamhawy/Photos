package photos.app;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import photos.model.*;
import java.io.IOException;
import java.util.ArrayList;

/**
 * Controller for the Admin Dashboard. Provides functionality for the
 * administrator to list, add, and delete users. Ensures data persistence by
 * saving changes to the data file after modifications.
 *
 * * @author Youssef Elkamhawy
 */
public class AdminController {

    /**
     * ListView to display the usernames of all existing users.
     */
    @FXML
    private ListView<String> userListView;

    /**
     * TextField for inputting a new username to be added to the system.
     */
    @FXML
    private TextField newUsernameField;

    /**
     * The master list of users passed from the primary login controller.
     */
    private ArrayList<User> users;

    /**
     * The observable list used to bind the users data to the ListView UI.
     */
    private ObservableList<String> obsList;

    /**
     * Initializes the Admin controller with the user data. This method is
     * called by the PrimaryController upon successful admin login.
     *
     * * @param users The list of all users in the application.
     */
    public void initAdmin(ArrayList<User> users) {
        this.users = users;
        refreshList();
    }

    /**
     * Updates the UI ListView to reflect the current state of the users
     * ArrayList. Synchronizes the data model with the visible interface.
     */
    private void refreshList() {
        obsList = FXCollections.observableArrayList();
        if (users != null) {
            for (User u : users) {
                obsList.add(u.username);
            }
        }
        userListView.setItems(obsList);
    }

    /**
     * Handles the event for adding a new user to the system. Validates that the
     * name is not empty and that the user does not already exist. Saves the
     * updated list to persistence storage.
     *
     * * @throws IOException If there is an error during the saving process.
     */
    @FXML
    private void addUser() throws IOException {
        String name = newUsernameField.getText().trim();
        if (name.isEmpty()) {
            return;
        }

        // Check for duplicates
        for (User u : users) {
            if (u.username.equalsIgnoreCase(name)) {
                new Alert(Alert.AlertType.ERROR, "User already exists!").show();
                return;
            }
        }

        // Add to model and UI
        users.add(new User(name));
        obsList.add(name);
        newUsernameField.clear();

        // Save to users.dat
        PersistenceManager.save(users);
    }

    /**
     * Handles the event for deleting the currently selected user from the list.
     * Prevents the deletion of the 'stock' and 'admin' accounts to maintain
     * system integrity. Saves the updated list to persistence storage.
     *
     * * @throws IOException If there is an error during the saving process.
     */
    @FXML
    private void deleteUser() throws IOException {
        String selected = userListView.getSelectionModel().getSelectedItem();

        // Prevent deleting stock or admin accounts per requirements
        if (selected == null || selected.equalsIgnoreCase("stock") || selected.equalsIgnoreCase("admin")) {
            new Alert(Alert.AlertType.WARNING, "Cannot delete this user!").show();
            return;
        }

        users.removeIf(u -> u.username.equals(selected));
        obsList.remove(selected);

        // Save changes
        PersistenceManager.save(users);
    }

    /**
     * Returns the administrator to the login screen.
     *
     * * @throws IOException If the FXML for the login screen cannot be loaded.
     */
    @FXML
    private void handleLogout() throws IOException {
        // Go back to Login
        App.setRoot("primary");
    }
}
