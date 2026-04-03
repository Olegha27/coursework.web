package com.example.courseworkitfuweb.controller;

import com.example.courseworkitfuweb.dto.CustomerRegistrationForm;
import com.example.courseworkitfuweb.dto.DriverRegistrationForm;
import com.example.courseworkitfuweb.model.VehicleType;
import com.example.courseworkitfuweb.service.UserRegistrationService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class AuthController {
    private final UserRegistrationService userRegistrationService;

    public AuthController(UserRegistrationService userRegistrationService) {
        this.userRegistrationService = userRegistrationService;
    }

    @GetMapping("/login")
    public String login(Model model, HttpSession session) {
        Object error = session.getAttribute("error");
        if (error != null) {
            model.addAttribute("sessionError", error.toString());
            session.removeAttribute("error");
        }
        return "login";
    }

    @GetMapping("/register/customer")
    public String customerRegisterPage(Model model) {
        model.addAttribute("form", new CustomerRegistrationForm());
        return "register-customer";
    }

    @PostMapping("/register/customer")
    public String registerCustomer(@Valid @ModelAttribute("form") CustomerRegistrationForm form,
                                   BindingResult bindingResult,
                                   Model model) {
        if (userRegistrationService.usernameExists(form.getUsername())) {
            bindingResult.rejectValue("username", "duplicate", "Username already exists.");
        }
        if (bindingResult.hasErrors()) {
            return "register-customer";
        }
        userRegistrationService.registerCustomer(form);
        model.addAttribute("successMessage", "Customer account created. You can now log in.");
        model.addAttribute("form", new CustomerRegistrationForm());
        return "register-customer";
    }

    @GetMapping("/register/driver")
    public String driverRegisterPage(Model model) {
        model.addAttribute("form", new DriverRegistrationForm());
        model.addAttribute("vehicleTypes", VehicleType.values());
        return "register-driver";
    }

    @PostMapping("/register/driver")
    public String registerDriver(@Valid @ModelAttribute("form") DriverRegistrationForm form,
                                 BindingResult bindingResult,
                                 Model model) {
        if (userRegistrationService.usernameExists(form.getUsername())) {
            bindingResult.rejectValue("username", "duplicate", "Username already exists.");
        }
        if (bindingResult.hasErrors()) {
            model.addAttribute("vehicleTypes", VehicleType.values());
            return "register-driver";
        }
        userRegistrationService.registerDriver(form);
        model.addAttribute("successMessage", "Driver account created. You can now log in.");
        model.addAttribute("form", new DriverRegistrationForm());
        model.addAttribute("vehicleTypes", VehicleType.values());
        return "register-driver";
    }
}
