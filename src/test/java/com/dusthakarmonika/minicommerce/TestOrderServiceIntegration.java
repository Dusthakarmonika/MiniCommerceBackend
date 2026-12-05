package com.dusthakarmonika.minicommerce;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import com.dusthakarmonika.minicommerce.services.OrderService;
import com.dusthakarmonika.minicommerce.repository.OrderRepository;
import com.dusthakarmonika.minicommerce.repository.CartRepository;
import com.dusthakarmonika.minicommerce.repository.CartItemRepository;
import com.dusthakarmonika.minicommerce.repository.ProductRepository;
import com.dusthakarmonika.minicommerce.repository.CustomerRepository;

import com.dusthakarmonika.minicommerce.model.*;
import org.junit.jupiter.api.BeforeEach;
import java.util.ArrayList;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import java.util.ArrayList;
import java.util.List;
import com.dusthakarmonika.minicommerce.Exception.CartNotFoundException;
import com.dusthakarmonika.minicommerce.Exception.InsufficientStockException;
import com.dusthakarmonika.minicommerce.dto.CreateOrderRequest;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class TestOrderServiceIntegration {
     @Autowired
    private OrderService orderService;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private CartRepository cartRepository;

    @Autowired
    private CartItemRepository cartItemRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private CustomerRepository customerRepository;

   private Customer customer;
   private product Product;
   private Cart cart;
   private CartItem cartItem;

   @BeforeEach
void setUp() {

    // Create and save customer
    customer = new Customer();
    customer.setCustomerName("Monika");
    customer.setEmail("monika@gmail.com");
    customer = customerRepository.save(customer);

    // Create and save product
    Product = new product();
    Product.setProductName("Laptop");
    Product.setPrice(50000);
    Product.setStock(25);
    Product = productRepository.save(Product);

    // Create and save cart
    cart = new Cart();
    cart.setCustomer(customer);
    cart = cartRepository.save(cart);

    // Create and save cart item
    cartItem = new CartItem(Product, cart, 2);
    cartItem = cartItemRepository.save(cartItem);

    cart.setCartItems(new ArrayList<>(List.of(cartItem)));
}

@Test
void createOrderSuccessfully()
        throws CartNotFoundException, InsufficientStockException {

    // Arrange: Create order request
    CreateOrderRequest request = new CreateOrderRequest();

    request.setCartId(cart.getCartId());
    request.setCartItemIds(
        new ArrayList<>(List.of(cartItem.getCartItemId()))
    );

    // Act: Call the actual service
    Order result = orderService.createOrder(request);

    // Assert: Verify order creation
    assertNotNull(result);
    assertEquals(100000.0, result.getTotalAmount());

    // Verify order exists in database
    assertTrue(orderRepository.findById(result.getOrderId()).isPresent());

    // Verify product stock was reduced
    product updatedProduct = productRepository
            .findById(Product.getProductID()).orElseThrow();

    assertEquals(23, updatedProduct.getStock());

    // Verify cart item was removed
    assertFalse(cartItemRepository
            .findById(cartItem.getCartItemId()).isPresent());
}

@Test
void createOrderWithInvalidCartId() {

    CreateOrderRequest request = new CreateOrderRequest();

    request.setCartId(99999);
    request.setCartItemIds(new ArrayList<>());

    assertThrows(
        CartNotFoundException.class,
        () -> orderService.createOrder(request)
    );
}
@Test
void createOrderWithEmptyCart() {

    cart.setCartItems(new ArrayList<>());

    CreateOrderRequest request = new CreateOrderRequest();
    request.setCartId(cart.getCartId());
    request.setCartItemIds(new ArrayList<>());

    RuntimeException exception = assertThrows(
        RuntimeException.class,
        () -> orderService.createOrder(request)
    );

    assertEquals("cart is empty", exception.getMessage());
}
@Test
void createOrderWithInvalidCartItemId() {

    CreateOrderRequest request = new CreateOrderRequest();

    request.setCartId(cart.getCartId());
    request.setCartItemIds(
        new ArrayList<>(List.of(99999))
    );

    RuntimeException exception = assertThrows(
        RuntimeException.class,
        () -> orderService.createOrder(request)
    );

    assertEquals("CartItem not found", exception.getMessage());
}
}
