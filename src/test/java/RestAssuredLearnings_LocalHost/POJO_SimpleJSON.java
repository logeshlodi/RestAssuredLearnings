package RestAssuredLearnings_LocalHost;

/**
 * A POJO (Plain Old Java Object) for a simple, flat JSON body.
 *
 * <p>Rest Assured hands the object to Jackson, which turns each getter into a JSON key:
 * {@code getFirstName()} becomes {@code "firstName"}. The test that sends it is
 * {@link PojoExamples#postSimplePojo()}.
 *
 * <p>2026 update: the fields are {@code private} (only the getters and setters are public, which
 * is encapsulation) and start with a lower-case letter, as Java's naming convention expects.
 * The JSON keys do not change, because Jackson names them after the getters. The
 * {@code main} method moved into {@link PojoExamples}, so the build runs and checks it.
 */
public class POJO_SimpleJSON {

    private String firstName;
    private String lastName;
    private String designation;
    private String id;
    private String mentorName;
    private String courseName;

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

}
