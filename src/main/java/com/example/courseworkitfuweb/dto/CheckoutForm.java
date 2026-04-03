package com.example.courseworkitfuweb.dto;

import jakarta.validation.constraints.NotBlank;

public class CheckoutForm {
    @NotBlank
    private String paymentMethod;
    private String specialInstructions;

    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }
    public String getSpecialInstructions() { return specialInstructions; }
    public void setSpecialInstructions(String specialInstructions) { this.specialInstructions = specialInstructions; }
}
