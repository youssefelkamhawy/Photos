package photos.model;

import java.io.Serializable;
import java.util.ArrayList;

/**
 * Represents an album in the photo management system. An album is a named
 * collection that holds references to Photo objects. This class implements
 * {@code Serializable} to allow albums to be saved and loaded from disk.
 *
 * * @author Youssef Elkamhawy`
 */
public class Album implements Serializable {

    /**
     * * Serial version UID for maintaining compatibility during serialization.
     */
    private static final long serialVersionUID = 1L;

    /**
     * * The name of the album.
     */
    public String name;

    /**
     * * The list of photos contained within this album.
     */
    public ArrayList<Photo> photos = new ArrayList<>();

    /**
     * Constructs a new Album with the specified name.
     *
     * * @param name The unique name of the album.
     */
    public Album(String name) {
        this.name = name;
    }

    /**
     * Returns the name of the album. Used by JavaFX components like
     * ChoiceDialog to display the album name.
     *
     * * @return The name of the album.
     */
    @Override
    public String toString() {
        return name;
    }
}
