package medsys.model;

import java.io.Serializable;
import java.util.Objects;

/**
 * ABSTRACT CLASS: the common parent of every person in the system.
 * A plain "Person" is never created; only its subclasses (Patient, Admin, Pharmacist) are.
 *
 * ENCAPSULATION: fields are private and can only be changed through
 * setters that validate the new value.
 */
public abstract class Person implements Identifiable, Serializable {

    private static final long serialVersionUID = 1L;

    private final String id;
    private String name;
    private String contactNumber;

    protected Person(String id, String name, String contactNumber) {
        this.id = id;
        setName(name);
        setContactNumber(contactNumber);
    }

    /** ABSTRACTION: every kind of person must say what role it has. */
    public abstract String getRole();

    @Override
    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Name cannot be empty.");
        }
        this.name = name.trim();
    }

    public String getContactNumber() {
        return contactNumber;
    }

    public void setContactNumber(String contactNumber) {
        this.contactNumber = (contactNumber == null || contactNumber.trim().isEmpty()) ? "-" : contactNumber.trim();
    }

    /** Two Person objects are the same person when their IDs match. */
    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Person)) {
            return false;
        }
        return id.equals(((Person) other).id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return id + " - " + name + " (" + getRole() + ")";
    }
}
