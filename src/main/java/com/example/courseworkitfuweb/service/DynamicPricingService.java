package com.example.courseworkitfuweb.service;

import com.example.courseworkitfuweb.model.DynamicPricing;
import com.example.courseworkitfuweb.repository.DynamicPricingRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.time.LocalDate;

@Service
public class DynamicPricingService {

    @Autowired
    private DynamicPricingRepository dynamicPricingRepository;

    /**
     * Get the applicable pricing multiplier for current time
     * @return multiplier (e.g., 1.2 for 20% increase, 0.9 for 10% discount, 1.0 for no change)
     */
    public double getCurrentMultiplier() {
        LocalTime now = LocalTime.now();
        DayOfWeek today = LocalDate.now().getDayOfWeek();

        DynamicPricing applicableRule = dynamicPricingRepository.findApplicablePricingRule(now, today);
        return applicableRule != null ? applicableRule.getMultiplier() : 1.0;
    }

    /**
     * Apply current dynamic pricing to a base price
     * @param basePrice original price
     * @return price after applying dynamic pricing
     */
    public double applyDynamicPricing(double basePrice) {
        double multiplier = getCurrentMultiplier();
        return basePrice * multiplier;
    }

    /**
     * Get the current active pricing rule name for display
     * @return name of active rule or null
     */
    public String getCurrentRuleName() {
        LocalTime now = LocalTime.now();
        DayOfWeek today = LocalDate.now().getDayOfWeek();

        DynamicPricing applicableRule = dynamicPricingRepository.findApplicablePricingRule(now, today);
        return applicableRule != null ? applicableRule.getName() : "Standard Pricing";
    }

    /**
     * Get all pricing rules for admin management
     */
    public java.util.List<DynamicPricing> getAllRules() {
        return dynamicPricingRepository.findAll();
    }

    /**
     * Save or update a pricing rule
     */
    public DynamicPricing saveRule(DynamicPricing rule) {
        return dynamicPricingRepository.save(rule);
    }

    /**
     * Delete a pricing rule
     */
    public void deleteRule(int id) {
        dynamicPricingRepository.deleteById(id);
    }

    /**
     * Toggle active status of a rule
     */
    public void toggleRuleActive(int id) {
        DynamicPricing rule = dynamicPricingRepository.findById(id).orElse(null);
        if (rule != null) {
            rule.setActive(!rule.isActive());
            dynamicPricingRepository.save(rule);
        }
    }
}
