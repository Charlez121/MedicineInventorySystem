package medsys.ui;

import medsys.exception.PharmacyException;
import medsys.model.Category;
import medsys.model.Injectable;
import medsys.model.LiquidMedicine;
import medsys.model.Medicine;
import medsys.model.OralSolid;
import medsys.model.Permission;
import medsys.model.TopicalMedicine;
import medsys.model.User;
import medsys.service.InventoryService;

/**
 * Add, view, search, update and delete medicine records.
 */
public class MedicineMenu extends Menu {

    private final InventoryService inventory;

    public MedicineMenu(AppContext ctx) {
        super(ctx, "MEDICINE MANAGEMENT");
        this.inventory = ctx.getInventoryService();
    }

    @Override
    protected String[] getOptions() {
        return new String[] {
            "View all medicines",
            "Search medicines by name or brand",
            "Filter medicines by category",
            "View medicine details and batches",
            "Add new medicine (Admin)",
            "Update medicine (Admin)",
            "Delete medicine (Admin)"
        };
    }

    @Override
    protected void handleOption(int choice) throws PharmacyException {
        switch (choice) {
            case 1:
                Display.medicineTable(inventory.getAllMedicines());
                break;
            case 2:
                Display.medicineTable(inventory.searchMedicines(ConsoleIO.readRequired("Name or brand keyword: ")));
                break;
            case 3:
                Category category = ConsoleIO.choose("Category: ", Category.values());
                Display.medicineTable(inventory.searchMedicines(category));
                break;
            case 4:
                Display.medicineDetails(inventory.findMedicine(ConsoleIO.readRequired("Medicine ID: ")));
                break;
            case 5:
                addMedicine();
                break;
            case 6:
                updateMedicine();
                break;
            case 7:
                deleteMedicine();
                break;
            default:
                break;
        }
    }

    private void addMedicine() throws PharmacyException {
        User user = ctx.getCurrentUser();
        user.checkPermission(Permission.MANAGE_MEDICINES);   // stop early before asking for details

        ConsoleIO.subtitle("ADD NEW MEDICINE");
        System.out.println("  Type of medicine:");
        String[] types = {
            "Tablet / Capsule (oral solid)",
            "Syrup / Suspension / Drops (oral liquid)",
            "Injection (vial)",
            "Ointment / Cream / Gel (topical)"
        };
        for (int i = 0; i < types.length; i++) {
            System.out.printf("   [%d] %s%n", i + 1, types[i]);
        }
        int type = ConsoleIO.readInt("Choose type: ", 1, types.length);

        String genericName = ConsoleIO.readRequired("Generic name           : ");
        String brandName = ConsoleIO.readLine("Brand name (optional)  : ");
        String strength = ConsoleIO.readRequired("Strength (e.g. 500 mg) : ");
        System.out.println("  Category:");
        Category category = ConsoleIO.choose("Choose category: ", Category.values());
        double price = ConsoleIO.readDouble("Unit price (PHP)       : ", 0.01);
        int reorderLevel = ConsoleIO.readInt("Reorder level (units)  : ", 0, 1000000);

        String id = inventory.generateMedicineId();
        Medicine medicine;   // POLYMORPHISM: the variable is a Medicine, the object is a subclass
        switch (type) {
            case 1: {
                String form = ConsoleIO.choose("Form: ", new String[] {"Tablet", "Capsule"});
                boolean rx = ConsoleIO.confirm("Prescription required (Rx)?");
                medicine = new OralSolid(id, genericName, brandName, strength, category, price, reorderLevel, rx, form);
                break;
            }
            case 2: {
                String form = ConsoleIO.choose("Form: ", new String[] {"Syrup", "Suspension", "Drops"});
                int volume = ConsoleIO.readInt("Volume per bottle (mL) : ", 1, 5000);
                boolean rx = ConsoleIO.confirm("Prescription required (Rx)?");
                medicine = new LiquidMedicine(id, genericName, brandName, strength, category, price, reorderLevel,
                        rx, form, volume);
                break;
            }
            case 3: {
                boolean cold = ConsoleIO.confirm("Needs refrigeration (2-8 C cold chain)?");
                medicine = new Injectable(id, genericName, brandName, strength, category, price, reorderLevel, cold);
                ConsoleIO.info("Note: injections are always prescription-only (Rx).");
                break;
            }
            default: {
                String form = ConsoleIO.choose("Form: ", new String[] {"Ointment", "Cream", "Gel"});
                int grams = ConsoleIO.readInt("Net weight per tube (g): ", 1, 1000);
                boolean rx = ConsoleIO.confirm("Prescription required (Rx)?");
                medicine = new TopicalMedicine(id, genericName, brandName, strength, category, price, reorderLevel,
                        rx, form, grams);
                break;
            }
        }

        inventory.addMedicine(user, medicine);
        ctx.save();
        ConsoleIO.success("Added " + medicine.getId() + " - " + medicine.getDisplayName() + " ["
                + medicine.getDosageForm() + "]");

        if (ConsoleIO.confirm("Receive initial stock for this medicine now?")) {
            new StockMenu(ctx).receiveStock(medicine);
        }
    }

    private void updateMedicine() throws PharmacyException {
        User user = ctx.getCurrentUser();
        user.checkPermission(Permission.MANAGE_MEDICINES);

        Medicine medicine = inventory.findMedicine(ConsoleIO.readRequired("Medicine ID to update: "));
        ConsoleIO.subtitle("UPDATE " + medicine.getId() + " - " + medicine.getDisplayName());
        ConsoleIO.info("Press ENTER to keep the current value shown in [brackets].");

        String brandName = ConsoleIO.readOrKeep("Brand name", medicine.getBrandName());
        double price = ConsoleIO.readDoubleOrKeep("Unit price (PHP)", 0.01, medicine.getUnitPrice());
        int reorderLevel = ConsoleIO.readIntOrKeep("Reorder level", 0, 1000000, medicine.getReorderLevel());
        boolean rx = medicine.requiresPrescription();
        if (medicine.isPrescriptionFixed()) {
            ConsoleIO.info("Prescription requirement cannot be changed for a " + medicine.getDosageForm() + ".");
        } else {
            rx = ConsoleIO.confirmOrKeep("Prescription required", rx);
        }

        inventory.updateMedicine(user, medicine, brandName, price, reorderLevel, rx);
        ctx.save();
        ConsoleIO.success("Medicine " + medicine.getId() + " updated.");
    }

    private void deleteMedicine() throws PharmacyException {
        User user = ctx.getCurrentUser();
        user.checkPermission(Permission.MANAGE_MEDICINES);

        Medicine medicine = inventory.findMedicine(ConsoleIO.readRequired("Medicine ID to delete: "));
        ConsoleIO.info(medicine.getId() + " - " + medicine.getDisplayName() + ", stock on shelf: "
                + medicine.getTotalStock());
        if (!ConsoleIO.confirm("Delete this medicine record?")) {
            ConsoleIO.info("Delete cancelled.");
            return;
        }
        inventory.removeMedicine(user, medicine.getId());
        ctx.save();
        ConsoleIO.success("Medicine " + medicine.getId() + " deleted. Its past transactions are kept in the history.");
    }
}
