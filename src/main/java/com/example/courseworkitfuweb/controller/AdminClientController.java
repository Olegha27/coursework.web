package com.example.courseworkitfuweb.controller;

import com.example.courseworkitfuweb.model.Client;
import com.example.courseworkitfuweb.repository.ClientRepository;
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
@RequestMapping("/admin/clients")
public class AdminClientController {
    private final ClientRepository clientRepository;
    private final PasswordEncoder passwordEncoder;
    private final CurrentUserService currentUserService;

    @Autowired
    public AdminClientController(ClientRepository clientRepository, PasswordEncoder passwordEncoder, CurrentUserService currentUserService) {
        this.clientRepository = clientRepository;
        this.passwordEncoder = passwordEncoder;
        this.currentUserService = currentUserService;
    }

    // LIST CLIENTS
    @GetMapping
    public String listClients(Model model) {
        model.addAttribute("clients", clientRepository.findAll());
        model.addAttribute("currentUser", currentUserService.getCurrentAdmin());
        return "admin/admin-clients";
    }

    // SHOW CREATE FORM
    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("client", new Client());
        model.addAttribute("currentUser", currentUserService.getCurrentAdmin());
        return "admin/admin-client-form";
    }

    // CREATE CLIENT
    @PostMapping
    public String createClient(@ModelAttribute Client client, RedirectAttributes redirectAttributes) {
        if (client.getPassword() != null && !client.getPassword().isEmpty()) {
            client.setPassword(passwordEncoder.encode(client.getPassword()));
        }
        if (client.getDateCreated() == null) {
            client.setDateCreated(LocalDateTime.now());
        }
        clientRepository.save(client);
        redirectAttributes.addFlashAttribute("successMessage", "Client created successfully.");
        return "redirect:/admin/clients";
    }

    // SHOW EDIT FORM
    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable int id, Model model, RedirectAttributes redirectAttributes) {
        Client client = clientRepository.findById(id).orElse(null);
        if (client == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Client not found.");
            return "redirect:/admin/clients";
        }
        model.addAttribute("client", client);
        model.addAttribute("currentUser", currentUserService.getCurrentAdmin());
        return "admin/admin-client-form";
    }

    // UPDATE CLIENT
    @PostMapping("/{id}/edit")
    public String updateClient(@PathVariable int id, @ModelAttribute Client client, RedirectAttributes redirectAttributes) {
        Client existing = clientRepository.findById(id).orElse(null);
        if (existing == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Client not found.");
            return "redirect:/admin/clients";
        }
        existing.setUsername(client.getUsername());
        existing.setPhoneNum(client.getPhoneNum());
        existing.setEmail(client.getEmail());
        existing.setName(client.getName());
        existing.setSurname(client.getSurname());
        existing.setCardNo(client.getCardNo());
        existing.setAddress(client.getAddress());
        existing.setDateOfBirth(client.getDateOfBirth());
        existing.setBalance(client.getBalance());
        existing.setActive(client.isActive());
        if (client.getPassword() != null && !client.getPassword().isEmpty()) {
            existing.setPassword(passwordEncoder.encode(client.getPassword()));
        }
        clientRepository.save(existing);
        redirectAttributes.addFlashAttribute("successMessage", "Client updated successfully.");
        return "redirect:/admin/clients";
    }

    // DELETE CLIENT
    @PostMapping("/{id}/delete")
    public String deleteClient(@PathVariable int id, RedirectAttributes redirectAttributes) {
        clientRepository.deleteById(id);
        redirectAttributes.addFlashAttribute("successMessage", "Client deleted successfully.");
        return "redirect:/admin/clients";
    }
}
