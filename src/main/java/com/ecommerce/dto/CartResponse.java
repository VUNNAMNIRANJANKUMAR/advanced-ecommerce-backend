package com.ecommerce.dto;

import java.math.BigDecimal;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class CartResponse {

    private Long cartId;
    private List<CartLineResponse> items;
    private Integer totalItems;
    private BigDecimal totalPrice;

    @Getter
    @AllArgsConstructor
    public static class CartLineResponse {

        private Long productId;
        private String productName;
        private String sku;
        private BigDecimal price;
        private Integer quantity;
        private BigDecimal subtotal;
    }
}
