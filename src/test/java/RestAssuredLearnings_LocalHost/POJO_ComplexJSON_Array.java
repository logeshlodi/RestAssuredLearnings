package RestAssuredLearnings_LocalHost;

/**
 * A POJO whose {@code address} is an array of objects: Jackson writes a Java array as a JSON array.
 *
 * <p>2026 update: this file also held a {@code POJO_ComplexAddress_Array} class that was a copy
 * of {@link POJO_ComplexAddress} and was never used, so it is gone. Fields are private and
 * lower-case, and the {@code main} method moved into {@link PojoExamples}.
 */
public class POJO_ComplexJSON_Array {

    private String firstName;
    private String lastName;
    private String designation;
    private String id;
    private String mentorName;
    private String courseName;
    private POJO_ComplexAddress[] address;

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getDesignation() {
        return designation;
    }

    public void setDesignation(String designation) {
        this.designation = designation;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getMentorName() {
        return mentorName;
    }

    public void setMentorName(String mentorName) {
        this.mentorName = mentorName;
    }

    public String getCourseName() {
        return courseName;
    }

    public void setCourseName(String courseName) {
        this.courseName = courseName;
    }

    public POJO_ComplexAddress[] getAddress() {
        return address;
    }

    public void setAddress(POJO_ComplexAddress[] address) {
        this.address = address;
    }
    
            

}
