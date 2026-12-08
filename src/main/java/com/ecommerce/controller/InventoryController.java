package com.ecommerce.controller;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.ecommerce.dto.InventoryResponse;
import com.ecommerce.dto.StockRequest;
import com.ecommerce.service.InventoryService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/admin/inventory")
@RequiredArgsConstructor
public class InventoryController {

    private final InventoryService inventoryService;

    @GetMapping
    public ResponseEntity<Page<InventoryResponse>> getAllInventory(
            @PageableDefault(size = 10, sort = "id") Pageable pageable
    ) {
        return ResponseEntity.ok(
                inventoryService.getAllInventory(pageable)
        );
    }

    @GetMapping("/low-stock")
    public ResponseEntity<Page<InventoryResponse>> getLowStock(
            @RequestParam(defaultValue = "10") Integer threshold,
            @PageableDefault(size = 10) Pageable pageable
    ) {
        return ResponseEntity.ok(
                inventoryService.getLowStock(threshold, pageable)
        );
    }

    @PutMapping("/products/{productId}")
    public ResponseEntity<InventoryResponse> updateStock(
            @PathVariable Long productId,
            @Valid @RequestBody StockRequest request
    ) {
        return ResponseEntity.ok(
                inventoryService.updateStock(productId, request)
        );
    }

    @PostMapping("/products/{productId}/restock")
    public ResponseEntity<InventoryResponse> restock(
            @PathVariable Long productId,
            @Valid @RequestBody StockRequest request
    ) {
        return ResponseEntity.ok(
                inventoryService.restock(productId, request)
        );
    }
}
