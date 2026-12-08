package medsys.model;

import medsys.exception.InsufficientStockException;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * ABSTRACT CLASS: the parent of every kind of medicine.
 * Subclasses: OralSolid, LiquidMedicine, Injectable, TopicalMedicine.
 *
 * COMPOSITION: a Medicine HAS its own list of stock batches. Stock is never
 * stored as one plain number; it is always the total of the batches.
 */
public abstract class Medicine implements Identifiable, Serializable {

    private static final long serialVersionUID = 1L;

    private final String id;
    private String genericName;
    private String brandName;
    private String strength;
    private Category category;
    private double unitPrice;
    private int reorderLevel;
    private boolean prescriptionRequired;
    private final List<Batch> batches = new ArrayList<>();

    protected Medicine(String id, String genericName, String brandName, String strength, Category category,
                       double unitPrice, int reorderLevel, boolean prescriptionRequired) {
        this.id = id;
        setGenericName(genericName);
        setBrandName(brandName);
        setStrength(strength);
        setCategory(category);
        setUnitPrice(unitPrice);
        setReorderLevel(reorderLevel);
        setPrescriptionRequired(prescriptionRequired);
    }

    // ------------------------------------------------------------------
    // ABSTRACT METHODS: every subclass must give its own version (POLYMORPHISM)
    // ------------------------------------------------------------------

    /** e.g. "Tablet", "Syrup", "Injection", "Ointment". */
    public abstract String getDosageForm();

    /** The unit used when counting and dispensing, e.g. "tablet", "bottle", "vial". */
    public abstract String getUnit();

    /** Extra details that only this kind of medicine has. */
    public abstract String getFormDetails();

    public abstract String getStorageInstructions();

    // ------------------------------------------------------------------
    // Methods that subclasses MAY override
    // ------------------------------------------------------------------

    public boolean requiresPrescription() {
        return prescriptionRequired;
    }

    /** True when the Rx/OTC setting can never be changed (overridden by Injectable). */
    public boolean isPrescriptionFixed() {
        return false;
    }

    public String getDisplayName() {
        String name = genericName + " " + strength;
        return brandName.isEmpty() ? name : name + " (" + brandName + ")";
    }

    // ------------------------------------------------------------------
    // Stock handling
    // ------------------------------------------------------------------

    public void addBatch(Batch batch) {
        if (batch == null) {
            throw new IllegalArgumentException("Batch cannot be empty.");
        }
        if (findBatch(batch.getBatchNumber()) != null) {
            throw new IllegalArgumentException("Batch " + batch.getBatchNumber() + " already exists for "
                    + genericName + ".");
        }
        batch.assignTo(this);
        batches.add(batch);
    }

    public Batch findBatch(String batchNumber) {
        for (Batch batch : batches) {
            if (batch.getBatchNumber().equalsIgnoreCase(batchNumber.trim())) {
                return batch;
            }
        }
        return null;
    }

    /** ENCAPSULATION: returns a read-only copy, so outside code cannot add or remove batches. */
    public List<Batch> getBatches() {
        List<Batch> copy = new ArrayList<>(batches);
        Collections.sort(copy);
        return Collections.unmodifiableList(copy);
    }

    /** Batches that can be dispensed, earliest expiry first (FEFO order). */
    public List<Batch> getUsableBatches() {
        List<Batch> usable = new ArrayList<>();
        for (Batch batch : batches) {
            if (batch.isUsable()) {
                usable.add(batch);
            }
        }
        Collections.sort(usable);
        return usable;
    }

    /** Units that can be dispensed (expired units are not counted). */
    public int getAvailableStock() {
        int total = 0;
        for (Batch batch : batches) {
            if (batch.isUsable()) {
                total += batch.getQuantity();
            }
        }
        return total;
    }

    public int getExpiredStock() {
        int total = 0;
        for (Batch batch : batches) {
            if (batch.isExpired()) {
                total += batch.getQuantity();
            }
        }
        return total;
    }

