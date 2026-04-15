package photos.app;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import java.io.IOException;
import java.util.ArrayList;
import photos.model.*;

/**
 * Controller for the Slideshow view. This class provides functionality to cycle
 * through photos within an album in a full-view format, supporting forward and
 * backward navigation.
 *
 * * @author Youssef Elkamhawy
 */
public class SlideshowController {

    /**
     * The ImageView where the current photo is rendered.
     */
    @FXML
    private ImageView displayArea;

    /**
     * Label to display the caption of the current photo in the slideshow.
     */
    @FXML
    private Label photoInfoLabel;

    /**
     * The list of photos in the current album.
     */
    private ArrayList<Photo> photoList;

    /**
     * The index of the photo currently being displayed.
     */
    private int currentIndex;

    /**
     * The current logged-in user.
     */
    private User currentUser;

    /**
     * The master list of all users for state persistence.
     */
    private ArrayList<User> allUsers;

    /**
     * The album from which the slideshow was launched.
     */
    private Album currentAlbum;

    /**
     * Initializes the slideshow with a list of photos and a starting position.
     *
     * * @param photos The list of photos to display in the slideshow.
     * @param startIndex The index of the photo to show first.
     * @param user The current user viewing the slideshow.
     * @param allUsers The global list of users for navigation state.
     * @param album The source album for the photos.
     */
    public void init(ArrayList<Photo> photos, int startIndex, User user, ArrayList<User> allUsers, Album album) {
        this.photoList = photos;
        this.currentIndex = startIndex;
        this.currentUser = user;
        this.allUsers = allUsers;
        this.currentAlbum = album;
        displayPhoto();
    }

    /**
     * Updates the UI to display the photo at the current index. Handles image
     * loading and caption updates.
     */
    private void displayPhoto() {
        if (photoList == null || photoList.isEmpty()) {
            return;
        }
        Photo p = photoList.get(currentIndex);
        if (p.file != null && p.file.exists()) {
            displayArea.setImage(new Image(p.file.toURI().toString()));
            if (photoInfoLabel != null) {
                photoInfoLabel.setText(p.caption.isEmpty() ? "No Caption" : p.caption);
            }
        }
    }

    /**
     * Advances the slideshow to the next photo in the list. Prevents navigation
     * beyond the final photo.
     */
    @FXML
    public void handleNext() {
        if (photoList != null && currentIndex < photoList.size() - 1) {
            currentIndex++;
            displayPhoto();
        }
    }

    /**
     * Moves the slideshow back to the previous photo in the list. Prevents
     * navigation before the first photo.
     */
    @FXML
    public void handlePrev() {
        if (photoList != null && currentIndex > 0) {
            currentIndex--;
            displayPhoto();
        }
    }

    /**
     * Exits the slideshow and returns the user to the Album View.
     *
     * * @throws IOException If the AlbumView FXML cannot be loaded.
     */
    @FXML
    public void handleBack() throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("AlbumView.fxml"));
        App.scene.setRoot(loader.load());
        AlbumViewController controller = loader.getController();
        controller.initAlbum(currentAlbum, currentUser, allUsers);
    }
}
