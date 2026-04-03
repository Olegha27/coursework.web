package com.example.courseworkitfuweb.controller;

import com.example.courseworkitfuweb.model.Driver;
import com.example.courseworkitfuweb.model.VehicleType;
import com.example.courseworkitfuweb.repository.DriverRepository;
import com.example.courseworkitfuweb.service.CurrentUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDateTime;
import java.util.List;

@Controller
@RequestMapping("/admin/drivers")
public class AdminDriverController {
    private final DriverRepository driverRepository;
    private final PasswordEncoder passwordEncoder;
    private final CurrentUserService currentUserService;

    @Autowired
    public AdminDriverController(DriverRepository driverRepository, PasswordEncoder passwordEncoder, CurrentUserService currentUserService) {
        this.driverRepository = driverRepository;
        this.passwordEncoder = passwordEncoder;
        this.currentUserService = currentUserService;
    }

    // LIST DRIVERS
    @GetMapping
    public String listDrivers(Model model) {
        model.addAttribute("drivers", driverRepository.findAll());
        model.addAttribute("currentUser", currentUserService.getCurrentAdmin());
        return "admin/admin-drivers";
    }

    // SHOW CREATE FORM
    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("driver", new Driver());
        model.addAttribute("currentUser", currentUserService.getCurrentAdmin());
        model.addAttribute("vehicleTypes", VehicleType.values());
        return "admin/admin-driver-form";
    }

    // CREATE DRIVER
    @PostMapping
    public String createDriver(@ModelAttribute Driver driver, RedirectAttributes redirectAttributes) {
        if (driver.getPassword() != null && !driver.getPassword().isEmpty()) {
            driver.setPassword(passwordEncoder.encode(driver.getPassword()));
        }
        if (driver.getDateCreated() == null) {
            driver.setDateCreated(LocalDateTime.now());
        }
        driver.setAvailable(true);
        driverRepository.save(driver);
        redirectAttributes.addFlashAttribute("successMessage", "Driver created successfully.");
        return "redirect:/admin/drivers";
    }

    // SHOW EDIT FORM
    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable int id, Model model, RedirectAttributes redirectAttributes) {
        Driver driver = driverRepository.findById(id).orElse(null);
        if (driver == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Driver not found.");
            return "redirect:/admin/drivers";
        }
        model.addAttribute("driver", driver);
        model.addAttribute("currentUser", currentUserService.getCurrentAdmin());
        model.addAttribute("vehicleTypes", VehicleType.values());
        return "admin/admin-driver-form";
    }

    // UPDATE DRIVER
    @PostMapping("/{id}/edit")
    public String updateDriver(@PathVariable int id, @ModelAttribute Driver driver, RedirectAttributes redirectAttributes) {
        Driver existing = driverRepository.findById(id).orElse(null);
        if (existing == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Driver not found.");
            return "redirect:/admin/drivers";
        }
        existing.setUsername(driver.getUsername());
        existing.setPhoneNum(driver.getPhoneNum());
        existing.setEmail(driver.getEmail());
        existing.setName(driver.getName());
        existing.setSurname(driver.getSurname());
        existing.setDriverLicence(driver.getDriverLicence());
        existing.setVehicleType(driver.getVehicleType());
        existing.setBirthDate(driver.getBirthDate());
        existing.setVehiclePlateNumber(driver.getVehiclePlateNumber());
        existing.setAvailable(driver.isAvailable());
        if (driver.getPassword() != null && !driver.getPassword().isEmpty()) {
            existing.setPassword(passwordEncoder.encode(driver.getPassword()));
        }
        driverRepository.save(existing);
        redirectAttributes.addFlashAttribute("successMessage", "Driver updated successfully.");
        return "redirect:/admin/drivers";
    }

    // DELETE DRIVER
    @PostMapping("/{id}/delete")
    public String deleteDriver(@PathVariable int id, RedirectAttributes redirectAttributes) {
        driverRepository.deleteById(id);
        redirectAttributes.addFlashAttribute("successMessage", "Driver deleted successfully.");
        return "redirect:/admin/drivers";
    }
}