    /** All units on the shelf, including expired ones. */
    public int getTotalStock() {
        int total = 0;
        for (Batch batch : batches) {
            total += batch.getQuantity();
        }
        return total;
    }

    public double getStockValue() {
        return getAvailableStock() * unitPrice;
    }

    public LocalDate getNearestExpiry() {
        List<Batch> usable = getUsableBatches();
        return usable.isEmpty() ? null : usable.get(0).getExpirationDate();
    }

    public StockStatus getStockStatus() {
        int available = getAvailableStock();
        if (available == 0) {
            return StockStatus.OUT_OF_STOCK;
        }
        if (available <= reorderLevel) {
            return StockStatus.LOW_STOCK;
        }
        return StockStatus.IN_STOCK;
    }

    /**
     * Takes stock out using FEFO: the batch that expires first is used first.
     *
     * @return which batches were used and how many units came from each
     * @throws InsufficientStockException when there are not enough usable units
     */
    public Map<String, Integer> deductStock(int quantity) throws InsufficientStockException {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than zero.");
        }
        int available = getAvailableStock();
        if (quantity > available) {
            throw new InsufficientStockException(getDisplayName(), quantity, available, getUnit());
        }

        Map<String, Integer> batchesUsed = new LinkedHashMap<>();
        int remaining = quantity;
        for (Batch batch : getUsableBatches()) {
            int take = Math.min(remaining, batch.getQuantity());
            batch.deduct(take);
            batchesUsed.put(batch.getBatchNumber(), take);
            remaining -= take;
            if (remaining == 0) {
                break;
            }
        }
        return batchesUsed;
    }

    /**
     * Removes every expired batch from this medicine.
     *
     * @return the removed batches that still had units in them (for the disposal log)
     */
    public List<Batch> removeExpiredBatches() {
        List<Batch> removed = new ArrayList<>();
        Iterator<Batch> iterator = batches.iterator();
        while (iterator.hasNext()) {
            Batch batch = iterator.next();
            if (batch.isExpired()) {
                iterator.remove();
                if (!batch.isEmpty()) {
                    removed.add(batch);
                }
            }
        }
        return removed;
    }

    // ------------------------------------------------------------------
    // Getters and setters (with validation)
    // ------------------------------------------------------------------

    @Override
    public String getId() {
        return id;
    }

    public String getGenericName() {
        return genericName;
    }

    public void setGenericName(String genericName) {
        if (genericName == null || genericName.trim().isEmpty()) {
            throw new IllegalArgumentException("Generic name cannot be empty.");
        }
        this.genericName = genericName.trim();
    }

    public String getBrandName() {
        return brandName;
    }

    public void setBrandName(String brandName) {
        this.brandName = brandName == null ? "" : brandName.trim();
    }

    public String getStrength() {
        return strength;
    }

    public void setStrength(String strength) {
        if (strength == null || strength.trim().isEmpty()) {
            throw new IllegalArgumentException("Strength cannot be empty (e.g. 500 mg).");
        }
        this.strength = strength.trim();
    }

    public Category getCategory() {
        return category;
    }

    public void setCategory(Category category) {
        this.category = category == null ? Category.OTHER : category;
    }

    public double getUnitPrice() {
        return unitPrice;
    }

    public void setUnitPrice(double unitPrice) {
        if (unitPrice <= 0) {
            throw new IllegalArgumentException("Unit price must be greater than zero.");
        }
        this.unitPrice = unitPrice;
    }

    public int getReorderLevel() {
        return reorderLevel;
    }

    public void setReorderLevel(int reorderLevel) {
        if (reorderLevel < 0) {
            throw new IllegalArgumentException("Reorder level cannot be negative.");
        }
        this.reorderLevel = reorderLevel;
    }

    public void setPrescriptionRequired(boolean prescriptionRequired) {
        this.prescriptionRequired = prescriptionRequired;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Medicine)) {
            return false;
        }
        return id.equals(((Medicine) other).id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return id + " - " + getDisplayName() + " [" + getDosageForm() + "]";
    }
}
