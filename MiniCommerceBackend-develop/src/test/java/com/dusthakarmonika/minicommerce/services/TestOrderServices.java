package com.dusthakarmonika.minicommerce.services;
import com.dusthakarmonika.minicommerce.repository.*;

import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import com.dusthakarmonika.minicommerce.model.*;
import com.dusthakarmonika.minicommerce.Exception.*;
import com.dusthakarmonika.minicommerce.dto.*;

import java.util.ArrayList;
import java.util.Optional;
import java.util.List;

@ExtendWith(MockitoExtension.class)
public class TestOrderServices {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private CartRepository cartRepository;

    @Mock
    private CartItemRepository cartItemRepository;

    @InjectMocks
    private OrderService orderService;
    private Customer customer;
    private Cart cart;
    private CartItem cartItem;
    private product Product;
    private CreateOrderRequest createOrderRequest;

@BeforeEach 
public void setUp() {
    customer = new Customer(1, "monika", "monika@example.com");
    cart = new Cart();
    cart.setCartId(1);
    cart.setCustomer(customer);
    Product = new product(101, "Laptop", 50000, 10);
    cartItem = new CartItem(Product, cart, 2);
    createOrderRequest = new CreateOrderRequest();
    createOrderRequest.setCartId(1);
    createOrderRequest.setCartItemIds(new ArrayList<>(List.of(cartItem.getCartItemId())));
}

@Test
public void TestCreateOrderWithInvalidCart(){
createOrderRequest.setCartId(999); // Invalid cart ID
when(cartRepository.findById(999)).thenReturn(Optional.empty());
assertThrows(CartNotFoundException.class, () -> orderService.createOrder(createOrderRequest));
}

@Test 
public void TestCreateOrderWithEmptyCart(){
    when(cartRepository.findById(1)).thenReturn(Optional.of(cart));
    cart.setCartItems(new ArrayList<>());
    RuntimeException exception = assertThrows(RuntimeException.class, () -> orderService.createOrder(createOrderRequest));
    assertEquals("cart is empty", exception.getMessage());
}

@Test
public void TestCreateOrderWithInvalidCartItemIds(){
    when(cartRepository.findById(1)).thenReturn(Optional.of(cart));
    cart.setCartItems(List.of(cartItem));
    createOrderRequest.setCartItemIds(new ArrayList<>(List.of(999))); // Invalid
    RuntimeException exception = assertThrows(RuntimeException.class, () -> orderService.createOrder(createOrderRequest));
    assertEquals("CartItem not found", exception.getMessage());
}

@Test 
public void TestCreateOrderToCalculateTotalPrice() throws CartNotFoundException , InsufficientStockException {
    product Product2 = new product(102, "Mouse", 1000, 20);
    CartItem cartItem2 = new CartItem(Product2, cart, 3);
    cartItem.setCartItemId(1);
    cartItem2.setCartItemId(2);
    cart.setCartItems(new ArrayList<>(List.of(cartItem, cartItem2)));
    createOrderRequest.setCartId(1);
    createOrderRequest.setCartItemIds(new ArrayList<>(List.of(cartItem.getCartItemId(), cartItem2.getCartItemId())));
    when(cartRepository.findById(1)).thenReturn(Optional.of(cart));
    when(orderRepository.save(any(Order.class))).thenAnswer(i -> i.getArguments()[0]);
    when(cartItemRepository.findById(cartItem.getCartItemId())).thenReturn(Optional.of(cartItem));
    when(cartItemRepository.findById(cartItem2.getCartItemId())).thenReturn(Optional.of(cartItem2));
    System.out.println(cartItem.getCartItemId());
    System.out.println(cartItem2.getCartItemId());
    System.out.println(createOrderRequest.getCartItemIds());
    Order order = orderService.createOrder(createOrderRequest);
    assertEquals(103000, order.getTotalAmount()); // 2 * 50000
}

@Test 
public void TestCreateOrderWithInsufficientStock(){
    cartItem.setQuantity(20); // More than available stock
    cart.setCartItems(new ArrayList<>(List.of(cartItem)));
    when(cartRepository.findById(1)).thenReturn(Optional.of(cart));
    when(cartItemRepository.findById(cartItem.getCartItemId())).thenReturn(Optional.of(cartItem));
    assertThrows(InsufficientStockException.class, () -> orderService.createOrder(createOrderRequest));
    verify(orderRepository, never()).save(any(Order.class)); // Ensure order is not saved
}

@Test 
public void TestCreateOrderReducesStock() throws CartNotFoundException, InsufficientStockException {
    cart.setCartItems(new ArrayList<>(List.of(cartItem)));
    when(cartRepository.findById(1)).thenReturn(Optional.of(cart));
    when(orderRepository.save(any(Order.class))).thenAnswer(i -> i.getArguments()[0]);
    when(cartItemRepository.findById(cartItem.getCartItemId())).thenReturn(Optional.of(cartItem));
    int initialStock = Product.getStock();
    orderService.createOrder(createOrderRequest);
    assertEquals(initialStock - cartItem.getQuantity(), Product.getStock());
}

@Test 
public void TestCreateOrderRemovesSelectedCartItems() throws CartNotFoundException, InsufficientStockException {
    cart.setCartItems(new ArrayList<>(List.of(cartItem)));
    when(cartRepository.findById(1)).thenReturn(Optional.of(cart));
    when(orderRepository.save(any(Order.class))).thenAnswer(i -> i.getArguments()[0]);
    when(cartItemRepository.findById(cartItem.getCartItemId())).thenReturn(Optional.of(cartItem));
    orderService.createOrder(createOrderRequest);
    assertTrue(cart.getCartItems().isEmpty());
}

@Test 
public void TestCreateOrderSavesOrderAndOrderItems() throws CartNotFoundException, InsufficientStockException {
    cart.setCartItems(new ArrayList<>(List.of(cartItem)));
    when(cartRepository.findById(1)).thenReturn(Optional.of(cart));
    when(orderRepository.save(any(Order.class))).thenAnswer(i -> i.getArguments()[0]);
    when(cartItemRepository.findById(cartItem.getCartItemId())).thenReturn(Optional.of(cartItem));
    Order order = orderService.createOrder(createOrderRequest);
    assertNotNull(order);
    assertEquals(1, order.getItems().size());
    assertEquals(cartItem.getProduct(), order.getItems().get(0).getProduct());
    assertEquals(cartItem.getQuantity(), order.getItems().get(0).getQuantity());
}
}