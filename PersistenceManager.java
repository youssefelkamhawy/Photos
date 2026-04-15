package photos.model;

import java.io.*;
import java.util.ArrayList;

/**
 * Utility class responsible for the serialization and deserialization of
 * application data. This class ensures that all user data, albums, photos, and
 * tags are persistently stored on disk, satisfying the "Safe Quit" and
 * "Persistence" requirements. Data is stored in a binary format within a local
 * .dat file.
 *
 * * @author Youssef Elkamhawy
 */
public class PersistenceManager {

    /**
     * The file path where the application data is saved. The file is stored in
     * the project root directory.
     */
    private static final String SAVE_PATH = "users.dat";

    /**
     * Serializes the current list of users and saves it to the local disk. This
     * method uses an ObjectOutputStream to write the entire user hierarchy.
     *
     * * @param users The ArrayList of User objects to be saved.
     */
    public static void save(ArrayList<User> users) {
        if (users == null) {
            return;
        }

        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(SAVE_PATH))) {
            oos.writeObject(users);
            System.out.println(">> SUCCESS: Data successfully saved to " + SAVE_PATH);
        } catch (IOException e) {
            System.err.println(">> ERROR: Failed to save data!");
            e.printStackTrace();
        }
    }

    /**
     * Deserializes the user list from the local disk. If no save file exists,
     * it initializes and returns a fresh ArrayList.
     *
     * * @return An ArrayList of User objects loaded from the save file.
     */
    @SuppressWarnings("unchecked")
    public static ArrayList<User> load() {
        File file = new File(SAVE_PATH);
        if (!file.exists()) {
            System.out.println(">> INFO: No save file found. Starting fresh.");
            return new ArrayList<>();
        }

        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
            // Suppress warnings for casting deserialized object to ArrayList<User>
            ArrayList<User> users = (ArrayList<User>) ois.readObject();
            System.out.println(">> SUCCESS: Data loaded. User count: " + users.size());
            return users;
        } catch (Exception e) {
            System.err.println(">> ERROR: Failed to load data!");
            e.printStackTrace();
            return new ArrayList<>();
        }
    }
}
