package com.example.bankrest.card;

public class CardDTO {
    private String expiryDate;
    private String cardNumber;
    private String type;
    private Double balance;
    private String status;

    public CardDTO() {}

    public CardDTO(String expiryDate, String cardNumber, String type, Double balance, String status) {
this.expiryDate = expiryDate;
        this.cardNumber = cardNumber;
        this.type = type;
        this.balance = balance;
        this.status = status;
    }


    public String getExpiryDate() {
        return expiryDate;
    }

    public void setExpiryDate(String expiryDate) {
        this.expiryDate = expiryDate;
    }

    public String getCardNumber() {
        return cardNumber;
    }

    public void setCardNumber(String cardNumber) {
        this.cardNumber = cardNumber;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public Double getBalance() {
        return balance;
    }

    public void setBalance(Double balance) {
        this.balance = balance;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
