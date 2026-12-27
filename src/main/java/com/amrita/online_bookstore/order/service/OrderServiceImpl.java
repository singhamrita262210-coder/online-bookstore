
package com.amrita.online_bookstore.order.service;

import com.amrita.online_bookstore.book.entity.Book;
import com.amrita.online_bookstore.cart.entity.Cart;
import com.amrita.online_bookstore.cart.entity.CartItem;
import com.amrita.online_bookstore.cart.repository.CartItemRepository;
import com.amrita.online_bookstore.cart.repository.CartRepository;

import com.amrita.online_bookstore.exception.ResourceNotFoundException;

import com.amrita.online_bookstore.order.dto.CheckoutRequest;
import com.amrita.online_bookstore.order.dto.OrderItemResponse;
import com.amrita.online_bookstore.order.dto.OrderResponse;
import com.amrita.online_bookstore.order.dto.PaymentResponse;

import com.amrita.online_bookstore.order.entity.Order;
import com.amrita.online_bookstore.order.entity.OrderItem;
import com.amrita.online_bookstore.order.entity.OrderStatus;

import com.amrita.online_bookstore.order.repository.OrderItemRepository;
import com.amrita.online_bookstore.order.repository.OrderRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final PaymentService paymentService;

    public OrderServiceImpl(
            OrderRepository orderRepository,
            OrderItemRepository orderItemRepository,
            CartRepository cartRepository,
            CartItemRepository cartItemRepository,
            PaymentService paymentService) {

        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
        this.cartRepository = cartRepository;
        this.cartItemRepository = cartItemRepository;
        this.paymentService = paymentService;
    }

    // 1. Checkout

    @Override
    public OrderResponse checkout(CheckoutRequest request) {

        Long userId = request.userId();

        Cart cart = cartRepository.findByUserId(userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Cart not found for user ID: " + userId
                        )
                );

        List<CartItem> cartItems =
                cartItemRepository.findByCartId(cart.getId());

        if (cartItems.isEmpty()) {
            throw new IllegalStateException(
                    "Cannot checkout because the cart is empty"
            );
        }

        // Validate inventory before payment
        for (CartItem cartItem : cartItems) {

            Book book = cartItem.getBook();

            if (cartItem.getQuantity() > book.getStock()) {
                throw new IllegalStateException(
                        "Insufficient stock for book: " + book.getTitle()
                                + ". Available stock: " + book.getStock()
                );
            }
        }

        // Calculate total amount
        double totalAmount = cartItems.stream()
                .mapToDouble(item ->
                        item.getBook().getPrice() * item.getQuantity()
                )
                .sum();

        // Process dummy payment
        PaymentResponse payment =
                paymentService.processPayment(totalAmount);

        // Create order
        Order order = new Order(userId, totalAmount);

        if (payment.successful()) {
            order.setStatus(OrderStatus.CONFIRMED);
        } else {
            order.setStatus(OrderStatus.PAYMENT_FAILED);
        }

        Order savedOrder = orderRepository.save(order);

        // Save order items
        for (CartItem cartItem : cartItems) {

            OrderItem orderItem = new OrderItem(
                    savedOrder,
                    cartItem.getBook(),
                    cartItem.getQuantity(),
                    cartItem.getBook().getPrice()
            );

            orderItemRepository.save(orderItem);

            // Deduct stock only after successful payment
            if (payment.successful()) {
                Book book = cartItem.getBook();
                book.setStock(book.getStock() - cartItem.getQuantity());
            }
        }

        // Clear cart only after successful payment
        if (payment.successful()) {
            cartItemRepository.deleteByCartId(cart.getId());
        }

        return buildOrderResponse(savedOrder);
    }

    // 2. Get order by ID
    @Override
    @Transactional(readOnly = true)
    public OrderResponse getOrderById(Long orderId) {

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Order not found with ID: " + orderId
                        )
                );

        return buildOrderResponse(order);
    }

    // 3. Get all orders for a user
    @Override
    @Transactional(readOnly = true)
    public List<OrderResponse> getOrdersByUserId(Long userId) {

        return orderRepository.findByUserId(userId)
                .stream()
                .map(this::buildOrderResponse)
                .toList();
    }

    // Convert order entity into response DTO
    private OrderResponse buildOrderResponse(Order order) {

        List<OrderItemResponse> items =
                orderItemRepository.findByOrderId(order.getId())
                        .stream()
                        .map(item -> new OrderItemResponse(
                                item.getBook().getId(),
                                item.getBook().getTitle(),
                                item.getQuantity(),
                                item.getPrice(),
                                item.getPrice() * item.getQuantity()
                        ))
                        .toList();

        return new OrderResponse(
                order.getId(),
                order.getUserId(),
                order.getTotalAmount(),
                order.getStatus().name(),
                order.getOrderDate(),
                items
        );
    }
}
