package com.example.courseworkitfuweb.controller;

import com.example.courseworkitfuweb.model.Driver;
import com.example.courseworkitfuweb.model.OrderStatus;
import com.example.courseworkitfuweb.service.CurrentUserService;
import com.example.courseworkitfuweb.service.DriverOrderService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/driver")
public class DriverController {
    private final DriverOrderService driverOrderService;
    private final CurrentUserService currentUserService;

    public DriverController(DriverOrderService driverOrderService, CurrentUserService currentUserService) {
        this.driverOrderService = driverOrderService;
        this.currentUserService = currentUserService;
    }

    @GetMapping("/orders/available")
    public String availableOrders(Model model) {
        model.addAttribute("orders", driverOrderService.getAvailableOrders());
        model.addAttribute("currentUser", currentUserService.getCurrentDriver());
        return "driver-available-orders";
    }

    @PostMapping("/orders/{orderId}/claim")
    public String claimOrder(@PathVariable int orderId, RedirectAttributes redirectAttributes) {
        Driver driver = currentUserService.getCurrentDriver();
        try {
            driverOrderService.claimOrder(orderId, driver);
            redirectAttributes.addFlashAttribute("successMessage", "Order claimed.");
        } catch (IllegalStateException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/driver/orders/available";
    }

    @GetMapping("/orders/my")
    public String myOrders(Model model) {
        Driver driver = currentUserService.getCurrentDriver();
        model.addAttribute("orders", driverOrderService.getDriverOrders(driver.getId()).stream()
                .filter(order -> order.getStatus() != OrderStatus.DELIVERED)
                .toList());
        model.addAttribute("currentUser", driver);
        return "driver-my-orders";
    }

    @GetMapping("/orders/history")
    public String history(Model model) {
        Driver driver = currentUserService.getCurrentDriver();
        model.addAttribute("orders", driverOrderService.getDriverOrders(driver.getId()).stream()
                .filter(order -> order.getStatus() == OrderStatus.DELIVERED)
                .toList());
        model.addAttribute("currentUser", driver);
        return "driver-history";
    }

    @GetMapping("/profile")
    public String profile(Model model) {
        model.addAttribute("currentUser", currentUserService.getCurrentDriver());
        return "driver-profile";
    }

    @PostMapping("/orders/{orderId}/complete")
    public String completeOrder(@PathVariable int orderId, RedirectAttributes redirectAttributes) {
        Driver driver = currentUserService.getCurrentDriver();
        try {
            driverOrderService.completeOrder(orderId, driver);
            redirectAttributes.addFlashAttribute("successMessage", "Order completed.");
        } catch (IllegalStateException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/driver/orders/my";
    }
}
