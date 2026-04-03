package com.example.courseworkitfuweb.service;

import com.example.courseworkitfuweb.cart.Cart;
import com.example.courseworkitfuweb.dto.CheckoutForm;
import com.example.courseworkitfuweb.model.*;
import com.example.courseworkitfuweb.repository.DishRepository;
import com.example.courseworkitfuweb.repository.FoodOrderRepository;
import com.example.courseworkitfuweb.repository.NotificationRepository;
import com.example.courseworkitfuweb.repository.RestaurantRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


import com.example.courseworkitfuweb.model.Notification;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class CustomerOrderService {
    private final DishRepository dishRepository;
    private final RestaurantRepository restaurantRepository;
    private final FoodOrderRepository foodOrderRepository;
    private final NotificationRepository notificationRepository;


    public CustomerOrderService(DishRepository dishRepository,
                                RestaurantRepository restaurantRepository,
                                FoodOrderRepository foodOrderRepository,
                                NotificationRepository notificationRepository) {
        this.dishRepository = dishRepository;
        this.restaurantRepository = restaurantRepository;
        this.foodOrderRepository = foodOrderRepository;
        this.notificationRepository = notificationRepository;
    }

    public Dish getDish(int dishId) {
        return dishRepository.findById(dishId)
                .orElseThrow(() -> new IllegalArgumentException("Dish not found."));
    }

    public List<Dish> getRestaurantDishes(int restaurantId) {
        return dishRepository.findByRestaurantIdAndIsAvailableTrueOrderByTitleAsc(restaurantId);
    }

    @Transactional
    public FoodOrder createOrder(Client buyer, Cart cart, CheckoutForm form) {
        if (cart.getItems().isEmpty() || cart.getRestaurantId() == null) {
            throw new IllegalStateException("Cart is empty.");
        }

        Restaurant restaurant = restaurantRepository.findById(cart.getRestaurantId())
                .orElseThrow(() -> new IllegalArgumentException("Restaurant not found."));

        FoodOrder order = new FoodOrder();
        order.setBuyer(buyer);
        order.setRestaurant(restaurant);
        order.setCreatedAt(LocalDateTime.now());
        order.setStatus(OrderStatus.PENDING);
        order.setCuisine(null);
        order.setDeliveryFee(2.99);
        order.setPaymentMethod(form.getPaymentMethod());
        order.setEstimatedDeliveryMin(40);
        order.setSpecialInstructions(form.getSpecialInstructions());
        order.setTotalPrice(cart.getSubtotal() + order.getDeliveryFee());

        order = foodOrderRepository.saveAndFlush(order);

        List<Dish> items = new ArrayList<>();
        for (var line : cart.getItems()) {
            for (int i = 0; i < line.getQuantity(); i++) {
                items.add(line.getDish());
            }
        }
        order.setItems(items);
        order = foodOrderRepository.save(order);

        Notification notification = new Notification();
        notification.setUser(order.getRestaurant());
        notification.setText("New order #" + order.getId() + " has been created.");
        notification.setCreatedAt(LocalDateTime.now());
        notification.setRead(false);
        notificationRepository.save(notification);

        return order;
    }
}