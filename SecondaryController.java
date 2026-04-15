package photos.app;

import java.io.IOException;
import javafx.fxml.FXML;

/**
 * Controller for the Secondary view of the application. This class handles
 * simple navigation logic, primarily facilitating the transition back to the
 * primary login screen.
 *
 * * @author Youssef Elkamhawy
 */
public class SecondaryController {

    /**
     * Handles the transition back to the primary (login) screen.
     *
     * * @throws IOException If the primary FXML file cannot be found or
     * loaded.
     */
    @FXML
    private void switchToPrimary() throws IOException {
        App.setRoot("primary");
    }
}
