package com.example.courseworkitfuweb.cart;
//okay how to add that hole project to git hub
import com.example.courseworkitfuweb.model.Dish;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class Cart implements Serializable {
    private Integer restaurantId;
    private final List<CartLine> items = new ArrayList<>();

    public Integer getRestaurantId() {
        return restaurantId;
    }

    public List<CartLine> getItems() {
        return items;
    }

    public void addDish(Dish dish) {
        if (restaurantId == null) {
            restaurantId = dish.getRestaurant().getId();
        }
        if (!restaurantId.equals(dish.getRestaurant().getId())) {
            throw new IllegalStateException("You can order from only one restaurant at a time.");
        }
        for (CartLine item : items) {
            if (item.getDish().getId() == dish.getId()) {
                item.setQuantity(item.getQuantity() + 1);
                return;
            }
        }
        items.add(new CartLine(dish, 1));
    }

    public void removeDish(int dishId) {
        Iterator<CartLine> iterator = items.iterator();
        while (iterator.hasNext()) {
            CartLine line = iterator.next();
            if (line.getDish().getId() == dishId) {
                if (line.getQuantity() > 1) {
                    line.setQuantity(line.getQuantity() - 1);
                } else {
                    iterator.remove();
                }
                break;
            }
        }
        if (items.isEmpty()) {
            restaurantId = null;
        }
    }

    public double getSubtotal() {
        return items.stream().mapToDouble(CartLine::getLineTotal).sum();
    }

    public void clear() {
        restaurantId = null;
        items.clear();
    }
}
