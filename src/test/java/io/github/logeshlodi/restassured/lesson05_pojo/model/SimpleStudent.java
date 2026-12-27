package io.github.logeshlodi.restassured.lesson05_pojo.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * A POJO (Plain Old Java Object) for a simple, flat JSON body.
 *
 * <p>Jackson turns each getter into a JSON key: {@code getFirstName()} becomes
 * {@code "firstName"}. Reading JSON back (deserialisation) uses the no-argument constructor and
 * the setters.
 *
 * <p>OOP on show here: the fields are {@code private} and reached only through getters and
 * setters (encapsulation), and {@link StudentWithAddress} and {@link StudentWithAddresses}
 * extend this class instead of copying its six fields (inheritance).
 *
 * <p>{@code ignoreUnknown = true}: if the server sends a field this class does not have, Jackson
 * skips it instead of failing. That keeps tests working when an API adds a field, which is a
 * backwards-compatible change. Leave it off when you want a test to notice new fields.
 *
 * <p>2026 update: this was {@code POJO_SimpleJSON}. The fields were package-private and started
 * with a capital letter; the JSON it produces is unchanged.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class SimpleStudent {

    private String id;
    private String firstName;
    private String lastName;
    private String designation;
    private String mentorName;
    private String courseName;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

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
