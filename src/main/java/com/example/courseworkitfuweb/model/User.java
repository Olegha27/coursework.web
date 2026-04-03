package com.example.courseworkitfuweb.model;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "User")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "DTYPE")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    protected int id;

    @Column(unique = true)
    protected String username;
    protected String password;
    protected String email;
    protected LocalDateTime dateCreated;
    protected boolean isAdmin;
    protected boolean isActive;
    protected String phoneNum;

    public User() {
    }

    public User(String username, String password) {
        this.username = username;
        this.password = password;
        this.isActive = true;
    }

    public User(String username, String password, String phoneNum) {
        this.username = username;
        this.password = password;
        this.phoneNum = phoneNum;
        this.isActive = true;
    }

    public User(String username, String password, String phoneNum, String email) {
        this.username = username;
        this.password = password;
        this.phoneNum = phoneNum;
        this.email = email;
        this.isActive = true;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public LocalDateTime getDateCreated() { return dateCreated; }
    public void setDateCreated(LocalDateTime dateCreated) { this.dateCreated = dateCreated; }
    public boolean isAdmin() { return isAdmin; }
    public void setAdmin(boolean admin) { isAdmin = admin; }
    public boolean isActive() { return isActive; }
    public void setActive(boolean active) { isActive = active; }
    public String getPhoneNum() { return phoneNum; }
    public void setPhoneNum(String phoneNum) { this.phoneNum = phoneNum; }

    public String getRoleName() {
        if (isAdmin) return "ADMIN";
        if (this instanceof Restaurant) return "RESTAURANT";
        if (this instanceof Driver) return "DRIVER";
        if (this instanceof Client) return "CLIENT";
        return "USER";
    }

    public boolean canUseWeb() {
        return this instanceof Client || this instanceof Driver;
    }

    public String displayName() {
        if (this instanceof Client client) {
            return (safe(client.getName()) + " " + safe(client.getSurname())).trim();
        }
        if (this instanceof Driver driver) {
            return (safe(driver.getName()) + " " + safe(driver.getSurname())).trim();
        }
        return username;
    }

    private String safe(String value) {
        return value == null ? "" : value;
    }
}