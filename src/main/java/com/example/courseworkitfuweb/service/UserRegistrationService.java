package com.example.courseworkitfuweb.service;

import com.example.courseworkitfuweb.dto.CustomerRegistrationForm;
import com.example.courseworkitfuweb.dto.DriverRegistrationForm;
import com.example.courseworkitfuweb.model.Client;
import com.example.courseworkitfuweb.model.Driver;
import com.example.courseworkitfuweb.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class UserRegistrationService {
    private final UserRepository userRepository;

    public UserRegistrationService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public boolean usernameExists(String username) {
        return userRepository.existsByUsername(username);
    }

    @Transactional
    public Client registerCustomer(CustomerRegistrationForm form) {
        Client client = new Client();
        client.setUsername(form.getUsername());
        client.setPassword(PasswordUtils.hashPassword(form.getPassword()));
        client.setName(form.getName());
        client.setSurname(form.getSurname());
        client.setAddress(form.getAddress());
        client.setEmail(form.getEmail());
        client.setPhoneNum(form.getPhoneNum());
        client.setAdmin(false);
        client.setActive(true);
        client.setDateCreated(LocalDateTime.now());
        client.setBonusPoints(0);
        client.setBalance(0.0);
        return userRepository.save(client);
    }

    @Transactional
    public Driver registerDriver(DriverRegistrationForm form) {
        Driver driver = new Driver();
        driver.setUsername(form.getUsername());
        driver.setPassword(PasswordUtils.hashPassword(form.getPassword()));
        driver.setName(form.getName());
        driver.setSurname(form.getSurname());
        driver.setDriverLicence(form.getDriverLicence());
        driver.setVehicleType(form.getVehicleType());
        driver.setVehiclePlateNumber(form.getVehiclePlateNumber());
        driver.setEmail(form.getEmail());
        driver.setPhoneNum(form.getPhoneNum());
        driver.setAdmin(false);
        driver.setActive(true);
        driver.setAvailable(true);
        driver.setDateCreated(LocalDateTime.now());
        return userRepository.save(driver);
    }
}
