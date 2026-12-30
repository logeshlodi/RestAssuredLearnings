package io.github.logeshlodi.restassured.lesson17_contract_testing;

/** What the consumer (a mobile wallet) needs from the card-status service: no more, no less. */
public record CardStatus(String cardId, String status, String lastFour) {

    public boolean canPay() {
        return "ACTIVE".equals(status);
    }
}
