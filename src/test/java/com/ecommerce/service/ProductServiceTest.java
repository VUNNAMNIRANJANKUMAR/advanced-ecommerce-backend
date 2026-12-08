package com.ecommerce.service;

import com.ecommerce.dto.ProductRequest;
import com.ecommerce.dto.ProductResponse;
import com.ecommerce.model.Category;
import com.ecommerce.model.Product;
import com.ecommerce.repository.CategoryRepository;
import com.ecommerce.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.math.BigDecimal;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private CategoryRepository categoryRepository;

    @InjectMocks
    private ProductService productService;

    private Category category;
    private Product product;
    private ProductRequest request;

    @BeforeEach
    void setUp() {
        category = new Category();
        category.setId(2L);
        category.setName("Electronics");

        product = new Product();
        product.setId(1L);
        product.setName("Wireless Headphones");
        product.setDescription("Bluetooth headphones");
        product.setSku("ELEC-HEAD-001");
        product.setPrice(new BigDecimal("2499.99"));
        product.setActive(true);
        product.setCategory(category);

        request = new ProductRequest();
        request.setName("Wireless Headphones");
        request.setDescription("Bluetooth headphones");
        request.setSku("ELEC-HEAD-001");
        request.setPrice(new BigDecimal("2499.99"));
        request.setCategoryId(2L);
    }

    @Test
    void createProductSuccessfully() {
        when(productRepository.existsBySku(request.getSku()))
                .thenReturn(false);
        when(categoryRepository.findById(2L))
                .thenReturn(Optional.of(category));
        when(productRepository.save(any(Product.class)))
                .thenReturn(product);

        ProductResponse response = productService.createProduct(request);

        assertEquals("Wireless Headphones", response.getName());
        assertEquals("ELEC-HEAD-001", response.getSku());
        assertEquals(new BigDecimal("2499.99"), response.getPrice());
        assertEquals("Product created successfully", response.getMessage());

        verify(productRepository).save(any(Product.class));
    }

    @Test
    void createProductWithDuplicateSku() {
        when(productRepository.existsBySku(request.getSku()))
                .thenReturn(true);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> productService.createProduct(request)
        );

        assertEquals("Product SKU already exists", exception.getMessage());
        verify(productRepository, never()).save(any(Product.class));
    }

    @Test
    void getProductByIdSuccessfully() {
        when(productRepository.findByIdAndActiveTrue(1L))
                .thenReturn(Optional.of(product));

        ProductResponse response = productService.getProductById(1L);

        assertEquals(1L, response.getId());
        assertEquals("Wireless Headphones", response.getName());
    }

    @Test
    void getProductByIdWhenProductDoesNotExist() {
        when(productRepository.findByIdAndActiveTrue(999L))
                .thenReturn(Optional.empty());

        NoSuchElementException exception = assertThrows(
                NoSuchElementException.class,
                () -> productService.getProductById(999L)
        );

        assertEquals("Product not found", exception.getMessage());
    }

    @Test
    void getAllProductsSuccessfully() {
        Page<Product> page = new PageImpl<>(List.of(product));

        when(productRepository.findByActiveTrue(PageRequest.of(0, 10)))
                .thenReturn(page);

        Page<ProductResponse> response =
                productService.getAllProducts(PageRequest.of(0, 10));

        assertEquals(1, response.getTotalElements());
        assertEquals("Wireless Headphones",
                response.getContent().get(0).getName());
    }

    @Test
    void searchProductsSuccessfully() {
        Page<Product> page = new PageImpl<>(List.of(product));

        when(productRepository
                .findByNameContainingIgnoreCaseAndActiveTrue(
                        "Wireless", PageRequest.of(0, 10)))
                .thenReturn(page);

        Page<ProductResponse> response =
                productService.searchProducts(
                        "Wireless", PageRequest.of(0, 10));

        assertEquals(1, response.getTotalElements());
    }

    @Test
    void updateProductSuccessfully() {
        when(productRepository.findByIdAndActiveTrue(1L))
                .thenReturn(Optional.of(product));
        when(categoryRepository.findById(2L))
                .thenReturn(Optional.of(category));
        when(productRepository.save(any(Product.class)))
                .thenReturn(product);

        request.setName("Updated Headphones");

        ProductResponse response =
                productService.updateProduct(1L, request);

        assertEquals("Updated Headphones", response.getName());
        assertEquals("Product updated successfully", response.getMessage());
    }

    @Test
    void deleteProductSuccessfully() {
        when(productRepository.findByIdAndActiveTrue(1L))
                .thenReturn(Optional.of(product));
        when(productRepository.save(any(Product.class)))
                .thenReturn(product);

        productService.deleteProduct(1L);

        assertFalse(product.isActive());
        verify(productRepository).save(product);
    }
}
