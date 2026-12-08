package com.ecommerce.service;

import java.math.BigDecimal;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ecommerce.dto.AnalyticsResponse;
import com.ecommerce.repository.UserRepository;
import com.ecommerce.repository.ProductRepository;
import com.ecommerce.repository.OrderRepository;
import com.ecommerce.repository.InventoryRepository;

@Service
public class AnalyticsService {

    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;
    private final InventoryRepository inventoryRepository;

    public AnalyticsService(
            UserRepository userRepository,
            ProductRepository productRepository,
            OrderRepository orderRepository,
            InventoryRepository inventoryRepository
    ) {
        this.userRepository = userRepository;
        this.productRepository = productRepository;
        this.orderRepository = orderRepository;
        this.inventoryRepository = inventoryRepository;
    }

    @Transactional(readOnly = true)
    public AnalyticsResponse getOverview() {

        return new AnalyticsResponse(
                userRepository.count(),
                productRepository.count(),
                productRepository.countByActiveTrue(),
                orderRepository.count(),
                orderRepository.countByStatus("PENDING"),
                orderRepository.getTotalRevenue(),
                inventoryRepository.countLowStock(10)
        );
    }
}
