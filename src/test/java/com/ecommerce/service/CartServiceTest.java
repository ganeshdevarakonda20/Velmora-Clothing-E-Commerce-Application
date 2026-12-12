package com.ecommerce.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.ecommerce.dto.CartItemRequestDto;
import com.ecommerce.dto.CartResponseDto;
import com.ecommerce.entity.Cart;
import com.ecommerce.entity.CartItem;
import com.ecommerce.entity.Category;
import com.ecommerce.entity.Product;
import com.ecommerce.entity.User;
import com.ecommerce.repository.CartItemRepository;
import com.ecommerce.repository.CartRepository;
import com.ecommerce.repository.ProductRepository;
import com.ecommerce.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
class CartServiceTest {

    @Mock
    private CartRepository cartRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private CartItemRepository cartItemRepository;

    @InjectMocks
    private CartService cartService;

    private User user;
    private Cart cart;
    private Product product;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setUserId(1);
        user.setEmail("ganesh@test.com");

        cart = new Cart();
        cart.setCartId(100);
        cart.setUser(user);
        cart.setItems(new ArrayList<>());

        Category cat = new Category("T-Shirts", "Tees");
        product = new Product("SNITCH Tee", "Oversized", 1000.0, 5, "SNITCH", "M", "Black", "url", cat);
        product.setProductId(50);
    }

    @Test
    void addItemToCart_WhenStockSufficient_CalculatesSubtotalAndTotal() {
        CartItemRequestDto req = new CartItemRequestDto();
        req.setProductId(50);
        req.setQuantity(2);

        when(userRepository.findById(1)).thenReturn(Optional.of(user));
        when(cartRepository.findByUserUserId(1)).thenReturn(Optional.of(cart));
        when(productRepository.findById(50)).thenReturn(Optional.of(product));
        when(cartItemRepository.findByCartCartIdAndProductProductId(100, 50)).thenReturn(Optional.empty());
        when(cartItemRepository.save(any(CartItem.class))).thenAnswer(inv -> inv.getArgument(0));
        when(cartRepository.save(any(Cart.class))).thenAnswer(inv -> inv.getArgument(0));

        CartResponseDto result = cartService.addItemToCart(1, req);

        assertEquals(2000.0, result.getTotalPrice());
        assertEquals(1, result.getItems().size());
        assertEquals("SNITCH Tee", result.getItems().get(0).getProductName());
        verify(cartRepository).save(cart);
    }

    @Test
    void addItemToCart_WhenInsufficientStock_ThrowsRuntimeException() {
        CartItemRequestDto req = new CartItemRequestDto();
        req.setProductId(50);
        req.setQuantity(10); // product only has 5 in stock

        when(userRepository.findById(1)).thenReturn(Optional.of(user));
        when(cartRepository.findByUserUserId(1)).thenReturn(Optional.of(cart));
        when(productRepository.findById(50)).thenReturn(Optional.of(product));

        assertThrows(RuntimeException.class, () -> cartService.addItemToCart(1, req));
    }
}
