package com.example.courseworkitfuweb.controller;

import com.example.courseworkitfuweb.model.Dish;
import com.example.courseworkitfuweb.repository.DishRepository;
import com.example.courseworkitfuweb.repository.RestaurantRepository;
import com.example.courseworkitfuweb.service.CurrentUserService;
import com.example.courseworkitfuweb.service.DynamicPricingService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDateTime;

@Controller
@RequestMapping("/restaurant")
public class RestaurantMenuController {
    private final RestaurantRepository restaurantRepository;
    private final DishRepository dishRepository;
    private final CurrentUserService currentUserService;
    private final DynamicPricingService dynamicPricingService;

    public RestaurantMenuController(RestaurantRepository restaurantRepository,
                                    DishRepository dishRepository,
                                    CurrentUserService currentUserService,
                                    DynamicPricingService dynamicPricingService) {
        this.restaurantRepository = restaurantRepository;
        this.dishRepository = dishRepository;
        this.currentUserService = currentUserService;
        this.dynamicPricingService = dynamicPricingService;
    }

    // MENU LIST
    @GetMapping("/menu")
    public String menu(Model model) {
        // GET CURRENT RESTAURANT
        var restaurant = currentUserService.getCurrentRestaurant();
        // LOAD DISHES
        var allDishes = dishRepository.findByRestaurantIdOrderByCategoryAscTitleAsc(restaurant.getId());
        model.addAttribute("restaurant", restaurant);
        model.addAttribute("dishes", allDishes);
        model.addAttribute("currentUser", restaurant);
        return "restaurant-menu";
    }

    // TOGGLE DISH AVAILABILITY
    @PostMapping("/menu/toggle/{dishId}")
    public String toggleDishAvailability(@PathVariable int dishId, RedirectAttributes redirectAttributes) {
        var restaurant = currentUserService.getCurrentRestaurant();
        Dish dish = dishRepository.findById(dishId)
                .orElseThrow(() -> new IllegalArgumentException("Dish not found"));
        if (dish.getRestaurant().getId() != restaurant.getId()) {
            throw new IllegalStateException("Invalid dish");
        }
        dish.setAvailable(!dish.isAvailable());
        dishRepository.save(dish);
        redirectAttributes.addFlashAttribute("successMessage", "Dish availability updated.");
        return "redirect:/restaurant/menu";
    }

    // SHOW ADD DISH FORM
    @GetMapping("/menu/add")
    public String addDishForm(Model model) {
        var restaurant = currentUserService.getCurrentRestaurant();
        model.addAttribute("restaurant", restaurant);
        model.addAttribute("dish", new Dish());
        model.addAttribute("currentUser", restaurant);
        return "restaurant-add-dish";
    }

    // ADD NEW DISH
    @PostMapping("/menu/add")
    public String addDish(@ModelAttribute Dish dish, RedirectAttributes redirectAttributes) {
        var restaurant = currentUserService.getCurrentRestaurant();
        dish.setRestaurant(restaurant);
        dish.setAvailable(true);
        float basePrice = dish.getPrice();
        double multiplier = dynamicPricingService.getCurrentMultiplier();
        dish.setPrice((float) (basePrice * multiplier));
        dishRepository.save(dish);
        redirectAttributes.addFlashAttribute("successMessage", "New dish added successfully.");
        return "redirect:/restaurant/menu";
    }

    // SHOW EDIT DISH FORM
    @GetMapping("/menu/edit/{dishId}")
    public String editDishForm(@PathVariable int dishId, Model model, RedirectAttributes redirectAttributes) {
        var restaurant = currentUserService.getCurrentRestaurant();
        Dish dish = dishRepository.findById(dishId)
                .orElseThrow(() -> new IllegalArgumentException("Dish not found"));
        if (dish.getRestaurant().getId() != restaurant.getId()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Invalid dish");
            return "redirect:/restaurant/menu";
        }
        model.addAttribute("restaurant", restaurant);
        model.addAttribute("dish", dish);
        model.addAttribute("currentUser", restaurant);
        return "restaurant-edit-dish";
    }

    // UPDATE DISH
    @PostMapping("/menu/edit/{dishId}")
    public String editDish(@PathVariable int dishId, @ModelAttribute Dish updatedDish,
                           RedirectAttributes redirectAttributes) {
        var restaurant = currentUserService.getCurrentRestaurant();
        Dish existingDish = dishRepository.findById(dishId)
                .orElseThrow(() -> new IllegalArgumentException("Dish not found"));
        if (existingDish.getRestaurant().getId() != restaurant.getId()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Invalid dish");
            return "redirect:/restaurant/menu";
        }
        existingDish.setTitle(updatedDish.getTitle());
        existingDish.setDescription(updatedDish.getDescription());
        existingDish.setCategory(updatedDish.getCategory());
        existingDish.setCalories(updatedDish.getCalories());
        existingDish.setWeight(updatedDish.getWeight());
        existingDish.setPreparationTimeMin(updatedDish.getPreparationTimeMin());
        float basePrice = updatedDish.getPrice();
        double multiplier = dynamicPricingService.getCurrentMultiplier();
        existingDish.setPrice((float) (basePrice * multiplier));
        dishRepository.save(existingDish);
        redirectAttributes.addFlashAttribute("successMessage", "Dish updated successfully.");
        return "redirect:/restaurant/menu";
    }

    // DELETE DISH
    @PostMapping("/menu/delete/{dishId}")
    public String deleteDish(@PathVariable int dishId, RedirectAttributes redirectAttributes) {
        var restaurant = currentUserService.getCurrentRestaurant();
        Dish dish = dishRepository.findById(dishId)
                .orElseThrow(() -> new IllegalArgumentException("Dish not found"));
        if (dish.getRestaurant().getId() != restaurant.getId()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Invalid dish");
            return "redirect:/restaurant/menu";
        }
        dishRepository.delete(dish);
        redirectAttributes.addFlashAttribute("successMessage", "Dish deleted successfully.");
        return "redirect:/restaurant/menu";
    }
}
