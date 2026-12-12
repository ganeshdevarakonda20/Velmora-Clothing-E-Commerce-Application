package com.ecommerce.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.ecommerce.dto.ProductRequestDto;
import com.ecommerce.dto.ProductResponseDto;
import com.ecommerce.entity.Category;
import com.ecommerce.entity.Product;
import com.ecommerce.exception.ResourceNotFoundException;
import com.ecommerce.repository.CategoryRepository;
import com.ecommerce.repository.ProductRepository;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private CategoryRepository categoryRepository;

    @InjectMocks
    private ProductService productService;

    private Category shirtsCategory;
    private Product sampleProduct;

    @BeforeEach
    void setUp() {
        shirtsCategory = new Category("Shirts", "Casual and formal shirts");
        shirtsCategory.setCategoryId(1);

        sampleProduct = new Product(
                "ZARA Linen Shirt",
                "Breathable pure linen shirt",
                2499.0,
                20,
                "ZARA",
                "M",
                "White",
                "https://example.com/shirt.jpg",
                shirtsCategory);
        sampleProduct.setProductId(10);
    }

    @Test
    void getProductById_WhenExists_ReturnsProductDto() {
        when(productRepository.findById(10)).thenReturn(Optional.of(sampleProduct));

        ProductResponseDto result = productService.getProductById(10);

        assertNotNull(result);
        assertEquals(10, result.getProductId());
        assertEquals("ZARA Linen Shirt", result.getName());
        assertEquals("ZARA", result.getBrand());
        assertEquals(2499.0, result.getPrice());
        verify(productRepository).findById(10);
    }

    @Test
    void getProductById_WhenNotFound_ThrowsResourceNotFoundException() {
        when(productRepository.findById(999)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> productService.getProductById(999));
        verify(productRepository).findById(999);
    }

    @Test
    void addProduct_WhenCategoryExists_SavesAndReturnsProductDto() {
        ProductRequestDto request = new ProductRequestDto(
                "ZARA Linen Shirt",
                "Breathable pure linen shirt",
                2499.0,
                20,
                "ZARA",
                "M",
                "White",
                "https://example.com/shirt.jpg",
                1);

        when(categoryRepository.findById(1)).thenReturn(Optional.of(shirtsCategory));
        when(productRepository.save(any(Product.class))).thenReturn(sampleProduct);

        ProductResponseDto result = productService.addProduct(request);

        assertNotNull(result);
        assertEquals("ZARA Linen Shirt", result.getName());
        assertEquals("Shirts", result.getCategory().getCategoryName());
        verify(productRepository).save(any(Product.class));
    }

    @Test
    void addProduct_WhenCategoryMissing_ThrowsResourceNotFoundException() {
        ProductRequestDto request = new ProductRequestDto(
                "Test Tee", "Desc", 999.0, 5, "ZARA", "L", "Black", "url", 404);

        when(categoryRepository.findById(404)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> productService.addProduct(request));
        verify(productRepository, never()).save(any(Product.class));
    }
}
