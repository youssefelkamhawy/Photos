package photos.model;

import java.io.Serializable;
import java.util.ArrayList;

/**
 * Represents a user in the Photos application. Each user is identified by a
 * unique username and maintains their own collection of photo albums. This
 * class implements {@code Serializable} to ensure that user data and their
 * associated albums are persisted across sessions.
 *
 * * @author Youssef Elkamhawy
 */
public class User implements Serializable {

    /**
     * * Serial version UID for maintaining compatibility during serialization.
     */
    private static final long serialVersionUID = 1L;

    /**
     * * The unique identifier/username for the user.
     */
    public String username;

    /**
     * * The list of albums owned by this user.
     */
    public ArrayList<Album> albums = new ArrayList<>();

    /**
     * Constructs a new User with the specified username.
     *
     * * @param username The unique name assigned to the user.
     */
    public User(String username) {
        this.username = username;
    }

    /**
     * Returns the username of the user. Often used for displaying the user in
     * the Admin list view.
     *
     * * @return The username of this user.
     */
    @Override
    public String toString() {
        return username;
    }
}
