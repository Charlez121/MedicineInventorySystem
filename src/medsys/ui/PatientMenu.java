package medsys.ui;

import medsys.exception.PharmacyException;
import medsys.model.Patient;
import medsys.model.Permission;
import medsys.model.User;
import medsys.service.PatientService;

/**
 * Register patients and view their medication history.
 */
public class PatientMenu extends Menu {

    private final PatientService patients;

    public PatientMenu(AppContext ctx) {
        super(ctx, "PATIENT RECORDS");
        this.patients = ctx.getPatientService();
    }

    @Override
    protected String[] getOptions() {
        return new String[] {
            "Register new patient",
            "View all patients",
            "Search patients by name",
            "View patient profile and medication history",
            "Update patient ward / contact"
        };
    }

    @Override
    protected void handleOption(int choice) throws PharmacyException {
        switch (choice) {
            case 1:
                registerPatient();
                break;
            case 2:
                Display.patientTable(patients.getAllPatients());
                break;
            case 3:
                Display.patientTable(patients.searchPatients(ConsoleIO.readRequired("Name keyword: ")));
                break;
            case 4:
                viewProfile();
                break;
            case 5:
                updatePatient();
                break;
            default:
                break;
        }
    }

    private void registerPatient() throws PharmacyException {
        User user = ctx.getCurrentUser();
        user.checkPermission(Permission.MANAGE_PATIENTS);

        ConsoleIO.subtitle("REGISTER NEW PATIENT");
        String name = ConsoleIO.readRequired("Full name             : ");
        int age = ConsoleIO.readInt("Age                   : ", 0, 130);
        String sex;
        while (true) {
            sex = ConsoleIO.readRequired("Sex (M/F)             : ").toUpperCase();
            if (sex.equals("M") || sex.equals("F")) {
                break;
            }
            ConsoleIO.error("Please type M or F.");
        }
        String ward = ConsoleIO.readLine("Ward / Room (ENTER if out-patient): ");
        String contact = ConsoleIO.readLine("Contact number        : ");

        Patient patient = patients.registerPatient(user, name, age, sex, ward, contact);
        ctx.save();
        ConsoleIO.success("Patient registered with ID " + patient.getId() + ".");
    }

    private void viewProfile() throws PharmacyException {
        Patient patient = patients.findPatient(ConsoleIO.readRequired("Patient ID: "));
        Display.patientDetails(patient);
        System.out.println();
        System.out.println("  MEDICATION HISTORY:");
        Display.dispenseTable(patients.getMedicationHistory(patient));
    }

    private void updatePatient() throws PharmacyException {
        User user = ctx.getCurrentUser();
        user.checkPermission(Permission.MANAGE_PATIENTS);

        Patient patient = patients.findPatient(ConsoleIO.readRequired("Patient ID: "));
        ConsoleIO.info("Updating " + patient.getName() + ". Press ENTER to keep the current value.");
        String ward = ConsoleIO.readOrKeep("Ward / Room", patient.getWard());
        String contact = ConsoleIO.readOrKeep("Contact number", patient.getContactNumber());
        patients.updatePatient(user, patient, ward, contact);
        ctx.save();
        ConsoleIO.success("Patient " + patient.getId() + " updated.");
    }
}
