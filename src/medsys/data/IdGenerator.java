package medsys.data;

import java.io.Serializable;

/**
 * Creates IDs in order, e.g. MED-001, MED-002, PAT-0001...
 * The counter is saved with the data, so IDs continue after a restart.
 */
public class IdGenerator implements Serializable {

    private static final long serialVersionUID = 1L;

    private final String prefix;
    private final int digits;
    private int counter;

    public IdGenerator(String prefix, int digits) {
        this.prefix = prefix;
        this.digits = digits;
    }

    public String next() {
        counter++;
        return String.format("%s-%0" + digits + "d", prefix, counter);
    }
}
