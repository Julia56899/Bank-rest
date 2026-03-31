package com.example.bankrest.card;



import jakarta.persistence.*;
import com.example.bankrest.user.User;

@Entity
@Table(name = "cards")
public class Card {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String expiryDate; // формат "MM/YY"
    private String cardNumber;
    private String type;  // VISA, MasterCard и т.д.
    private Double balance;
    private String status; // ACTIVE, BLOCKED, EXPIRED

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    public Card() {}

    public Card(String expiryDate, String cardNumber, String type, Double balance, String status, User user) {
       this.expiryDate = expiryDate;
        this.cardNumber = cardNumber;
        this.type = type;
        this.balance = balance;
        this.status = status;
        this.user = user;
    }

    public Long getId() {
        return id;
    }


public String getExpiryDate() {
        return  expiryDate;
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

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }
}