package photos.app;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.*;
import javafx.collections.*;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import photos.model.*;

/**
 * Controller for the User Home screen. This class serves as the main hub for
 * non-admin users, allowing them to manage their albums (create, delete,
 * rename) and perform global searches across their entire photo collection by
 * tags or date ranges.
 *
 * * @author Youssef Elkamhawy
 */
public class UserHomeController {

    /**
     * Label displaying a welcome message with the current user's name.
     */
    @FXML
    private Label welcomeLabel;

    /**
     * ListView displaying the names and photo counts of the user's albums.
     */
    @FXML
    private ListView<String> albumListView;

    /**
     * TextField for inputting the name of a new album to be created.
     */
    @FXML
    private TextField albumNameField;

    /**
     * The User object currently logged into the application.
     */
    private User currentUser;

    /**
     * The master list of all users for cross-reference and persistence.
     */
    private ArrayList<User> allUsers;

    /**
     * Initializes the user home view with data for the logged-in user.
     *
     * * @param username The username of the user who just logged in.
     * @param users The global list of all registered users.
     */
    public void initUser(String username, ArrayList<User> users) {
        this.allUsers = users;
        for (User u : users) {
            if (u.username.equalsIgnoreCase(username)) {
                this.currentUser = u;
                break;
            }
        }
        if (currentUser != null) {
            welcomeLabel.setText(currentUser.username + "'s Albums");
            refreshList();
        }
    }

    /**
     * Synchronizes the UI ListView with the current user's album collection.
     * Updates the visible photo counts for each album.
     */
    private void refreshList() {
        ObservableList<String> obsList = FXCollections.observableArrayList();
        if (currentUser != null && currentUser.albums != null) {
            for (Album a : currentUser.albums) {
                obsList.add(a.name + " (" + a.photos.size() + " photos)");
            }
        }
        albumListView.setItems(obsList);
    }

    /**
     * Handles the creation of a new album. Validates that the name is unique
     * and not empty before saving.
     */
    @FXML
    public void handleCreateAlbum() {
        String name = albumNameField.getText().trim();
        if (name.isEmpty() || currentUser.albums.stream().anyMatch(a -> a.name.equalsIgnoreCase(name))) {
            new Alert(Alert.AlertType.ERROR, "Album name is empty or already exists!").show();
            return;
        }
        currentUser.albums.add(new Album(name));
        PersistenceManager.save(allUsers);
        refreshList();
        albumNameField.clear();
    }

    /**
     * Deletes the currently selected album from the user's collection.
     */
    @FXML
    public void handleDeleteAlbum() {
        int index = albumListView.getSelectionModel().getSelectedIndex();
        if (index >= 0) {
            currentUser.albums.remove(index);
            PersistenceManager.save(allUsers);
            refreshList();
        }
    }

    /**
     * Renames the selected album. Prompts the user for a new name via a
     * TextInputDialog.
     */
    @FXML
    public void handleRenameAlbum() {
        int index = albumListView.getSelectionModel().getSelectedIndex();
        if (index < 0) {
            return;
        }

        TextInputDialog dialog = new TextInputDialog(currentUser.albums.get(index).name);
        dialog.setHeaderText("Rename Album");
        Optional<String> result = dialog.showAndWait();
        if (result.isPresent() && !result.get().trim().isEmpty()) {
            currentUser.albums.get(index).name = result.get().trim();
            PersistenceManager.save(allUsers);
            refreshList();
        }
    }

    /**
     * Opens the selected album and transitions the view to the Album Content
     * View.
     *
     * * @throws IOException If the AlbumView FXML cannot be loaded.
     */
    @FXML
    public void handleOpenAlbum() throws IOException {
        int idx = albumListView.getSelectionModel().getSelectedIndex();
        if (idx < 0) {
            return;
        }
        FXMLLoader loader = new FXMLLoader(getClass().getResource("AlbumView.fxml"));
        App.scene.setRoot(loader.load());
        AlbumViewController controller = loader.getController();
        controller.initAlbum(currentUser.albums.get(idx), currentUser, allUsers);
    }

    /**
     * Searches for photos across all albums that match a specific tag type and
     * value. If matches are found, a new album is created to hold the results.
     */
    @FXML
    public void handleSearch() {
        TextInputDialog dialog = new TextInputDialog("person:name");
        dialog.setHeaderText("Search Tag (type:value)");
        Optional<String> result = dialog.showAndWait();
        if (result.isPresent() && result.get().contains(":")) {
            String[] query = result.get().split(":");
            ArrayList<Photo> results = new ArrayList<>();
            for (Album a : currentUser.albums) {
                for (Photo p : a.photos) {
                    for (Tag t : p.tags) {
                        if (t.name.equalsIgnoreCase(query[0].trim()) && t.value.equalsIgnoreCase(query[1].trim())) {
                            if (!results.contains(p)) {
                                results.add(p);
                            }
                        }
                    }
                }
            }
            createSearchAlbum(results, "Tag Search: " + result.get());
        }
    }

    /**
     * Searches for photos within a user-specified date range. Parses input
     * dates in MM/DD/YYYY format and creates a search results album.
     */
    @FXML
    public void handleDateSearch() {
        TextInputDialog startDialog = new TextInputDialog("01/01/2020");
        startDialog.setHeaderText("Enter Start Date (MM/DD/YYYY)");
        Optional<String> startRes = startDialog.showAndWait();

        TextInputDialog endDialog = new TextInputDialog("12/31/2026");
        endDialog.setHeaderText("Enter End Date (MM/DD/YYYY)");
        Optional<String> endRes = endDialog.showAndWait();

        if (startRes.isPresent() && endRes.isPresent()) {
            try {
                DateTimeFormatter f = DateTimeFormatter.ofPattern("MM/dd/yyyy");
                LocalDate start = LocalDate.parse(startRes.get(), f);
                LocalDate end = LocalDate.parse(endRes.get(), f);

                ArrayList<Photo> results = new ArrayList<>();
                for (Album a : currentUser.albums) {
                    for (Photo p : a.photos) {
                        if ((p.date.isAfter(start) || p.date.isEqual(start))
                                && (p.date.isBefore(end) || p.date.isEqual(end))) {
                            if (!results.contains(p)) {
                                results.add(p);
                            }
                        }
                    }
                }
                createSearchAlbum(results, "Date Search Results");
            } catch (Exception e) {
                new Alert(Alert.AlertType.ERROR, "Invalid date format! Use MM/DD/YYYY").show();
            }
        }
    }

    /**
     * Helper method to bundle search results into a new, persistent album.
     *
     * * @param results The list of photos matching the search criteria.
     * @param albumName The name to give the generated search album.
     */
    private void createSearchAlbum(ArrayList<Photo> results, String albumName) {
        if (!results.isEmpty()) {
            Album resAlbum = new Album(albumName);
            resAlbum.photos.addAll(results);
            currentUser.albums.add(resAlbum);
            PersistenceManager.save(allUsers);
            refreshList();
        } else {
            new Alert(Alert.AlertType.INFORMATION, "No matching photos found.").show();
        }
    }

    /**
     * Logs the current user out and returns to the login screen.
     *
     * * @throws IOException If the login FXML cannot be loaded.
     */
    @FXML
    public void handleLogout() throws IOException {
        App.setRoot("primary");
    }
}
