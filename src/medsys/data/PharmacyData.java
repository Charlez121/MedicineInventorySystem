package medsys.data;

import medsys.model.Medicine;
import medsys.model.Patient;
import medsys.model.User;
import medsys.transaction.Transaction;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Holds ALL the data of the system in one object, so the whole system
 * can be saved to (and loaded from) a single file.
 */
public class PharmacyData implements Serializable {

    private static final long serialVersionUID = 1L;

    private final Repository<Medicine> medicines = new Repository<>("Medicine");
    private final Repository<Patient> patients = new Repository<>("Patient");
    private final Repository<User> users = new Repository<>("User");
    private final List<Transaction> transactions = new ArrayList<>();

    private final IdGenerator medicineIds = new IdGenerator("MED", 3);
    private final IdGenerator patientIds = new IdGenerator("PAT", 4);
    private final IdGenerator userIds = new IdGenerator("USR", 3);
    private final IdGenerator transactionIds = new IdGenerator("TXN", 5);
    private final IdGenerator lotNumbers = new IdGenerator("LOT", 5);

    public Repository<Medicine> getMedicines() {
        return medicines;
    }

    public Repository<Patient> getPatients() {
        return patients;
    }

    public Repository<User> getUsers() {
        return users;
    }

    public String nextMedicineId() {
        return medicineIds.next();
    }

    public String nextPatientId() {
        return patientIds.next();
    }

    public String nextUserId() {
        return userIds.next();
    }

    public String nextTransactionId() {
        return transactionIds.next();
    }

    public String nextLotNumber() {
        return lotNumbers.next();
    }

    public void recordTransaction(Transaction transaction) {
        transactions.add(transaction);
    }

    /** All transactions, oldest first. */
    public List<Transaction> getTransactions() {
        List<Transaction> copy = new ArrayList<>(transactions);
        Collections.sort(copy);
        return copy;
    }

    /**
     * GENERIC METHOD: returns only the transactions of one type, e.g.
     * getTransactions(DispenseTransaction.class) gives a List&lt;DispenseTransaction&gt;.
     */
    public <T extends Transaction> List<T> getTransactions(Class<T> type) {
        List<T> result = new ArrayList<>();
        for (Transaction transaction : transactions) {
            if (type.isInstance(transaction)) {
                result.add(type.cast(transaction));
            }
        }
        Collections.sort(result);
        return result;
    }
}
