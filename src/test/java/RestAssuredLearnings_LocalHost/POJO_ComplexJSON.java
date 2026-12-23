package RestAssuredLearnings_LocalHost;

/** The address object inside {@link POJO_ComplexJSON} and {@link POJO_ComplexJSON_Array}. */
class POJO_ComplexAddress {
    
    private String h_No;
    private String street;
    private String zipCode;
    
    public String getH_No() {
        return h_No;
    }
    public void setH_No(String h_No) {
        this.h_No = h_No;
    }
    public String getStreet() {
        return street;
    }
    public void setStreet(String street) {
        this.street = street;
    }
    public String getZipCode() {
        return zipCode;
    }
    public void setZipCode(String zipCode) {
        this.zipCode = zipCode;
    }
    
}

/**
 * A POJO with a nested object: {@code address} becomes a JSON object inside the body.
 *
 * <p>2026 update: fields are private and lower-case, and the {@code main} method moved into
 * {@link PojoExamples}. The JSON keys stay the same, because Jackson names them after the getters.
 */
public class POJO_ComplexJSON {

    private String firstName;
    private String lastName;
    private String designation;
    private String id;
    private String mentorName;
    private String courseName;
    private POJO_ComplexAddress address;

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
    
    public POJO_ComplexAddress getAddress() {
        return address;
    }

    public void setAddress(POJO_ComplexAddress address) {
        this.address = address;
    }

    
}
