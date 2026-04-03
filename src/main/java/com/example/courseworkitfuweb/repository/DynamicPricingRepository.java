package com.example.courseworkitfuweb.repository;

import com.example.courseworkitfuweb.model.DynamicPricing;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;

@Repository
public interface DynamicPricingRepository extends JpaRepository<DynamicPricing, Integer> {

    // Find all active pricing rules
    List<DynamicPricing> findByIsActiveTrue();

    // Find active pricing rule for current time and day
    default DynamicPricing findApplicablePricingRule(LocalTime time, DayOfWeek dayOfWeek) {
        List<DynamicPricing> activeRules = findByIsActiveTrue();

        for (DynamicPricing rule : activeRules) {
            LocalTime startTime = LocalTime.parse(rule.getStartTime());
            LocalTime endTime = LocalTime.parse(rule.getEndTime());
            String days = rule.getDaysOfWeek();

            // Check time range (handles overnight ranges like 22:00 to 02:00)
            boolean timeMatches;
            if (startTime.isBefore(endTime)) {
                // Same day range: 08:00 to 22:00
                timeMatches = !time.isBefore(startTime) && !time.isAfter(endTime);
            } else {
                // Overnight range: 22:00 to 02:00
                timeMatches = !time.isBefore(startTime) || !time.isAfter(endTime);
            }

            // Check day matching
            boolean dayMatches = switch (days) {
                case "ALL" -> true;
                case "WEEKDAYS" -> dayOfWeek != DayOfWeek.SATURDAY && dayOfWeek != DayOfWeek.SUNDAY;
                case "WEEKENDS" -> dayOfWeek == DayOfWeek.SATURDAY || dayOfWeek == DayOfWeek.SUNDAY;
                default -> days.contains(dayOfWeek.name().substring(0, 3)); // e.g., "MON,TUE,WED"
            };

            if (timeMatches && dayMatches) {
                return rule; // Return first matching rule
            }
        }
        return null;
    }
}
