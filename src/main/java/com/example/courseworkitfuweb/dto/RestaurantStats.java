package com.example.courseworkitfuweb.dto;

public class RestaurantStats {
    private final long dishCount;
    private final long pendingOrders;
    private final long preparingOrders;
    private final long readyOrders;

    public RestaurantStats(long dishCount, long pendingOrders, long preparingOrders, long readyOrders) {
        this.dishCount = dishCount;
        this.pendingOrders = pendingOrders;
        this.preparingOrders = preparingOrders;
        this.readyOrders = readyOrders;
    }

    public long getDishCount() {
        return dishCount;
    }

    public long getPendingOrders() {
        return pendingOrders;
    }

    public long getPreparingOrders() {
        return preparingOrders;
    }

    public long getReadyOrders() {
        return readyOrders;
    }
}
