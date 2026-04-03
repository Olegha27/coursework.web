package com.example.courseworkitfuweb.controller;

import com.example.courseworkitfuweb.dto.ReviewForm;
import com.example.courseworkitfuweb.model.*;
import com.example.courseworkitfuweb.repository.*;
import com.example.courseworkitfuweb.service.CurrentUserService;
import com.example.courseworkitfuweb.service.LoyaltyService;
import com.example.courseworkitfuweb.service.ReviewService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.util.List;

@Controller
@RequestMapping
public class ReviewController {

    private final ReviewService reviewService;
    private final ReviewRepository reviewRepository;
    private final RestaurantRepository restaurantRepository;
    private final UserRepository userRepository;
    private final FoodOrderRepository foodOrderRepository;
    private final CurrentUserService currentUserService;
    private final LoyaltyService loyaltyService;

    public ReviewController(ReviewService reviewService,
                            ReviewRepository reviewRepository,
                            RestaurantRepository restaurantRepository,
                            UserRepository userRepository,
                            FoodOrderRepository foodOrderRepository,
                            CurrentUserService currentUserService,
                            LoyaltyService loyaltyService) {
        this.reviewService = reviewService;
        this.reviewRepository = reviewRepository;
        this.restaurantRepository = restaurantRepository;
        this.userRepository = userRepository;
        this.foodOrderRepository = foodOrderRepository;
        this.currentUserService = currentUserService;
        this.loyaltyService = loyaltyService;
    }

    // ============================= RESTAURANT REVIEWS =============================

    @GetMapping("/customer/restaurants/{restaurantId}/reviews")
    public String restaurantReviews(@PathVariable int restaurantId, Model model) {
        Restaurant restaurant = restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new IllegalArgumentException("Restaurant not found"));

        List<Review> reviews = reviewService.getRestaurantReviews(restaurantId);
        double averageRating = reviewRepository.getAverageRatingForRestaurant(restaurantId).orElse(0.0);

