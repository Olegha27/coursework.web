package com.example.courseworkitfuweb.model;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

import java.time.LocalDate;

@Entity
@DiscriminatorValue("Client")
public class Client extends User {
    private String name;
    private String surname;
    private String cardNo;
    private Integer bonusPoints;
    private String address;
    private LocalDate dateOfBirth;
    private double balance;

    public Client() {
    }

    public Client(String username, String password, String phoneNum, String cardNo) {
        super(username, password, phoneNum);
        this.cardNo = cardNo;
    }

    public Client(String username, String password, String phoneNum, String cardNo, String address, LocalDate dateOfBirth) {
        super(username, password, phoneNum);
        this.cardNo = cardNo;
        this.address = address;
        this.dateOfBirth = dateOfBirth;
    }

    public String renderUserData() {
        return "Sveikas kliente: " + name + " " + surname;
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getSurname() { return surname; }
    public void setSurname(String surname) { this.surname = surname; }
    public String getCardNo() { return cardNo; }
    public void setCardNo(String cardNo) { this.cardNo = cardNo; }
    public Integer getBonusPoints() { return bonusPoints; }
    public void setBonusPoints(Integer bonusPoints) { this.bonusPoints = bonusPoints; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public LocalDate getDateOfBirth() { return dateOfBirth; }
    public void setDateOfBirth(LocalDate dateOfBirth) { this.dateOfBirth = dateOfBirth; }
    public double getBalance() { return balance; }
    public void setBalance(double balance) { this.balance = balance; }
}