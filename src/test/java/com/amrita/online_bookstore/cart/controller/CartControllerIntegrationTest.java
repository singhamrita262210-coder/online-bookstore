
package com.amrita.online_bookstore.cart.controller;

import com.amrita.online_bookstore.book.entity.Book;
import com.amrita.online_bookstore.book.repository.BookRepository;
import com.amrita.online_bookstore.cart.entity.CartItem;
import com.amrita.online_bookstore.cart.repository.CartItemRepository;
import com.amrita.online_bookstore.cart.repository.CartRepository;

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
class CartControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private BookRepository bookRepository;

    @Autowired
    private CartRepository cartRepository;

    @Autowired
    private CartItemRepository cartItemRepository;

    private Book book;
    private Long userId = 10L;
    private Long cartItemId;

    private static final String ADD_REQUEST = """
            {
                "bookId": %d,
                "quantity": 2
            }
            """;

    @BeforeEach
    void setUp() {

        cartItemRepository.deleteAll();
        cartRepository.deleteAll();
        bookRepository.deleteAll();

        book = new Book(
                "Spring Boot",
                "John",
                700.0,
                "Spring Boot Guide"
        );
        book.setStock(20);

        book = bookRepository.save(book);
    }

    private org.springframework.test.web.servlet.request
            .RequestPostProcessor userJwt() {

        return jwt().authorities(
                new SimpleGrantedAuthority("SCOPE_USER")
        );
    }

    @Test
    void addToCart_ShouldReturnCreated() throws Exception {

        mockMvc.perform(post("/api/cart/" + userId + "/items")
                        .with(userJwt())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(ADD_REQUEST.formatted(book.getId())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.userId").value(userId))
                .andExpect(jsonPath("$.totalPrice").value(1400.0));
    }

    @Test
    void getCart_ShouldReturnOk() throws Exception {

        mockMvc.perform(post("/api/cart/" + userId + "/items")
                        .with(userJwt())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(ADD_REQUEST.formatted(book.getId())))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/cart/" + userId)
                        .with(userJwt()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.userId").value(userId))
                .andExpect(jsonPath("$.items.length()").value(1));
    }

    @Test
    void updateCartItem_ShouldReturnOk() throws Exception {

        mockMvc.perform(post("/api/cart/" + userId + "/items")
                        .with(userJwt())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(ADD_REQUEST.formatted(book.getId())))
                .andExpect(status().isCreated());

        CartItem item = cartItemRepository.findByCartId(
                cartRepository.findByUserId(userId).orElseThrow().getId()
        ).get(0);

        cartItemId = item.getId();

        mockMvc.perform(put(
                        "/api/cart/" + userId + "/items/" + cartItemId
                )
                        .with(userJwt())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "quantity": 3
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalPrice").value(2100.0));
    }

    @Test
    void addToCart_WhenQuantityExceedsStock_ShouldReturnBadRequest()
            throws Exception {

        book.setStock(3);
        bookRepository.save(book);

        String request = """
                {
                    "bookId": %d,
                    "quantity": 4
                }
                """.formatted(book.getId());

        mockMvc.perform(post("/api/cart/" + userId + "/items")
                        .with(userJwt())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isBadRequest());
    }

    @Test
    void updateCartItem_WhenQuantityExceedsStock_ShouldReturnBadRequest()
            throws Exception {

        mockMvc.perform(post("/api/cart/" + userId + "/items")
                        .with(userJwt())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(ADD_REQUEST.formatted(book.getId())))
                .andExpect(status().isCreated());

        CartItem item = cartItemRepository.findByCartId(
                cartRepository.findByUserId(userId).orElseThrow().getId()
        ).get(0);

        String request = """
                {
                    "quantity": 25
                }
                """;

        mockMvc.perform(put(
                        "/api/cart/" + userId + "/items/" + item.getId()
                )
                        .with(userJwt())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isBadRequest());
    }

    @Test
    void removeCartItem_ShouldReturnNoContent() throws Exception {

        mockMvc.perform(post("/api/cart/" + userId + "/items")
                        .with(userJwt())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(ADD_REQUEST.formatted(book.getId())))
                .andExpect(status().isCreated());

        CartItem item = cartItemRepository.findByCartId(
                cartRepository.findByUserId(userId).orElseThrow().getId()
        ).get(0);

        mockMvc.perform(delete(
                        "/api/cart/" + userId + "/items/" + item.getId()
                )
                        .with(userJwt()))
                .andExpect(status().isNoContent());
    }

    @Test
    void clearCart_ShouldReturnNoContent() throws Exception {

        mockMvc.perform(post("/api/cart/" + userId + "/items")
                        .with(userJwt())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(ADD_REQUEST.formatted(book.getId())))
                .andExpect(status().isCreated());

        mockMvc.perform(delete("/api/cart/" + userId)
                        .with(userJwt()))
                .andExpect(status().isNoContent());
    }

    @Test
    void getCartWithoutAuthentication_ShouldReturnUnauthorized()
            throws Exception {

        mockMvc.perform(get("/api/cart/" + userId))
                .andExpect(status().isUnauthorized());
    }
}
