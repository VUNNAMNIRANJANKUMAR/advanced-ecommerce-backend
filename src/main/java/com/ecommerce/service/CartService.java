package com.ecommerce.service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ecommerce.dto.CartItemRequest;
import com.ecommerce.dto.CartResponse;
import com.ecommerce.model.Cart;
import com.ecommerce.model.CartItem;
import com.ecommerce.model.Product;
import com.ecommerce.model.User;
import com.ecommerce.repository.CartItemRepository;
import com.ecommerce.repository.CartRepository;
import com.ecommerce.repository.ProductRepository;
import com.ecommerce.repository.UserRepository;

@Service
public class CartService {

    private static final int MAX_ITEM_QUANTITY = 100;

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    public CartService(CartRepository cartRepository, CartItemRepository cartItemRepository,
                       ProductRepository productRepository, UserRepository userRepository) {
        this.cartRepository = cartRepository;
        this.cartItemRepository = cartItemRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public CartResponse addItem(String email, CartItemRequest request) {
        validateQuantity(request.getQuantity());
        Cart cart = getOrCreateCart(email);
        Product product = productRepository.findById(request.getProductId())
                .orElseThrow(() -> new IllegalArgumentException("Product not found"));
        if (!product.isActive()) {
            throw new IllegalArgumentException("Product is unavailable");
        }

        CartItem item = cartItemRepository.findByCartIdAndProductId(cart.getId(), product.getId())
                .orElse(null);
        if (item != null) {
            int newQuantity = item.getQuantity() + request.getQuantity();
            validateQuantity(newQuantity);
            item.setQuantity(newQuantity);
            cartItemRepository.save(item);
        } else {
            item = new CartItem();
            item.setCart(cart);
            item.setProduct(product);
            item.setQuantity(request.getQuantity());
            cart.getItems().add(item);
            cartRepository.save(cart);
        }
        return buildResponse(cart);
    }

    @Transactional(readOnly = true)
    public CartResponse getCart(String email) {
        Cart cart = cartRepository.findByUserId(getUser(email).getId())
                .orElseThrow(() -> new IllegalArgumentException("Cart not found"));
        return buildResponse(cart);
    }

    @Transactional
    public CartResponse updateItem(String email, Long productId, Integer quantity) {
        validateQuantity(quantity);
        Cart cart = getOrCreateCart(email);
        CartItem item = cartItemRepository.findByCartIdAndProductId(cart.getId(), productId)
                .orElseThrow(() -> new IllegalArgumentException("Cart item not found"));
        if (!item.getProduct().isActive()) {
            throw new IllegalArgumentException("Product is unavailable");
        }
        item.setQuantity(quantity);
        cartItemRepository.save(item);
        return buildResponse(cart);
    }

    @Transactional
    public CartResponse removeItem(String email, Long productId) {
        Cart cart = getOrCreateCart(email);
        CartItem item = cartItemRepository.findByCartIdAndProductId(cart.getId(), productId)
                .orElseThrow(() -> new IllegalArgumentException("Cart item not found"));
        cart.getItems().remove(item);
        cartItemRepository.delete(item);
        return buildResponse(cart);
    }

    private void validateQuantity(Integer quantity) {
        if (quantity == null || quantity < 1 || quantity > MAX_ITEM_QUANTITY) {
            throw new IllegalArgumentException("Quantity must be between 1 and 100");
        }
    }

    private User getUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
    }

    private Cart getOrCreateCart(String email) {
        User user = getUser(email);
        return cartRepository.findByUserId(user.getId()).orElseGet(() -> {
            Cart cart = new Cart();
            cart.setUser(user);
            return cartRepository.save(cart);
        });
    }

    private CartResponse buildResponse(Cart cart) {
        List<CartResponse.CartLineResponse> items = new ArrayList<>();
        BigDecimal totalPrice = BigDecimal.ZERO;
        int totalItems = 0;
        for (CartItem item : cart.getItems()) {
            Product product = item.getProduct();
            BigDecimal subtotal = product.getPrice().multiply(BigDecimal.valueOf(item.getQuantity()));
            totalPrice = totalPrice.add(subtotal);
            totalItems += item.getQuantity();
            items.add(new CartResponse.CartLineResponse(product.getId(), product.getName(),
                    product.getSku(), product.getPrice(), item.getQuantity(), subtotal));
        }
        return new CartResponse(cart.getId(), items, totalItems, totalPrice);
    }
}
