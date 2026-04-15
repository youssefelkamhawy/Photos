package photos.model;

import java.io.*;
import java.time.*;
import java.util.*;

/**
 * Represents a single photo within the application. Stores the file reference,
 * user-defined caption, tags, and the date extracted from the file's last
 * modified metadata. This class implements {@code Serializable} for data
 * persistence.
 *
 * * @author Youssef Elkamhawy
 */
public class Photo implements Serializable {

    /**
     * Serial version UID for maintaining compatibility during serialization.
     */
    private static final long serialVersionUID = 1L;

    /**
     * The physical file on disk associated with this photo object.
     */
    public File file;

    /**
     * A user-defined string describing the photo.
     */
    public String caption;

    /**
     * A collection of metadata tags (e.g., person, location) associated with
     * this photo.
     */
    public ArrayList<Tag> tags;

    /**
     * * The date of the photo, captured from the file's last modified
     * timestamp. Uses the modern {@link java.time.LocalDate} for search
     * compatibility in JDK 21.
     */
    public LocalDate date;

    /**
     * Constructs a new Photo object from a file. Automatically initializes an
     * empty caption and tag list, and extracts the date from the file's system
     * metadata.
     *
     * * @param file The image file to be added to the system.
     */
    public Photo(File file) {
        this.file = file;
        this.caption = "";
        this.tags = new ArrayList<>();

        // This captures the date from the file metadata automatically
        long lastModified = file.lastModified();
        this.date = Instant.ofEpochMilli(lastModified)
                .atZone(ZoneId.systemDefault())
                .toLocalDate();
    }
}
