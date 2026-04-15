package photos.model;

import java.io.Serializable;

/**
 * Represents a metadata tag associated with a photo. A tag consists of a name
 * (type) and a value (for example: "location":"New Brunswick"). This class
 * implements {@code Serializable} for persistence and provides custom equality
 * logic for case-insensitive searching.
 *
 * * @author Youssef Elkamhawy
 */
public class Tag implements Serializable {

    /**
     * Serial version UID for maintaining compatibility during serialization.
     */
    private static final long serialVersionUID = 1L;

    /**
     * The name or type of the tag (e.g., "person", "location").
     */
    public String name;

    /**
     * The specific value of the tag (e.g., "Mahmoud", "Rutgers").
     */
    public String value;

    /**
     * Constructs a new Tag with a specified name and value.
     *
     * * @param name The type of the tag.
     * @param value The value associated with the tag type.
     */
    public Tag(String name, String value) {
        this.name = name;
        this.value = value;
    }

    /**
     * Returns a string representation of the tag in "name:value" format.
     *
     * * @return A formatted string of the tag.
     */
    @Override
    public String toString() {
        return name + ":" + value;
    }

    /**
     * Compares this tag to another object for equality. Equality is determined
     * by a case-insensitive match of both the tag name and the tag value.
     *
     * * @param o The object to compare with this tag.
     * @return true if the object is a Tag with matching name and value; false
     * otherwise.
     */
    @Override
    public boolean equals(Object o) {
        if (o instanceof Tag) {
            Tag other = (Tag) o;
            return name.equalsIgnoreCase(other.name) && value.equalsIgnoreCase(other.value);
        }
        return false;
    }
}
