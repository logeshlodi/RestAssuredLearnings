package io.github.logeshlodi.restassured.lesson05_pojo.model;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * The address inside {@link StudentWithAddress} and {@link StudentWithAddresses}.
 *
 * <p>The API calls the house number {@code h_No}, which is not a good Java name.
 * {@link JsonProperty} keeps the Java name readable ({@code houseNumber}) while the JSON key
 * stays {@code h_No}. This is how you map any API naming style (snake_case, odd abbreviations)
 * onto clean Java.
 *
 * <p>2026 update: this was {@code POJO_ComplexAddress}, a package-private class hidden inside
 * another file, plus an unused copy called {@code POJO_ComplexAddress_Array}. Now it is one
 * public class in its own file.
 */
public class Address {

    @JsonProperty("h_No")
    private String houseNumber;
    private String street;
    private String zipCode;

    public Address() {
        // Jackson needs a no-argument constructor to read JSON into this class.
    }

    public Address(String houseNumber, String street, String zipCode) {
        this.houseNumber = houseNumber;
        this.street = street;
        this.zipCode = zipCode;
    }

    public String getHouseNumber() {
        return houseNumber;
    }

    public void setHouseNumber(String houseNumber) {
        this.houseNumber = houseNumber;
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
