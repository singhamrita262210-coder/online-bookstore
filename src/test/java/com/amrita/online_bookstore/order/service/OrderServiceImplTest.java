
package com.amrita.online_bookstore.order.service;

import com.amrita.online_bookstore.book.entity.Book;
import com.amrita.online_bookstore.cart.entity.Cart;
import com.amrita.online_bookstore.cart.entity.CartItem;
import com.amrita.online_bookstore.cart.repository.CartItemRepository;
import com.amrita.online_bookstore.cart.repository.CartRepository;
import com.amrita.online_bookstore.exception.ResourceNotFoundException;
import com.amrita.online_bookstore.order.dto.CheckoutRequest;
import com.amrita.online_bookstore.order.dto.PaymentResponse;
import com.amrita.online_bookstore.order.entity.Order;
import com.amrita.online_bookstore.order.entity.OrderItem;
import com.amrita.online_bookstore.order.entity.OrderStatus;
import com.amrita.online_bookstore.order.repository.OrderItemRepository;
import com.amrita.online_bookstore.order.repository.OrderRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceImplTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private OrderItemRepository orderItemRepository;

    @Mock
    private CartRepository cartRepository;

    @Mock
    private CartItemRepository cartItemRepository;

    @Mock
    private PaymentService paymentService;

    @InjectMocks
    private OrderServiceImpl orderService;

    private Cart cart;
    private Book book;
    private CartItem cartItem;

    @BeforeEach
    void setUp() {

        cart = new Cart(10L);
        cart.setId(1L);

        book = new Book();
        book.setId(100L);
        book.setTitle("Spring Boot");
        book.setAuthor("John");
        book.setPrice(700.0);
        book.setDescription("Spring Boot Guide");
        book.setStock(10);

        cartItem = new CartItem(cart, book, 2);
        cartItem.setId(5L);
    }

    @Test
    void checkout_WhenPaymentSuccessful_ShouldCreateOrderAndClearCart() {

        when(cartRepository.findByUserId(10L))
                .thenReturn(Optional.of(cart));

        when(cartItemRepository.findByCartId(1L))
                .thenReturn(List.of(cartItem));

        when(paymentService.processPayment(1400.0))
                .thenReturn(new PaymentResponse(
                        true, "TXN123", "Payment successful"
                ));

        when(orderRepository.save(any(Order.class)))
                .thenAnswer(invocation -> {
                    Order order = invocation.getArgument(0);
                    order.setId(20L);
                    return order;
                });

        when(orderItemRepository.findByOrderId(20L))
                .thenReturn(List.of());

        var response = orderService.checkout(
                new CheckoutRequest(10L)
        );

        assertNotNull(response);
        assertEquals(20L, response.orderId());
        assertEquals(10L, response.userId());
        assertEquals(1400.0, response.totalAmount());
        assertEquals("CONFIRMED", response.status());

        verify(paymentService).processPayment(1400.0);
        verify(orderRepository).save(any(Order.class));
        verify(orderItemRepository).save(any(OrderItem.class));
        verify(cartItemRepository).deleteByCartId(1L);
    }

    @Test
    void checkout_WhenPaymentFails_ShouldNotClearCart() {

        when(cartRepository.findByUserId(10L))
                .thenReturn(Optional.of(cart));

        when(cartItemRepository.findByCartId(1L))
                .thenReturn(List.of(cartItem));

        when(paymentService.processPayment(1400.0))
                .thenReturn(new PaymentResponse(
                        false, null, "Payment failed"
                ));

        when(orderRepository.save(any(Order.class)))
                .thenAnswer(invocation -> {
                    Order order = invocation.getArgument(0);
                    order.setId(21L);
                    return order;
                });

        when(orderItemRepository.findByOrderId(21L))
                .thenReturn(List.of());

        var response = orderService.checkout(
                new CheckoutRequest(10L)
        );

        assertEquals("PAYMENT_FAILED", response.status());

        verify(orderRepository).save(any(Order.class));
        verify(orderItemRepository).save(any(OrderItem.class));

        verify(cartItemRepository, never())
                .deleteByCartId(any(Long.class));
    }

    @Test
    void checkout_WhenCartIsEmpty_ShouldThrowException() {

        when(cartRepository.findByUserId(10L))
                .thenReturn(Optional.of(cart));

        when(cartItemRepository.findByCartId(1L))
                .thenReturn(List.of());

        assertThrows(
                IllegalStateException.class,
                () -> orderService.checkout(new CheckoutRequest(10L))
        );

        verify(paymentService, never()).processPayment(any());
        verify(orderRepository, never()).save(any(Order.class));
    }

    @Test
    void checkout_WhenCartDoesNotExist_ShouldThrowException() {

        when(cartRepository.findByUserId(10L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> orderService.checkout(new CheckoutRequest(10L))
        );

        verify(paymentService, never()).processPayment(any());
    }

    @Test
    void getOrderById_WhenOrderExists_ShouldReturnOrder() {

        Order order = new Order(10L, 1400.0);
        order.setId(20L);
        order.setStatus(OrderStatus.CONFIRMED);

        when(orderRepository.findById(20L))
                .thenReturn(Optional.of(order));

        when(orderItemRepository.findByOrderId(20L))
                .thenReturn(List.of());

        var response = orderService.getOrderById(20L);

        assertNotNull(response);
        assertEquals(20L, response.orderId());
        assertEquals(10L, response.userId());
        assertEquals(1400.0, response.totalAmount());
        assertEquals("CONFIRMED", response.status());
    }

    @Test
    void getOrderById_WhenOrderDoesNotExist_ShouldThrowException() {

        when(orderRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> orderService.getOrderById(99L)
        );

        verify(orderItemRepository, never()).findByOrderId(any());
    }
}
