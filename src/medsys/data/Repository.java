package medsys.data;

import medsys.exception.RecordNotFoundException;
import medsys.model.Identifiable;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

/**
 * GENERICS: one storage class that works for ANY type that has an ID.
 * The same code stores medicines (Repository&lt;Medicine&gt;), patients
 * (Repository&lt;Patient&gt;) and users (Repository&lt;User&gt;).
 *
 * @param <T> the kind of record stored; it must implement Identifiable
 */
public class Repository<T extends Identifiable> implements Serializable {

    private static final long serialVersionUID = 1L;

    private final String recordType;
    private final Map<String, T> records = new LinkedHashMap<>();

    public Repository(String recordType) {
        this.recordType = recordType;
    }

    /** IDs are matched without caring about upper/lower case. */
    private static String key(String id) {
        return id == null ? "" : id.trim().toUpperCase();
    }

    public void add(T record) {
        String key = key(record.getId());
        if (records.containsKey(key)) {
            throw new IllegalArgumentException(recordType + " " + record.getId() + " already exists.");
        }
        records.put(key, record);
    }

    public T findById(String id) throws RecordNotFoundException {
        T record = records.get(key(id));
        if (record == null) {
            throw new RecordNotFoundException(recordType, id == null ? "" : id.trim());
        }
        return record;
    }

    public boolean exists(String id) {
        return records.containsKey(key(id));
    }

    public List<T> findAll() {
        return new ArrayList<>(records.values());
    }

    /** Returns every record that matches the condition (passed as a lambda). */
    public List<T> search(Predicate<T> condition) {
        List<T> matches = new ArrayList<>();
        for (T record : records.values()) {
            if (condition.test(record)) {
                matches.add(record);
            }
        }
        return matches;
    }

    public T remove(String id) throws RecordNotFoundException {
        T record = findById(id);
        records.remove(key(id));
        return record;
    }

    public int size() {
        return records.size();
    }
}
