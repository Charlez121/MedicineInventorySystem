# Medicine Inventory and Dispensing System

**IT1908 Task Performance — Group 6 — Hospital**

| Members |
|---|
| Villena, Mark Simon Bacuyag |
| Sta. Ana, Jethro Medina |
| Rendora, Charles Quinisio |

An object-oriented information system for a hospital pharmacy. It **tracks medicine stocks**, **records medicine dispensing**, **monitors expiration dates**, and **generates inventory reports**.

Pure Java (no libraries), Java 8 or newer. It has two front ends that share the same services and the same data file:
- a **Swing window (GUI)** version: `medsys.gui.GuiMain`
- the original **console** version: `medsys.Main`

---

## 1. How to run

### Window (GUI) version
- **Double-click** `run-gui.bat`, or
- in IntelliJ, right-click `src/medsys/gui/GuiMain.java` → *Run 'GuiMain.main()'*.

The main window has one tab per console menu (Medicines, Stock, Give Medicine, Patients, Expiring, Reports, History, Accounts) and a yellow bar that warns about expired, soon-to-expire and low stock. Every tab has a short line under its title that says what it is for. Double-click a row to see more (medicine info and batches, the receipt, what medicine a patient was given).

### Console version

**IntelliJ IDEA (recommended)**
1. *File → Open…* and select the `MedicineInventorySystem` folder.
2. If IntelliJ says "Project JDK is not defined", click **Setup SDK** and pick any JDK.
3. Press the green **Run ▶** button (run configuration **Main** is already set up), or right-click `src/medsys/Main.java` → *Run 'Main.main()'*.

**Double-click** `run.bat` — it finds your JDK, compiles and runs the program.

**NetBeans / other IDEs** — create a Java project and copy the `medsys` folder into its `src` folder. Main class: `medsys.Main`.

### Demo accounts

| Username | Password | Role | Can do |
|---|---|---|---|
| `admin` | `admin123` | Administrator | Everything |
| `pharma` | `pharma123` | Pharmacist | Receive stock, dispense, dispose expired, patients, reports — **cannot** add/edit/delete medicines or manage users |

### Data
- The first run creates sample data (12 medicines, 5 patients, 9 past dispensing records) and saves it to `data/pharmacy.dat`. Every change is saved right away, so records are still there after closing the program.
- **To reset to fresh sample data, delete the `data` folder.** Do this before presenting. The sample dates are relative to *today*, so expired, near-expiry and low-stock items always show up.
- Reports you save are written to the `reports` folder as `.txt` files.

---

## 2. Features

| Main menu | What it does |
|---|---|
| **1. Medicine Management** | View, search by name/brand, filter by category, view details + batches, add / update / delete (Admin) |
| **2. Stock Management** | Receive a delivery as a new **batch** (lot no., qty, expiry, supplier), view batches, low-stock list |
| **3. Dispense Medicine** | Dispense to a patient, print a dispensing slip, view today's / all records |
| **4. Patient Records** | Register, list, search, update, view a patient's medication history |
| **5. Expiry Monitoring** | Expired stock, near-expiry stock (≤ 90 days), all batches, dispose expired stock |
| **6. Reports** | Inventory Summary, Low Stock, Expiry, Dispensing (date range); save one or all to files |
| **7. Transaction History** | Audit trail of every stock-in, dispense and disposal |
| **8. User Accounts** | View users, add pharmacist/admin (Admin), change own password |

**Alerts** at the top of the main menu show how many batches are expired or near expiry and how many medicines are low or out of stock.

### Business rules the system enforces
1. Stock is kept **per batch**, each with its own expiration date.
2. Dispensing uses **FEFO (First-Expiry, First-Out)**: units come from the batch that expires first. The slip shows which batches were used.
3. **Expired stock is never dispensed** and doesn't count as available stock.
4. **Rx medicines** need the prescribing physician's name. **Injections are always Rx.**
5. Already-expired stock can't be received.
6. A medicine can only be deleted when it has no stock left.
7. Each role can only do what its permissions allow. Other actions show **ACCESS DENIED**.
8. Invalid input (letters for numbers, bad dates, etc.) is rejected with a message and asked again. The program never crashes on a typo.

---

## 3. Project structure

