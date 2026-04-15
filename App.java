package photos.app;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.io.IOException;
import java.util.ArrayList;
import photos.model.*;

/**
 * The main entry point for the Photos application. This class handles the
 * JavaFX application lifecycle, including data initialization from persistence
 * storage, bootstrapping the default 'stock' user, and stage management.
 *
 * * @author Youssef Elkamhawy
 */
public class App extends Application {

    /**
     * The global scene used for switching between different FXML views.
     */
    public static Scene scene;

    /**
     * The master list of users loaded into memory for the duration of the
     * session.
     */
    public static ArrayList<User> userList;

    /**
     * Starts the JavaFX application. Loads user data from disk, ensures the
     * existence of a 'stock' user, and initializes the primary login screen.
     *
     * * @param stage The primary stage for this application.
     * @throws IOException If the primary FXML file cannot be loaded.
     */
    @Override
    public void start(Stage stage) throws IOException {
        // 1. Load data from disk
        userList = PersistenceManager.load();

        // 2. Check if stock user exists to satisfy project requirements
        boolean stockExists = false;
        for (User u : userList) {
            if (u.username.equalsIgnoreCase("stock")) {
                stockExists = true;
                break;
            }
        }

        // 3. Create stock user if starting with a fresh database
        if (!stockExists) {
            User stock = new User("stock");
            stock.albums.add(new Album("stock"));
            userList.add(stock);
            PersistenceManager.save(userList); // Persist the new stock user immediately
        }

        // 4. Load Login Screen (Primary View)
        scene = new Scene(loadFXML("primary"), 640, 480);
        stage.setScene(scene);
        stage.setTitle("Photo Application");
        stage.show();
    }

    /**
     * Called when the application is closing. Ensures that all in-memory
     * changes to the user list are saved to the persistence file before the
     * program terminates.
     */
    @Override
    public void stop() {
        // Final Save on Exit
        PersistenceManager.save(userList);
        System.out.println(">> Database saved on application close.");
    }

    /**
     * Switches the current root of the scene to a new FXML layout.
     *
     * * @param fxml The name of the FXML file (without extension) to load.
     * @throws IOException If the specified FXML file cannot be found or loaded.
     */
    public static void setRoot(String fxml) throws IOException {
        scene.setRoot(loadFXML(fxml));
    }

    /**
     * Helper method to create an FXMLLoader and load the Parent node from FXML.
     *
     * * @param fxml The name of the FXML file to load.
     * @return The Parent node of the loaded FXML hierarchy.
     * @throws IOException If the resource cannot be located or loaded.
     */
    private static Parent loadFXML(String fxml) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(App.class.getResource(fxml + ".fxml"));
        return fxmlLoader.load();
    }

    /**
     * Main method to launch the JavaFX application.
     *
     * * @param args Command line arguments.
     */
    public static void main(String[] args) {
        launch();
    }
}
