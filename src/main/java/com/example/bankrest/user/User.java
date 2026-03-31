package com.example.bankrest.user;


import com.example.bankrest.card.Card;
import jakarta.persistence.*;

import java.util.List;

@Entity
@Table (name = "users")
public class User {

    @Id
    @GeneratedValue (strategy = GenerationType.IDENTITY)
private Long id;

    @Column(name = "username")
    private String userName;
    private String email;
    private String password;
    private String role;

    @OneToMany(mappedBy = "user")
    private List<Card> cards;

    public User() {}


public User(String userName, String email, String password, String role ) {
        this.userName = userName;
        this.email = email;
        this.password = password;
        this.role = role;
}

//геттеры и сеттеры
    public Long getId() {
        return id;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }
    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }
}
