package medsys.model;

/**
 * INHERITANCE: a Patient IS-A Person, with extra patient-only details.
 */
public class Patient extends Person {

    private static final long serialVersionUID = 1L;

    private int age;
    private String sex;
    private String ward;

    public Patient(String id, String name, int age, String sex, String ward, String contactNumber) {
        super(id, name, contactNumber);   // the Person constructor sets id, name and contact
        setAge(age);
        setSex(sex);
        setWard(ward);
    }

    @Override
    public String getRole() {
        return "Patient";
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        if (age < 0 || age > 130) {
            throw new IllegalArgumentException("Age must be between 0 and 130.");
        }
        this.age = age;
    }

    public String getSex() {
        return sex;
    }

    public void setSex(String sex) {
        String value = sex == null ? "" : sex.trim().toUpperCase();
        if (value.startsWith("M")) {
            this.sex = "Male";
        } else if (value.startsWith("F")) {
            this.sex = "Female";
        } else {
            throw new IllegalArgumentException("Sex must be M or F.");
        }
    }

    /** Ward/room of an admitted patient, or "Out-Patient". */
    public String getWard() {
        return ward;
    }

    public void setWard(String ward) {
        this.ward = (ward == null || ward.trim().isEmpty()) ? "Out-Patient" : ward.trim();
    }
}