```
src/medsys/
├── Main.java                 entry point: load data, show login
├── AppConfig.java            constants (hospital name, near-expiry days, file paths)
├── model/                    the "things" in the system
│   ├── Identifiable          «interface»
│   ├── Person «abstract» ── Patient
│   │                     └─ User «abstract» ── Admin, Pharmacist
│   ├── Medicine «abstract» ── OralSolid, LiquidMedicine, Injectable, TopicalMedicine
│   ├── Batch                 one delivery/lot of a medicine
│   └── Category, Permission, StockStatus, ExpiryStatus   «enums»
├── transaction/
│   └── Transaction «abstract» ── StockInTransaction, DispenseTransaction, DisposalTransaction
├── exception/
│   └── PharmacyException ── RecordNotFound, InsufficientStock, PrescriptionRequired, Unauthorized
├── data/                     Repository<T> (generic), PharmacyData, DataStore (file), SampleData, IdGenerator
├── service/                  business rules: AuthService, InventoryService, PatientService, DispensingService
├── report/                   Report «interface», AbstractReport «abstract» + 4 reports, ReportExporter
├── ui/                       Menu «abstract» + 10 screens, ConsoleIO (input), Display (tables), AppContext
├── gui/                      Swing version: GuiMain, LoginFrame, MainFrame, TabPanel «abstract» + 8 tabs,
│                             MedicineForm, ReceiveStockForm, ListTableModel<T> (generic table), Ui helpers
└── util/TextUtil.java        formatting helpers
```

**Layers:** `ui` (menus) → `service` (rules + permission checks) → `model` / `data`. Menus never change data directly. They always go through a service.

---

## 4. Class diagram (main classes)

```mermaid
classDiagram
    class Identifiable {
        <<interface>>
        +getId() String
    }
    class Person {
        <<abstract>>
        -String id
        -String name
        -String contactNumber
        +getRole()* String
    }
    class Patient {
        -int age
        -String sex
        -String ward
    }
    class User {
        <<abstract>>
        -String username
        -String password
        +authenticate(String) boolean
        +getPermissions()* Set~Permission~
        +checkPermission(Permission)
    }
    class Admin
    class Pharmacist {
        -String licenseNumber
    }
    class Medicine {
        <<abstract>>
        -String genericName
        -String strength
        -double unitPrice
        -int reorderLevel
        -List~Batch~ batches
        +getDosageForm()* String
        +getUnit()* String
        +getStorageInstructions()* String
        +requiresPrescription() boolean
        +getAvailableStock() int
        +getStockStatus() StockStatus
        +deductStock(int) Map
        +removeExpiredBatches() List~Batch~
    }
    class OralSolid
    class LiquidMedicine
    class Injectable {
        +requiresPrescription() boolean
    }
    class TopicalMedicine
    class Batch {
        -String batchNumber
        -int quantity
        -LocalDate expirationDate
        +isExpired() boolean
        +getExpiryStatus() ExpiryStatus
        +compareTo(Batch) int
    }
    class Transaction {
        <<abstract>>
        -String id
        -LocalDateTime timestamp
        -int quantity
        +getType()* String
        +getDetails()* String
    }
    class StockInTransaction
    class DispenseTransaction {
        -String prescribedBy
        -Map batchesUsed
        +getTotalAmount() double
    }
    class DisposalTransaction
    class Report {
        <<interface>>
        +getTitle() String
        +generate() String
    }
    class AbstractReport {
        <<abstract>>
        +generate() String
        #writeBody(StringBuilder)*
    }
    class Repository~T~ {
        -Map~String,T~ records
        +add(T)
        +findById(String) T
        +search(Predicate) List~T~
    }

    Identifiable <|.. Person
    Identifiable <|.. Medicine
    Identifiable <|.. Transaction
    Person <|-- Patient
    Person <|-- User
    User <|-- Admin
    User <|-- Pharmacist
    Medicine <|-- OralSolid
    Medicine <|-- LiquidMedicine
    Medicine <|-- Injectable
    Medicine <|-- TopicalMedicine
    Medicine "1" *-- "many" Batch : has
    Transaction <|-- StockInTransaction
    Transaction <|-- DispenseTransaction
    Transaction <|-- DisposalTransaction
    Transaction --> Medicine
    DispenseTransaction --> Patient
    Report <|.. AbstractReport
    AbstractReport <|-- InventorySummaryReport
    AbstractReport <|-- LowStockReport
    AbstractReport <|-- ExpiryReport
    AbstractReport <|-- DispensingReport
```

`*` after a method = abstract method. `*--` = composition (a Medicine owns its Batches).

---

## 5. OOP concepts used (where to find them)