        model.addAttribute("restaurant", restaurant);
        model.addAttribute("reviews", reviews);
        model.addAttribute("averageRating", String.format("%.1f", averageRating));
        model.addAttribute("currentUser", currentUserService.getCurrentClient());
        return "customer-restaurant-reviews";
    }

    @GetMapping("/customer/orders/{orderId}/review-restaurant")
    public String reviewRestaurantForm(@PathVariable int orderId, Model model, RedirectAttributes redirectAttributes) {
        FoodOrder order = foodOrderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Order not found"));

        User currentUser = currentUserService.getCurrentUser();
        if (order.getBuyer().getId() != currentUser.getId()) {
            redirectAttributes.addFlashAttribute("errorMessage", "You can only review your own orders.");
            return "redirect:/customer/orders";
        }

        if (order.getStatus() != com.example.courseworkitfuweb.model.OrderStatus.DELIVERED) {
            redirectAttributes.addFlashAttribute("errorMessage", "You can only review delivered orders.");
            return "redirect:/customer/orders";
        }

        // Check if already reviewed
        if (reviewRepository.existsByReviewerAndRestaurant(currentUser.getId(), order.getRestaurant().getId())) {
            redirectAttributes.addFlashAttribute("errorMessage", "You have already reviewed this restaurant.");
            return "redirect:/customer/orders";
        }

        model.addAttribute("order", order);
        model.addAttribute("reviewForm", new ReviewForm());
        model.addAttribute("currentUser", currentUser);
        return "customer-review-restaurant";
    }

    @PostMapping("/customer/orders/{orderId}/review-restaurant")
    public String submitRestaurantReview(@PathVariable int orderId,
                                         @Valid @ModelAttribute ReviewForm reviewForm,
                                         BindingResult bindingResult,
                                         RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Please fill in all fields correctly.");
            return "redirect:/customer/orders/" + orderId + "/review-restaurant";
        }

        FoodOrder order = foodOrderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Order not found"));

        User currentUser = currentUserService.getCurrentUser();

        try {
            reviewService.createRestaurantReview(
                    currentUser,
                    order.getRestaurant(),
                    reviewForm.getTitle(),
                    reviewForm.getText(),
                    reviewForm.getRating()
            );
            redirectAttributes.addFlashAttribute("successMessage", "Thank you for your review!");
        } catch (IllegalStateException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }

        return "redirect:/customer/orders";
    }

    // ============================= DRIVER REVIEWS =============================

    @GetMapping("/customer/orders/{orderId}/review-driver")
    public String reviewDriverForm(@PathVariable int orderId, Model model, RedirectAttributes redirectAttributes) {
        FoodOrder order = foodOrderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Order not found"));

        if (order.getDeliveryPerson() == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "This order has no driver.");
            return "redirect:/customer/orders";
        }

        User currentUser = currentUserService.getCurrentUser();
        if (order.getBuyer().getId() != currentUser.getId()) {
            redirectAttributes.addFlashAttribute("errorMessage", "You can only review your own orders.");
            return "redirect:/customer/orders";
        }

        if (order.getStatus() != com.example.courseworkitfuweb.model.OrderStatus.DELIVERED) {
            redirectAttributes.addFlashAttribute("errorMessage", "You can only review delivered orders.");
            return "redirect:/customer/orders";
        }

        if (reviewRepository.existsByReviewerAndDriver(currentUser.getId(), order.getDeliveryPerson().getId())) {
            redirectAttributes.addFlashAttribute("errorMessage", "You have already reviewed this driver.");
            return "redirect:/customer/orders";
        }

        model.addAttribute("order", order);
        model.addAttribute("reviewForm", new ReviewForm());
        model.addAttribute("currentUser", currentUser);
        return "customer-review-driver";
    }

    @PostMapping("/customer/orders/{orderId}/review-driver")
    public String submitDriverReview(@PathVariable int orderId,
                                      @Valid @ModelAttribute ReviewForm reviewForm,
                                      BindingResult bindingResult,
                                      RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Please fill in all fields correctly.");
            return "redirect:/customer/orders/" + orderId + "/review-driver";
        }

        FoodOrder order = foodOrderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Order not found"));

        User currentUser = currentUserService.getCurrentUser();

        try {
            reviewService.createDriverReview(
                    currentUser,
                    order.getDeliveryPerson(),
                    reviewForm.getText(),
                    reviewForm.getRating()
            );
            redirectAttributes.addFlashAttribute("successMessage", "Thank you for your review!");
        } catch (IllegalStateException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }

        return "redirect:/customer/orders";
    }

    // ============================= CUSTOMER REVIEWS (BY DRIVER/RESTAURANT) =============================

    @GetMapping("/driver/orders/{orderId}/review-customer")
    public String reviewCustomerForm(@PathVariable int orderId, Model model, RedirectAttributes redirectAttributes) {
        FoodOrder order = foodOrderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Order not found"));

        Driver driver = currentUserService.getCurrentDriver();
        if (order.getDeliveryPerson().getId() != driver.getId()) {
            redirectAttributes.addFlashAttribute("errorMessage", "You can only review orders you delivered.");
            return "redirect:/driver/my-orders";
        }

        if (order.getStatus() != com.example.courseworkitfuweb.model.OrderStatus.DELIVERED) {
            redirectAttributes.addFlashAttribute("errorMessage", "You can only review delivered orders.");
            return "redirect:/driver/my-orders";
        }

        model.addAttribute("order", order);
        model.addAttribute("reviewForm", new ReviewForm());
        model.addAttribute("currentUser", driver);
        return "driver-review-customer";
    }

    @PostMapping("/driver/orders/{orderId}/review-customer")
    public String submitCustomerReview(@PathVariable int orderId,
                                       @Valid @ModelAttribute ReviewForm reviewForm,
                                       BindingResult bindingResult,
                                       RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Please fill in all fields correctly.");
            return "redirect:/driver/orders/" + orderId + "/review-customer";
        }

        FoodOrder order = foodOrderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Order not found"));

        Driver driver = currentUserService.getCurrentDriver();

        try {
            reviewService.createClientReview(
                    driver,
                    order.getBuyer(),
                    reviewForm.getText(),
                    reviewForm.getRating()
            );
            redirectAttributes.addFlashAttribute("successMessage", "Thank you for your review!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }

        return "redirect:/driver/my-orders";
    }

    // ============================= VIEW REVIEWS =============================

    @GetMapping("/customer/profile/reviews")
    public String myReviews(Model model) {
        Client client = currentUserService.getCurrentClient();
        List<Review> myReviews = reviewService.getUserReviews(client.getId());

        model.addAttribute("currentUser", client);
        model.addAttribute("reviews", myReviews);
        model.addAttribute("loyaltyPoints", loyaltyService.getClientPoints(client.getId()));
        model.addAttribute("loyaltyTier", loyaltyService.getLoyaltyTier(client.getId()));
        return "customer-my-reviews";
    }

    @GetMapping("/restaurant/reviews")
    public String restaurantReviewsOwn(Model model, Principal principal) {
        User user = userRepository.findByUsername(principal.getName()).orElse(null);
        if (!(user instanceof Restaurant restaurant)) {
            return "redirect:/login";
        }

        List<Review> reviews = reviewService.getRestaurantReviews(restaurant.getId());
        double averageRating = reviewRepository.getAverageRatingForRestaurant(restaurant.getId()).orElse(0.0);

        // Get review statistics
        ReviewService.RestaurantReviewStats stats = reviewService.getRestaurantReviewStats(restaurant.getId());

        model.addAttribute("restaurant", restaurant);
        model.addAttribute("reviews", reviews);
        model.addAttribute("averageRating", String.format("%.1f", averageRating));
        model.addAttribute("totalReviews", stats.getTotalReviews());
        model.addAttribute("fiveStarReviews", stats.getFiveStarReviews());
        model.addAttribute("recentReviews", stats.getRecentReviews());
        model.addAttribute("starDistribution", stats.getStarDistribution());
        model.addAttribute("currentUser", restaurant);

        return "restaurant-reviews";
    }
}
