package com.ecommerce.service;

import com.ecommerce.dto.InventoryResponse;
import com.ecommerce.dto.StockRequest;
import com.ecommerce.model.Inventory;
import com.ecommerce.model.Product;
import com.ecommerce.repository.InventoryRepository;
import com.ecommerce.repository.ProductRepository;
import java.util.NoSuchElementException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class InventoryService {

    private final InventoryRepository inventoryRepository;
    private final ProductRepository productRepository;

    public InventoryService(InventoryRepository inventoryRepository, ProductRepository productRepository) {
        this.inventoryRepository = inventoryRepository;
        this.productRepository = productRepository;
    }

    public InventoryResponse updateStock(Long productId, StockRequest request) {
        Inventory inventory = getOrCreateInventory(productId);
        if (request.getQuantity() < inventory.getReservedQuantity()) {
            throw new IllegalArgumentException("Stock cannot be lower than reserved quantity");
        }
        inventory.setQuantity(request.getQuantity());
        return mapToResponse(inventoryRepository.save(inventory));
    }

    public InventoryResponse restock(Long productId, StockRequest request) {
        Inventory inventory = getOrCreateInventory(productId);
        long newQuantity = (long) inventory.getQuantity() + request.getQuantity();
        if (newQuantity > Integer.MAX_VALUE) {
            throw new IllegalArgumentException("Stock quantity exceeds the supported limit");
        }
        inventory.setQuantity((int) newQuantity);
        return mapToResponse(inventoryRepository.save(inventory));
    }

    @Transactional(readOnly = true)
    public Page<InventoryResponse> getAllInventory(Pageable pageable) {
        return inventoryRepository.findAll(pageable).map(this::mapToResponse);
    }

    @Transactional(readOnly = true)
    public Page<InventoryResponse> getLowStock(Integer threshold, Pageable pageable) {
        if (threshold == null || threshold < 0) {
            throw new IllegalArgumentException("Threshold cannot be negative");
        }
        return inventoryRepository.findLowStock(threshold, pageable).map(this::mapToResponse);
    }

    private Inventory getOrCreateInventory(Long productId) {
        return inventoryRepository.findByProductId(productId).orElseGet(() -> {
            Product product = productRepository.findById(productId)
                    .orElseThrow(() -> new NoSuchElementException("Product not found"));
            Inventory inventory = new Inventory();
            inventory.setProduct(product);
            inventory.setQuantity(0);
            inventory.setReservedQuantity(0);
            return inventory;
        });
    }

    private InventoryResponse mapToResponse(Inventory inventory) {
        InventoryResponse response = new InventoryResponse();
        response.setInventoryId(inventory.getId());
        response.setProductId(inventory.getProduct().getId());
        response.setProductName(inventory.getProduct().getName());
        response.setSku(inventory.getProduct().getSku());
        response.setQuantity(inventory.getQuantity());
        response.setReservedQuantity(inventory.getReservedQuantity());
        response.setAvailableQuantity(inventory.getQuantity() - inventory.getReservedQuantity());
        response.setVersion(inventory.getVersion());
        return response;
    }
}
