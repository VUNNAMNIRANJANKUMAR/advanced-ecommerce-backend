package com.ecommerce.dto;

import java.math.BigDecimal;

public record AnalyticsResponse(
        long totalUsers,
        long totalProducts,
        long activeProducts,
        long totalOrders,
        long pendingOrders,
        BigDecimal totalRevenue,
        long lowStockProducts
) {
}
