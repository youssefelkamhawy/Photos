package photos.app;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.image.*;
import javafx.stage.FileChooser;
import javafx.geometry.*;
import photos.model.*;
import java.io.*;
import java.util.*;

/**
 * Controller for the Album Content View. Manages the display of photos within
 * an album, including adding, removing, moving, and editing photo metadata
 * (captions and tags).
 *
 * * @author Youssef Elkamhawy
 */
public class AlbumViewController {

    /**
     * Label displaying the name of the current album.
     */
    @FXML
    private Label albumTitleLabel;

    /**
     * Grid container for displaying photo thumbnails and captions.
     */
    @FXML
    private TilePane photoGrid;

    /**
     * The current album being viewed.
     */
    private Album currentAlbum;

    /**
     * The currently logged-in user.
     */
    private User currentUser;

    /**
     * The master list of all users for persistence updates.
     */
    private ArrayList<User> allUsers;

    /**
     * The photo currently selected by the user in the grid.
     */
    private Photo selectedPhoto = null;

    /**
     * Initializes the album view with the necessary data.
     *
     * * @param album The album to display.
     * @param user The current user.
     * @param allUsers The master list of users.
     */
    public void initAlbum(Album album, User user, ArrayList<User> allUsers) {
        this.currentAlbum = album;
        this.currentUser = user;
        this.allUsers = allUsers;
        albumTitleLabel.setText("Album: " + album.name);
        refreshPhotoGrid();
    }

    /**
     * Rebuilds the photo grid UI by iterating through the photos in the album.
     * Handles thumbnail loading and selection highlighting.
     */
    private void refreshPhotoGrid() {
        photoGrid.getChildren().clear();
        for (Photo p : currentAlbum.photos) {
            VBox frame = new VBox(5);
            frame.setAlignment(Pos.CENTER);
            frame.setPadding(new Insets(10));
            frame.setStyle("-fx-border-color: lightgray; -fx-border-width: 1;");

            if (p.file != null && p.file.exists()) {
                ImageView iv = new ImageView(new Image(p.file.toURI().toString()));
                iv.setFitWidth(100);
                iv.setPreserveRatio(true);
                frame.getChildren().add(iv);
            }

            frame.getChildren().add(new Label(p.caption.isEmpty() ? "No Caption" : p.caption));

            frame.setOnMouseClicked(e -> {
                selectedPhoto = p;
                photoGrid.getChildren().forEach(n -> n.setStyle("-fx-border-color: lightgray;"));
                frame.setStyle("-fx-border-color: #3498db; -fx-border-width: 3;");
            });
            photoGrid.getChildren().add(frame);
        }
    }

    /**
     * Opens a file chooser to add a new photo to the current album. Creates a
     * new Photo object and updates persistence.
     */
    @FXML
    public void handleAddPhoto() {
        File file = new FileChooser().showOpenDialog(null);
        if (file != null) {
            currentAlbum.photos.add(new Photo(file));
            PersistenceManager.save(allUsers);
            refreshPhotoGrid();
        }
    }

    /**
     * Handles adding a tag to the selected photo. Prompts user for tag type
     * (person/location) and tag value.
     */
    @FXML
    public void handleAddTag() {
        if (selectedPhoto == null) {
            return;
        }

        List<String> types = Arrays.asList("person", "location");
        ChoiceDialog<String> dialog = new ChoiceDialog<>("person", types);
        Optional<String> type = dialog.showAndWait();
        if (type.isPresent()) {
            TextInputDialog valDialog = new TextInputDialog();
            valDialog.setHeaderText("Value for " + type.get());
            Optional<String> val = valDialog.showAndWait();
            if (val.isPresent() && !val.get().trim().isEmpty()) {
                selectedPhoto.tags.add(new Tag(type.get(), val.get().trim()));
                PersistenceManager.save(allUsers);
            }
        }
    }

    /**
     * Moves the selected photo to another album belonging to the current user.
     * Maintains reference integrity by moving the object rather than copying
     * it.
     */
    @FXML
    public void handleMovePhoto() {
        if (selectedPhoto == null || currentUser.albums.size() < 2) {
            return;
        }

        ChoiceDialog<Album> dialog = new ChoiceDialog<>(currentUser.albums.get(0), currentUser.albums);
        dialog.setHeaderText("Move photo to which album?");
        Optional<Album> dest = dialog.showAndWait();
        if (dest.isPresent() && dest.get() != currentAlbum) {
            dest.get().photos.add(selectedPhoto);
            currentAlbum.photos.remove(selectedPhoto);
            PersistenceManager.save(allUsers);
            refreshPhotoGrid();
        }
    }

    /**
     * Launches the slideshow view starting from the selected photo.
     *
     * * @throws IOException If the Slideshow FXML cannot be loaded.
     */
    @FXML
    public void handleSlideshow() throws IOException {
        if (currentAlbum.photos.isEmpty()) {
            return;
        }

        FXMLLoader loader = new FXMLLoader(getClass().getResource("/photos/app/Slideshow.fxml"));
        App.scene.setRoot(loader.load());

        SlideshowController controller = loader.getController();
        int startIdx = (selectedPhoto != null) ? currentAlbum.photos.indexOf(selectedPhoto) : 0;
        if (startIdx < 0) {
            startIdx = 0;
        }

        controller.init(currentAlbum.photos, startIdx, currentUser, allUsers, currentAlbum);
    }

    /**
     * Returns the user to the User Home screen.
     *
     * * @throws IOException If the UserHome FXML cannot be loaded.
     */
    @FXML
    public void handleBack() throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("UserHome.fxml"));
        App.scene.setRoot(loader.load());
        UserHomeController controller = loader.getController();
        controller.initUser(currentUser.username, allUsers);
    }

    /**
     * Removes the selected photo from the current album.
     */
    @FXML
    public void handleRemovePhoto() {
        if (selectedPhoto == null) {
            return;
        }
        currentAlbum.photos.remove(selectedPhoto);
        PersistenceManager.save(allUsers);
        refreshPhotoGrid();
    }

    /**
     * Opens a dialog to edit the caption of the selected photo. Updates
     * persistence upon completion.
     */
    @FXML
    public void handleEditCaption() {
        if (selectedPhoto == null) {
            return;
        }
        TextInputDialog d = new TextInputDialog(selectedPhoto.caption);
        d.showAndWait().ifPresent(c -> {
            selectedPhoto.caption = c;
            PersistenceManager.save(allUsers);
            refreshPhotoGrid();
        });
    }
}
