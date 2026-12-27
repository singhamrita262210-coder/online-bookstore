
package com.amrita.online_bookstore.order.controller;

import com.amrita.online_bookstore.book.entity.Book;
import com.amrita.online_bookstore.book.repository.BookRepository;
import com.amrita.online_bookstore.cart.entity.Cart;
import com.amrita.online_bookstore.cart.entity.CartItem;
import com.amrita.online_bookstore.cart.repository.CartItemRepository;
import com.amrita.online_bookstore.cart.repository.CartRepository;
import com.amrita.online_bookstore.order.entity.Order;
import com.amrita.online_bookstore.order.repository.OrderItemRepository;
import com.amrita.online_bookstore.order.repository.OrderRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
class OrderControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private BookRepository bookRepository;

    @Autowired
    private CartRepository cartRepository;

    @Autowired
    private CartItemRepository cartItemRepository;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private OrderItemRepository orderItemRepository;

    private final Long userId = 10L;
    private Book book;

    @BeforeEach
    void setUp() {

        orderItemRepository.deleteAll();
        orderRepository.deleteAll();
        cartItemRepository.deleteAll();
        cartRepository.deleteAll();
        bookRepository.deleteAll();

        book = new Book(
                "Spring Boot",
                "John",
                700.0,
                "Spring Boot Guide"
        );

        // Provide enough inventory for checkout tests.
        book.setStock(10);

        book = bookRepository.save(book);

        Cart cart = cartRepository.save(new Cart(userId));

        cartItemRepository.save(
                new CartItem(cart, book, 2)
        );
    }

    private org.springframework.test.web.servlet.request
            .RequestPostProcessor userJwt() {

        return jwt().authorities(
                new SimpleGrantedAuthority("SCOPE_USER")
        );
    }

    @Test
    void checkout_ShouldReturnCreated() throws Exception {

        mockMvc.perform(post("/api/orders/checkout")
                        .with(userJwt())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "userId": 10
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.userId").value(userId))
                .andExpect(jsonPath("$.totalAmount").value(1400.0))
                .andExpect(jsonPath("$.status").value("CONFIRMED"));
    }

    @Test
    void checkoutWithInvalidRequest_ShouldReturnBadRequest()
            throws Exception {

        mockMvc.perform(post("/api/orders/checkout")
                        .with(userJwt())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "userId": null
                                }
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getOrderById_ShouldReturnOk() throws Exception {

        mockMvc.perform(post("/api/orders/checkout")
                        .with(userJwt())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "userId": 10
                                }
                                """))
                .andExpect(status().isCreated());

        Order order = orderRepository.findAll().get(0);

        mockMvc.perform(get("/api/orders/" + order.getId())
                        .with(userJwt()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.orderId").value(order.getId()))
                .andExpect(jsonPath("$.userId").value(userId))
                .andExpect(jsonPath("$.totalAmount").value(1400.0));
    }

    @Test
    void getOrdersByUserId_ShouldReturnOk() throws Exception {

        mockMvc.perform(post("/api/orders/checkout")
                        .with(userJwt())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "userId": 10
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/orders/user/" + userId)
                        .with(userJwt()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].userId").value(userId));
    }

    @Test
    void getOrderWithoutAuthentication_ShouldReturnUnauthorized()
            throws Exception {

        mockMvc.perform(get("/api/orders/user/" + userId))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void checkoutWithoutAuthentication_ShouldReturnUnauthorized()
            throws Exception {

        mockMvc.perform(post("/api/orders/checkout")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "userId": 10
                                }
                                """))
                .andExpect(status().isUnauthorized());
    }
}
