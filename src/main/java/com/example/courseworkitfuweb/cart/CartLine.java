package com.example.courseworkitfuweb.cart;

import com.example.courseworkitfuweb.model.Dish;

public class CartLine {
    private Dish dish;
    private int quantity;

    public CartLine(Dish dish, int quantity) {
        this.dish = dish;
        this.quantity = quantity;
    }

    public Dish getDish() { return dish; }
    public void setDish(Dish dish) { this.dish = dish; }
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public double getLineTotal() {
        return dish.getPrice() * quantity;
    }
}
