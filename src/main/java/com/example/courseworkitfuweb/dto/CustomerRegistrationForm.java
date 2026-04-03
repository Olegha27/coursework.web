package com.example.courseworkitfuweb.dto;

import jakarta.validation.constraints.NotBlank;

public class CustomerRegistrationForm {
    @NotBlank private String username;
    @NotBlank private String password;
    @NotBlank private String name;
    @NotBlank private String surname;
    @NotBlank private String address;
    private String email;
    private String phoneNum;

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getSurname() { return surname; }
    public void setSurname(String surname) { this.surname = surname; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPhoneNum() { return phoneNum; }
    public void setPhoneNum(String phoneNum) { this.phoneNum = phoneNum; }
}
