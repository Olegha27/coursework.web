package com.example.courseworkitfuweb.controller;

import com.example.courseworkitfuweb.model.Restaurant;
import com.example.courseworkitfuweb.repository.RestaurantRepository;
import com.example.courseworkitfuweb.service.CurrentUserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalTime;

@Controller
@RequestMapping("/restaurant")
public class RestaurantProfileController {
    private final RestaurantRepository restaurantRepository;
    private final CurrentUserService currentUserService;

    public RestaurantProfileController(RestaurantRepository restaurantRepository,
                                       CurrentUserService currentUserService) {
        this.restaurantRepository = restaurantRepository;
        this.currentUserService = currentUserService;
    }

    // PROFILE VIEW
    @GetMapping("/profile")
    public String profile(Model model) {
        Restaurant restaurant = currentUserService.getCurrentRestaurant();
        model.addAttribute("restaurant", restaurant);
        model.addAttribute("currentUser", restaurant);
        return "restaurant-profile";
    }

    // UPDATE PROFILE
    @PostMapping("/profile")
    public String updateProfile(@RequestParam(required = false) String description,
                               @RequestParam(required = false) String openingTime,
                               @RequestParam(required = false) String closingTime,
                               @RequestParam(required = false) boolean isOpen,
                               RedirectAttributes redirectAttributes) {
        Restaurant restaurant = currentUserService.getCurrentRestaurant();
        if (description != null) {
            restaurant.setDescription(description.trim());
        }
        if (openingTime != null && !openingTime.isEmpty()) {
            restaurant.setOpeningTime(LocalTime.parse(openingTime));
        }
        if (closingTime != null && !closingTime.isEmpty()) {
            restaurant.setClosingTime(LocalTime.parse(closingTime));
        }
        restaurant.setOpen(isOpen);
        restaurantRepository.save(restaurant);
        redirectAttributes.addFlashAttribute("successMessage", "Profile updated successfully.");
        return "redirect:/restaurant/profile";
    }
}
