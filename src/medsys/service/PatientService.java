package medsys.service;

import medsys.data.PharmacyData;
import medsys.exception.RecordNotFoundException;
import medsys.exception.UnauthorizedException;
import medsys.model.Patient;
import medsys.model.Permission;
import medsys.model.User;
import medsys.transaction.DispenseTransaction;

import java.util.ArrayList;
import java.util.List;

/**
 * Registers patients and looks up their medication history.
 */
public class PatientService {

    private final PharmacyData data;

    public PatientService(PharmacyData data) {
        this.data = data;
    }

    public Patient registerPatient(User actor, String name, int age, String sex, String ward, String contact)
            throws UnauthorizedException {
        actor.checkPermission(Permission.MANAGE_PATIENTS);
        Patient patient = new Patient(data.nextPatientId(), name, age, sex, ward, contact);
        data.getPatients().add(patient);
        return patient;
    }

    public void updatePatient(User actor, Patient patient, String ward, String contact)
            throws UnauthorizedException {
        actor.checkPermission(Permission.MANAGE_PATIENTS);
        patient.setWard(ward);
        patient.setContactNumber(contact);
    }

    public Patient findPatient(String patientId) throws RecordNotFoundException {
        return data.getPatients().findById(patientId);
    }

    public List<Patient> getAllPatients() {
        return data.getPatients().findAll();
    }

    public List<Patient> searchPatients(String keyword) {
        final String key = keyword.trim().toLowerCase();
        return data.getPatients().search(p -> p.getName().toLowerCase().contains(key));
    }

    /** Every medicine dispensed to this patient, oldest first. */
    public List<DispenseTransaction> getMedicationHistory(Patient patient) {
        List<DispenseTransaction> history = new ArrayList<>();
        for (DispenseTransaction record : data.getTransactions(DispenseTransaction.class)) {
            if (record.getPatient().equals(patient)) {
                history.add(record);
            }
        }
        return history;
    }
}
