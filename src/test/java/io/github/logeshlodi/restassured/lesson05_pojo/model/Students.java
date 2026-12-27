package io.github.logeshlodi.restassured.lesson05_pojo.model;

import java.util.List;

/**
 * Ready-made test data: one place that builds the sample students.
 *
 * <p>Design note: this is the <i>Object Mother</i> pattern, a factory for test data. Without it
 * every test repeats the same six setter calls; with it a test says what it needs in one line,
 * and a change to the sample data happens in one place. The people and addresses are made up.
 */
public final class Students {

    private Students() {
        // Only static factory methods.
    }

    public static SimpleStudent sampleStudent() {
        return fillIn(new SimpleStudent());
    }

    public static StudentWithAddress studentWithAddress() {
        StudentWithAddress student = fillIn(new StudentWithAddress());
        student.setAddress(bakerStreet());
        return student;
    }

    public static StudentWithAddresses studentWithTwoAddresses() {
        StudentWithAddresses student = fillIn(new StudentWithAddresses());
        student.setAddress(List.of(bakerStreet(), new Address("742", "Evergreen Terrace", "49007")));
        return student;
    }

    public static Address bakerStreet() {
        return new Address("221B", "Baker Street", "NW1 6XE");
    }

    /** Generic, so it returns the same subclass it was given and the caller needs no cast. */
    private static <T extends SimpleStudent> T fillIn(T student) {
        student.setFirstName("Logesh");
        student.setLastName("V");
        student.setDesignation("IT Analyst");
        student.setMentorName("Ada Lovelace");
        student.setCourseName("API Testing");
        return student;
    }
}
