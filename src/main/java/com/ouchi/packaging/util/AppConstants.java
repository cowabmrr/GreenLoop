package com.ouchi.packaging.util;

import java.util.List;

public final class AppConstants {
    public static final List<String> ORDER_STATUSES = List.of(
            "Pending",
            "Confirmed",
            "Packed",
            "Dispatched",
            "Delivered",
            "Cancelled"
    );

    public static final List<String> DELIVERY_STATUSES = List.of(
            "Assigned",
            "Out for Delivery",
            "Delivered",
            "Failed",
            "Returned"
    );

    private AppConstants() {
    }
}
