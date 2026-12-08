package medsys.service;

import medsys.data.PharmacyData;
import medsys.exception.PharmacyException;
import medsys.exception.RecordNotFoundException;
import medsys.exception.UnauthorizedException;
import medsys.model.Batch;
import medsys.model.Category;
import medsys.model.ExpiryStatus;
import medsys.model.Medicine;
import medsys.model.Permission;
import medsys.model.StockStatus;
import medsys.model.User;
import medsys.transaction.DisposalTransaction;
import medsys.transaction.StockInTransaction;
import medsys.util.TextUtil;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Business rules for medicines, stock batches and expiry monitoring.
 * Every action that changes data first checks the user's permission.
 */
public class InventoryService {

    private final PharmacyData data;

    public InventoryService(PharmacyData data) {
        this.data = data;
    }

    // ==================================================================
    // Medicine records
    // ==================================================================

    public String generateMedicineId() {
        return data.nextMedicineId();
    }

    public void addMedicine(User actor, Medicine medicine) throws UnauthorizedException {
        actor.checkPermission(Permission.MANAGE_MEDICINES);
        data.getMedicines().add(medicine);
    }

    public void updateMedicine(User actor, Medicine medicine, String brandName, double unitPrice,
                               int reorderLevel, boolean prescriptionRequired) throws UnauthorizedException {
        actor.checkPermission(Permission.MANAGE_MEDICINES);
        medicine.setBrandName(brandName);
        medicine.setUnitPrice(unitPrice);
        medicine.setReorderLevel(reorderLevel);
        medicine.setPrescriptionRequired(prescriptionRequired);
    }

    /** A medicine can only be deleted once it has no units left on the shelf. */
    public Medicine removeMedicine(User actor, String medicineId) throws PharmacyException {
        actor.checkPermission(Permission.MANAGE_MEDICINES);
        Medicine medicine = findMedicine(medicineId);
        if (medicine.getTotalStock() > 0) {
            throw new PharmacyException("You cannot delete " + medicine.getDisplayName() + " yet. It still has "
                    + medicine.getTotalStock() + " " + medicine.getUnit()
                    + "(s) in stock. Give out or throw away the stock first.");
        }
        return data.getMedicines().remove(medicineId);
    }

    public Medicine findMedicine(String medicineId) throws RecordNotFoundException {
        return data.getMedicines().findById(medicineId);
    }

    public List<Medicine> getAllMedicines() {
        return data.getMedicines().findAll();
    }

    /** OVERLOADING: search by name/brand keyword... */
    public List<Medicine> searchMedicines(String keyword) {
        final String key = keyword.trim().toLowerCase();
        return data.getMedicines().search(m -> m.getGenericName().toLowerCase().contains(key)
                || m.getBrandName().toLowerCase().contains(key));
    }

    /** ...or search by category (same method name, different parameter). */
    public List<Medicine> searchMedicines(Category category) {
        return data.getMedicines().search(m -> m.getCategory() == category);
    }

    /** Medicines that can be dispensed right now. */
    public List<Medicine> getAvailableMedicines() {
        return data.getMedicines().search(m -> m.getAvailableStock() > 0);
    }

    /** Medicines at or below their reorder level (including out of stock). */
    public List<Medicine> getLowStockMedicines() {
        return data.getMedicines().search(m -> m.getStockStatus() != StockStatus.IN_STOCK);
    }

    public double getTotalInventoryValue() {
        double total = 0;
        for (Medicine medicine : data.getMedicines().findAll()) {
            total += medicine.getStockValue();
        }
        return total;
    }

    // ==================================================================
    // Stock (batches)
    // ==================================================================

    /** Makes a lot number that no batch is using yet. */
    public String generateLotNumber() {
        while (true) {
            String lot = data.nextLotNumber();
            boolean used = false;
            for (Medicine medicine : data.getMedicines().findAll()) {
                if (medicine.findBatch(lot) != null) {
                    used = true;
                    break;
                }
            }
            if (!used) {
                return lot;
            }
        }
    }

    public StockInTransaction receiveStock(User actor, String medicineId, String batchNumber, int quantity,
                                           LocalDate expirationDate, String supplier) throws PharmacyException {
        actor.checkPermission(Permission.RECEIVE_STOCK);
        Medicine medicine = findMedicine(medicineId);
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than zero.");
        }
        if (!expirationDate.isAfter(LocalDate.now())) {
            throw new PharmacyException("This medicine is already expired (or expires today), so it cannot be added. "
                    + "The date you typed: " + TextUtil.date(expirationDate) + ".");
        }
        String lot = TextUtil.isBlank(batchNumber) ? generateLotNumber() : batchNumber.trim().toUpperCase();

        Batch batch = new Batch(lot, quantity, expirationDate, supplier);
        medicine.addBatch(batch);

        StockInTransaction transaction = new StockInTransaction(data.nextTransactionId(), LocalDateTime.now(),
                medicine, quantity, actor, lot, expirationDate, batch.getSupplier());
        data.recordTransaction(transaction);
        return transaction;
    }

    /** Every batch in the inventory, earliest expiry first. */
    public List<Batch> getAllBatches() {
        List<Batch> all = new ArrayList<>();
        for (Medicine medicine : data.getMedicines().findAll()) {
            all.addAll(medicine.getBatches());
        }
        Collections.sort(all);
        return all;
    }

    // ==================================================================
    // Expiry monitoring
    // ==================================================================

    public List<Batch> getBatchesByExpiryStatus(ExpiryStatus status) {
        List<Batch> result = new ArrayList<>();
        for (Batch batch : getAllBatches()) {
            if (!batch.isEmpty() && batch.getExpiryStatus() == status) {
                result.add(batch);
            }
        }
        return result;
    }

    public List<Batch> getExpiredBatches() {
        return getBatchesByExpiryStatus(ExpiryStatus.EXPIRED);
    }

    public List<Batch> getNearExpiryBatches() {
        return getBatchesByExpiryStatus(ExpiryStatus.NEAR_EXPIRY);
    }

    /** Removes all expired batches and logs a DisposalTransaction for each one. */
    public List<DisposalTransaction> disposeExpiredStock(User actor, String reason) throws UnauthorizedException {
        actor.checkPermission(Permission.DISPOSE_EXPIRED);
        String remarks = TextUtil.isBlank(reason) ? "Expired - for disposal per hospital waste policy" : reason.trim();

        List<DisposalTransaction> disposals = new ArrayList<>();
        for (Medicine medicine : data.getMedicines().findAll()) {
            for (Batch batch : medicine.removeExpiredBatches()) {
                DisposalTransaction transaction = new DisposalTransaction(data.nextTransactionId(),
                        LocalDateTime.now(), medicine, batch.getQuantity(), actor, batch.getBatchNumber(),
                        batch.getExpirationDate(), remarks);
                data.recordTransaction(transaction);
                disposals.add(transaction);
            }
        }
        return disposals;
    }
}
