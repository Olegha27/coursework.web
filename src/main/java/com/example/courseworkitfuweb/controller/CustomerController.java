package com.example.courseworkitfuweb.controller;

import com.example.courseworkitfuweb.cart.Cart;
import com.example.courseworkitfuweb.dto.CheckoutForm;
import com.example.courseworkitfuweb.model.Client;
import com.example.courseworkitfuweb.model.Dish;
import com.example.courseworkitfuweb.model.Restaurant;
import com.example.courseworkitfuweb.repository.FoodOrderRepository;
import com.example.courseworkitfuweb.repository.RestaurantRepository;
import com.example.courseworkitfuweb.service.CurrentUserService;
import com.example.courseworkitfuweb.service.CustomerOrderService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/customer")
public class CustomerController {
    private final RestaurantRepository restaurantRepository;
    private final FoodOrderRepository foodOrderRepository;
    private final CurrentUserService currentUserService;
    private final CustomerOrderService customerOrderService;

    public CustomerController(RestaurantRepository restaurantRepository,
                              FoodOrderRepository foodOrderRepository,
                              CurrentUserService currentUserService,
                              CustomerOrderService customerOrderService) {
        this.restaurantRepository = restaurantRepository;
        this.foodOrderRepository = foodOrderRepository;
        this.currentUserService = currentUserService;
        this.customerOrderService = customerOrderService;
    }

    @GetMapping("/restaurants")
    public String restaurants(Model model) {
        List<Restaurant> restaurants = restaurantRepository.findByOrderByUsernameAsc();
        long openCount = restaurants.stream().filter(Restaurant::isOpen).count();

        model.addAttribute("restaurants", restaurants);
        model.addAttribute("openRestaurantCount", openCount);
        model.addAttribute("currentUser", currentUserService.getCurrentClient());
        return "customer-restaurants";
    }

    @GetMapping("/restaurants/{restaurantId}")
    public String restaurantDetails(@PathVariable int restaurantId, Model model) {
        model.addAttribute("restaurant", restaurantRepository.findById(restaurantId).orElseThrow());
        model.addAttribute("dishes", customerOrderService.getRestaurantDishes(restaurantId));
        model.addAttribute("currentUser", currentUserService.getCurrentClient());
        return "customer-restaurant-details";
    }

    @PostMapping("/cart/add/{dishId}")
    public String addToCart(@PathVariable int dishId, HttpSession session, RedirectAttributes redirectAttributes) {
        Cart cart = getOrCreateCart(session);
        Dish dish = customerOrderService.getDish(dishId);
        try {
            cart.addDish(dish);
            redirectAttributes.addFlashAttribute("successMessage", "Dish added to cart.");
        } catch (IllegalStateException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/customer/restaurants/" + dish.getRestaurant().getId();
    }

    @GetMapping("/cart")
    public String cart(HttpSession session, Model model) {
        Cart cart = getOrCreateCart(session);
        model.addAttribute("cart", cart);
        model.addAttribute("checkoutForm", new CheckoutForm());
        model.addAttribute("currentUser", currentUserService.getCurrentClient());
        return "customer-cart";
    }

    @PostMapping("/cart/remove/{dishId}")
    public String removeFromCart(@PathVariable int dishId, HttpSession session) {
        getOrCreateCart(session).removeDish(dishId);
        return "redirect:/customer/cart";
    }

    @PostMapping("/checkout")
    public String checkout(@ModelAttribute CheckoutForm checkoutForm,
                           HttpSession session,
                           RedirectAttributes redirectAttributes) {
        Cart cart = getOrCreateCart(session);
        Client client = currentUserService.getCurrentClient();

        if (cart.getItems() == null || cart.getItems().isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Cart is empty.");
            return "redirect:/customer/cart";
        }

        try {
            customerOrderService.createOrder(client, cart, checkoutForm);
            cart.clear();
            redirectAttributes.addFlashAttribute("successMessage", "Order created successfully.");
            return "redirect:/customer/orders";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Something went wrong: " + e.getMessage());
            return "redirect:/customer/cart";
        }
    }

    @GetMapping("/orders")
    public String orders(Model model) {
        Client client = currentUserService.getCurrentClient();
        model.addAttribute("orders", foodOrderRepository.findByBuyerIdOrderByCreatedAtDesc(client.getId()));
        model.addAttribute("currentUser", client);
        return "customer-orders";
    }

    @GetMapping("/profile")
    public String profile(Model model) {
        model.addAttribute("currentUser", currentUserService.getCurrentClient());
        return "customer-profile";
    }

    private Cart getOrCreateCart(HttpSession session) {
        Cart cart = (Cart) session.getAttribute("cart");
        if (cart == null) {
            cart = new Cart();
            session.setAttribute("cart", cart);
        }
        return cart;
    }
}