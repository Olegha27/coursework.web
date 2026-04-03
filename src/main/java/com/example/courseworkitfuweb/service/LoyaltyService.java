package com.example.courseworkitfuweb.service;

import com.example.courseworkitfuweb.model.Client;
import com.example.courseworkitfuweb.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class LoyaltyService {

    @Autowired
    private UserRepository userRepository;

    // Points earned per order amount (e.g., 1 point per 1 currency unit)
    private static final int POINTS_PER_CURRENCY = 1;

    // Points required for discount (e.g., 100 points = 10% discount)
    private static final int POINTS_FOR_DISCOUNT = 100;

    // Discount percentage per threshold
    private static final double DISCOUNT_PERCENTAGE = 0.10; // 10%

    /**
     * Add loyalty points to a client's account
     * @param clientId the client ID
     * @param orderAmount the order total price (before applying loyalty discount)
     * @return new points balance
     */
    @Transactional
    public int addLoyaltyPoints(int clientId, double orderAmount) {
        Client client = (Client) userRepository.findById(clientId)
                .orElseThrow(() -> new IllegalArgumentException("Client not found"));

        int pointsEarned = (int) (orderAmount * POINTS_PER_CURRENCY);
        int currentPoints = client.getBonusPoints() != null ? client.getBonusPoints() : 0;
        int newPoints = currentPoints + pointsEarned;

        client.setBonusPoints(newPoints);
        userRepository.save(client);

        return newPoints;
    }

    /**
     * Calculate discount available based on loyalty points
     * @param clientId the client ID
     * @return discount amount (or 0 if not enough points)
     */
    public double getAvailableDiscount(int clientId, double orderAmount) {
        Client client = (Client) userRepository.findById(clientId)
                .orElseThrow(() -> new IllegalArgumentException("Client not found"));

        int points = client.getBonusPoints() != null ? client.getBonusPoints() : 0;

        if (points >= POINTS_FOR_DISCOUNT) {
            return orderAmount * DISCOUNT_PERCENTAGE;
        }
        return 0.0;
    }

    /**
     * Check if client has enough points for discount
     */
    public boolean hasPointsForDiscount(int clientId) {
        Client client = (Client) userRepository.findById(clientId)
                .orElseThrow(() -> new IllegalArgumentException("Client not found"));

        int points = client.getBonusPoints() != null ? client.getBonusPoints() : 0;
        return points >= POINTS_FOR_DISCOUNT;
    }

    /**
     * Use loyalty points for a discount (deducts points)
     * Note: This should be called after order is confirmed
     * @param clientId the client ID
     * @return points remaining after redemption
     */
    @Transactional
    public int useLoyaltyPoints(int clientId) {
        Client client = (Client) userRepository.findById(clientId)
                .orElseThrow(() -> new IllegalArgumentException("Client not found"));

        int points = client.getBonusPoints() != null ? client.getBonusPoints() : 0;

        if (points >= POINTS_FOR_DISCOUNT) {
            int newPoints = points - POINTS_FOR_DISCOUNT;
            client.setBonusPoints(newPoints);
            userRepository.save(client);
            return newPoints;
        }

        return points;
    }

    /**
     * Get client's current loyalty points balance
     */
    public int getClientPoints(int clientId) {
        Client client = (Client) userRepository.findById(clientId)
                .orElseThrow(() -> new IllegalArgumentException("Client not found"));

        return client.getBonusPoints() != null ? client.getBonusPoints() : 0;
    }

    /**
     * Get client's loyalty tier (Silver, Gold, Platinum based on points)
     */
    public String getLoyaltyTier(int clientId) {
        int points = getClientPoints(clientId);

        if (points >= 1000) return "Platinum";
        if (points >= 500) return "Gold";
        if (points >= 100) return "Silver";
        return "Standard";
    }

    /**
     * Get points needed for next tier
     */
    public int getPointsForNextTier(int clientId) {
        int points = getClientPoints(clientId);

        if (points < 100) return 100 - points;     // To Silver
        if (points < 500) return 500 - points;     // To Gold
        if (points < 1000) return 1000 - points;   // To Platinum
        return 0; // Already at Platinum
    }
}
