package com.ecommerce.service;

import java.time.LocalDateTime;
import java.util.NoSuchElementException;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ecommerce.dto.PaymentRequest;
import com.ecommerce.dto.PaymentResponse;
import com.ecommerce.model.Inventory;
import com.ecommerce.model.Order;
import com.ecommerce.model.OrderItem;
import com.ecommerce.model.Payment;
import com.ecommerce.repository.InventoryRepository;
import com.ecommerce.repository.OrderRepository;
import com.ecommerce.repository.PaymentRepository;

@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final OrderRepository orderRepository;
    private final InventoryRepository inventoryRepository;

    public PaymentService(PaymentRepository paymentRepository, OrderRepository orderRepository,
                         InventoryRepository inventoryRepository) {
        this.paymentRepository = paymentRepository;
        this.orderRepository = orderRepository;
        this.inventoryRepository = inventoryRepository;
    }

    @Transactional
    public PaymentResponse processPayment(String email, Long orderId, PaymentRequest request) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new NoSuchElementException("Order not found"));
        if (!order.getUser().getEmail().equalsIgnoreCase(email)) {
            throw new NoSuchElementException("Order not found");
        }
        if (!"PENDING".equals(order.getStatus())) {
            throw new IllegalArgumentException("Order is not eligible for payment");
        }

        for (OrderItem item : order.getItems()) {
            Inventory inventory = inventoryRepository.findByProductId(item.getProduct().getId())
                    .orElseThrow(() -> new NoSuchElementException("Inventory not found"));
            if (inventory.getQuantity() < item.getQuantity()
                    || inventory.getReservedQuantity() < item.getQuantity()) {
                throw new IllegalStateException("Reserved inventory is inconsistent; payment cannot proceed");
            }
            inventory.setQuantity(inventory.getQuantity() - item.getQuantity());
            inventory.setReservedQuantity(inventory.getReservedQuantity() - item.getQuantity());
            inventoryRepository.save(inventory);
        }

        Payment payment = new Payment();
        payment.setOrder(order);
        payment.setAmount(order.getTotalAmount());
        payment.setPaymentMethod(request.getPaymentMethod().toUpperCase(java.util.Locale.ROOT));
        payment.setStatus("SUCCESS");
        payment.setTransactionReference("TXN-" + UUID.randomUUID());
        payment.setPaymentDate(LocalDateTime.now());
        order.setStatus("PAID");
        orderRepository.save(order);
        Payment savedPayment = paymentRepository.save(payment);

        return new PaymentResponse(savedPayment.getId(), order.getId(), savedPayment.getAmount(),
                savedPayment.getPaymentMethod(), savedPayment.getStatus(),
                savedPayment.getTransactionReference(), "Payment processed successfully");
    }
}
