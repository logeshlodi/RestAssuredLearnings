package io.github.logeshlodi.restassured.lesson05_pojo.model;

import java.util.List;

/**
 * A POJO whose {@code address} is a list of objects: Jackson writes a {@link List} (or an
 * array) as a JSON array.
 *
 * <p>2026 update: this was {@code POJO_ComplexJSON_Array}, which used a Java array. A
 * {@code List} is the usual choice in modern code: it can grow, and {@code List.of(..)} builds
 * one in a single line. The JSON is the same.
 */
public class StudentWithAddresses extends SimpleStudent {

    private List<Address> address;

    public List<Address> getAddress() {
        return address;
    }

    public void setAddress(List<Address> address) {
        this.address = address;
    }
}