| Concept | Where in the code | What to point out |
|---|---|---|
| **Encapsulation** | [Person](src/medsys/model/Person.java), [Medicine](src/medsys/model/Medicine.java), [User](src/medsys/model/User.java), [Batch](src/medsys/model/Batch.java) | All fields are `private`. Setters validate (price must be > 0, age 0–130). `User` has **no password getter**, only `authenticate()`. `Batch.deduct()` is package-private, so only `Medicine` can lower stock. `getBatches()` returns a read-only list. |
| **Inheritance** | `Person → Patient, User → Admin, Pharmacist` · `Medicine → 4 types` · `Transaction → 3 types` · `AbstractReport → 4 reports` · `Menu → 10 screens` | Shared fields and code live in the parent. Subclasses call `super(...)` and add their own fields (e.g. `Pharmacist.licenseNumber`, `LiquidMedicine.volumeMl`). |
| **Polymorphism: overriding** | `getRole()`, `getPermissions()`, `getDosageForm()`, `getUnit()`, `getStorageInstructions()`, `getType()`, `getDetails()` | One call, different behaviour per object. [Injectable](src/medsys/model/Injectable.java) overrides `requiresPrescription()` to always return `true`. [ReportMenu.saveAll()](src/medsys/ui/ReportMenu.java) loops over a `List<Report>` and each one generates itself. |
| **Polymorphism: overloading** | [InventoryService](src/medsys/service/InventoryService.java) `searchMedicines(String)` / `searchMedicines(Category)` · [DispensingService](src/medsys/service/DispensingService.java) `getDispenseRecords()` / `getDispenseRecords(from, to)` · two `Batch` constructors | Same method name, different parameters. |
| **Abstraction** | Abstract classes `Person`, `User`, `Medicine`, `Transaction`, `AbstractReport`, `Menu`; interfaces `Identifiable`, `Report` | They define *what* must exist (abstract methods) without saying *how*. You can't create a plain `Medicine` or `Person`. |
| **Interfaces** | `Identifiable`, `Report`, `Comparable<Batch>`, `Comparable<Transaction>`, `Serializable` | `Batch implements Comparable`, so sorting batches by expiry gives FEFO order. |
| **Composition / Association** | `Medicine` *has* `List<Batch>` · `DispenseTransaction` → `Patient`, `Medicine` | Stock is never one plain number. It's always the total of the medicine's batches. |
| **Generics** | [Repository&lt;T extends Identifiable&gt;](src/medsys/data/Repository.java) · `PharmacyData.getTransactions(Class<T>)` · `ConsoleIO.choose(T[])` · `Display.transactionTable(List<? extends Transaction>)` | One repository class stores medicines, patients and users. |
| **Custom exceptions** | [exception/](src/medsys/exception) package | `PharmacyException` and 4 subclasses. [Menu.run()](src/medsys/ui/Menu.java) catches them in one place and shows the message. |
| **Enums** | `Category`, `Permission`, `StockStatus`, `ExpiryStatus` | Enums with fields and constructors (labels/descriptions). |
| **Collections** | `ArrayList`, `LinkedHashMap`, `TreeMap`, `EnumSet`, `Iterator` | `Iterator.remove()` in `Medicine.removeExpiredBatches()`. |
| **File handling** | [DataStore](src/medsys/data/DataStore.java), [ReportExporter](src/medsys/report/ReportExporter.java) | Object serialization for saving/loading. Reports are written as text files with try-with-resources. |
| **Template Method pattern** | `AbstractReport.generate()`, `Menu.run()` | The parent has the fixed steps. Subclasses fill in `writeBody()` / `handleOption()`. |
| **Lambdas** | `InventoryService.searchMedicines`, `PatientService.searchPatients` | `repository.search(m -> m.getCategory() == category)`. |

---

## 6. Suggested presentation demo (~7 minutes)

> Delete the `data` folder first so you start from fresh sample data.

1. **Run → log in as `pharma` / `pharma123`.** Point out the **ALERTS** line (expired, near-expiry, low stock).
2. **1 → 1 View all medicines.** Show the Rx column and LOW / OUT OF STOCK statuses. Then **1 → 5 Add medicine**: you get **ACCESS DENIED** (roles + polymorphism of `getPermissions()`).
3. **1 → 4 → `MED-001`.** Show the details screen with two batches. One is NEAR EXPIRY.
4. **3 → 1 Dispense** `PAT-0001`, `MED-002` (Amoxicillin), qty 10, leave the physician blank: you get the **PrescriptionRequiredException**. Try again with `MED-001`, qty 500: you get the **InsufficientStockException**.
5. **3 → 1 Dispense** `PAT-0004`, `MED-001`, qty 15. The **slip** shows `LOT-00002 x10, LOT-00001 x5`: **FEFO**, the near-expiry lot was used first.
6. **5 → 1** expired stock, then **5 → 4 Dispose** it. The loss is recorded.
7. **6 → 5** save all reports, then open the `reports` folder to show the text files.
8. **Logout → log in as `admin` / `admin123`.** **1 → 5 Add** an Injection (no Rx question, it's always Rx), then receive initial stock.
9. **Exit and run again.** Everything is still there (file persistence).

**Possible split of the code explanation:**
- Presenter 1: `model` package. Person/User/Medicine hierarchies, encapsulation, abstraction.
- Presenter 2: `service`, `transaction`, `exception`. FEFO dispensing, expiry rules, custom exceptions.
- Presenter 3: `report`, `data`, `ui`. Report interface + template method, generics (`Repository<T>`), file saving, menus.
