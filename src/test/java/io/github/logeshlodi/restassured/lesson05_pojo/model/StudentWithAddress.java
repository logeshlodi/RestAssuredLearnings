package io.github.logeshlodi.restassured.lesson05_pojo.model;

/**
 * A POJO with a nested object: {@code address} becomes a JSON object inside the body.
 *
 * <p>It extends {@link SimpleStudent}, so the six shared fields live in one place (DRY).
 *
 * <p>2026 update: this was {@code POJO_ComplexJSON}, which repeated every field of the simple
 * POJO. The JSON it produces is unchanged.
 */
public class StudentWithAddress extends SimpleStudent {

    private Address address;

    public Address getAddress() {
        return address;
    }

    public void setAddress(Address address) {
        this.address = address;
    }
}
