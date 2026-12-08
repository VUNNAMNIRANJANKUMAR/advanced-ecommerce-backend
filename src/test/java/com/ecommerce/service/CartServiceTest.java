package com.ecommerce.service;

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

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CartServiceTest {

    @Mock
    private CartRepository cartRepository;

    @Mock
    private CartItemRepository cartItemRepository;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private CartService cartService;

    private User user;
    private Cart cart;
    private Product product;
    private CartItem cartItem;
    private CartItemRequest request;

    private final String email = "niranjan.test@example.com";

    @BeforeEach
    void setUp() {
        user = new User();
        user.setId(1L);

        product = new Product();
        product.setId(1L);
        product.setName("Wireless Headphones");
        product.setSku("ELEC-HEAD-001");
        product.setPrice(new BigDecimal("2499.99"));
        product.setActive(true);

        cart = new Cart();
        cart.setId(1L);
        cart.setUser(user);
        cart.setItems(new ArrayList<>());

        cartItem = new CartItem();
        cartItem.setId(1L);
        cartItem.setCart(cart);
        cartItem.setProduct(product);
        cartItem.setQuantity(2);

        cart.getItems().add(cartItem);

        request = new CartItemRequest();
        request.setProductId(1L);
        request.setQuantity(2);
    }

    @Test
    void addNewItemSuccessfully() {
        cart.getItems().clear();

        when(userRepository.findByEmail(email))
                .thenReturn(Optional.of(user));
        when(cartRepository.findByUserId(1L))
                .thenReturn(Optional.of(cart));
        when(productRepository.findById(1L))
                .thenReturn(Optional.of(product));
        when(cartItemRepository.findByCartIdAndProductId(1L, 1L))
                .thenReturn(Optional.empty());

        CartResponse response = cartService.addItem(email, request);

        assertEquals(2, response.getTotalItems());
        assertEquals(new BigDecimal("4999.98"), response.getTotalPrice());
        assertEquals(1, response.getItems().size());

        verify(cartRepository).save(cart);
    }

    @Test
    void addExistingItemIncreasesQuantity() {
        when(userRepository.findByEmail(email))
                .thenReturn(Optional.of(user));
        when(cartRepository.findByUserId(1L))
                .thenReturn(Optional.of(cart));
        when(productRepository.findById(1L))
                .thenReturn(Optional.of(product));
        when(cartItemRepository.findByCartIdAndProductId(1L, 1L))
                .thenReturn(Optional.of(cartItem));

        CartResponse response = cartService.addItem(email, request);

        assertEquals(4, response.getTotalItems());
        assertEquals(new BigDecimal("9999.96"), response.getTotalPrice());

        verify(cartItemRepository).save(cartItem);
    }

    @Test
    void addUnavailableProductThrowsException() {
        product.setActive(false);

        when(userRepository.findByEmail(email))
                .thenReturn(Optional.of(user));
        when(cartRepository.findByUserId(1L))
                .thenReturn(Optional.of(cart));
        when(productRepository.findById(1L))
                .thenReturn(Optional.of(product));

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> cartService.addItem(email, request)
        );

        assertEquals("Product is unavailable", exception.getMessage());
    }

    @Test
    void getCartSuccessfully() {
        when(userRepository.findByEmail(email))
                .thenReturn(Optional.of(user));
        when(cartRepository.findByUserId(1L))
                .thenReturn(Optional.of(cart));

        CartResponse response = cartService.getCart(email);

        assertEquals(2, response.getTotalItems());
        assertEquals(new BigDecimal("4999.98"), response.getTotalPrice());
        assertEquals(1, response.getItems().size());
    }

    @Test
    void getCartWhenCartDoesNotExist() {
        when(userRepository.findByEmail(email))
                .thenReturn(Optional.of(user));
        when(cartRepository.findByUserId(1L))
                .thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> cartService.getCart(email)
        );

        assertEquals("Cart not found", exception.getMessage());
    }

    @Test
    void updateItemSuccessfully() {
        when(userRepository.findByEmail(email))
                .thenReturn(Optional.of(user));
        when(cartRepository.findByUserId(1L))
                .thenReturn(Optional.of(cart));
        when(cartItemRepository.findByCartIdAndProductId(1L, 1L))
                .thenReturn(Optional.of(cartItem));

        CartResponse response = cartService.updateItem(email, 1L, 5);

        assertEquals(5, response.getTotalItems());
        assertEquals(new BigDecimal("12499.95"), response.getTotalPrice());

        verify(cartItemRepository).save(cartItem);
    }

    @Test
    void updateMissingCartItemThrowsException() {
        when(userRepository.findByEmail(email))
                .thenReturn(Optional.of(user));
        when(cartRepository.findByUserId(1L))
                .thenReturn(Optional.of(cart));
        when(cartItemRepository.findByCartIdAndProductId(1L, 999L))
                .thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> cartService.updateItem(email, 999L, 3)
        );

        assertEquals("Cart item not found", exception.getMessage());
    }

    @Test
    void removeItemSuccessfully() {
        when(userRepository.findByEmail(email))
                .thenReturn(Optional.of(user));
        when(cartRepository.findByUserId(1L))
                .thenReturn(Optional.of(cart));
        when(cartItemRepository.findByCartIdAndProductId(1L, 1L))
                .thenReturn(Optional.of(cartItem));

        CartResponse response = cartService.removeItem(email, 1L);

        assertTrue(response.getItems().isEmpty());
        assertEquals(0, response.getTotalItems());
        assertEquals(BigDecimal.ZERO, response.getTotalPrice());

        verify(cartItemRepository).delete(cartItem);
    }
}
