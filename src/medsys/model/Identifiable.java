package medsys.model;

/**
 * INTERFACE: anything that has a unique ID (medicines, patients, users, transactions).
 * The generic Repository class only accepts types that implement this interface.
 */
public interface Identifiable {

    String getId();
}
