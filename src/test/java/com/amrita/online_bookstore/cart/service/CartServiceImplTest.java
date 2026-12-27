
package com.amrita.online_bookstore.cart.service;

import com.amrita.online_bookstore.book.entity.Book;
import com.amrita.online_bookstore.book.repository.BookRepository;
import com.amrita.online_bookstore.cart.dto.AddToCartRequest;
import com.amrita.online_bookstore.cart.dto.UpdateCartItemRequest;
import com.amrita.online_bookstore.cart.entity.Cart;
import com.amrita.online_bookstore.cart.entity.CartItem;
import com.amrita.online_bookstore.cart.repository.CartItemRepository;
import com.amrita.online_bookstore.cart.repository.CartRepository;
import com.amrita.online_bookstore.exception.ResourceNotFoundException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CartServiceImplTest {

    @Mock
    private CartRepository cartRepository;

    @Mock
    private CartItemRepository cartItemRepository;

    @Mock
    private BookRepository bookRepository;

    @InjectMocks
    private CartServiceImpl cartService;

    private Cart cart;
    private Book book;
    private CartItem cartItem;

    @BeforeEach
    void setUp() {
        cart = mock(Cart.class);
        book = mock(Book.class);
        cartItem = mock(CartItem.class);

        lenient().when(cart.getId()).thenReturn(1L);
        lenient().when(cart.getUserId()).thenReturn(10L);

        lenient().when(book.getId()).thenReturn(100L);
        lenient().when(book.getTitle()).thenReturn("Spring Boot");
        lenient().when(book.getAuthor()).thenReturn("John");
        lenient().when(book.getPrice()).thenReturn(700.0);
        lenient().when(book.getStock()).thenReturn(10);
    }

    @Test
    void addToCart_ShouldAddBookSuccessfully() {

        AddToCartRequest request = new AddToCartRequest(100L, 2);

        when(bookRepository.findById(100L))
                .thenReturn(Optional.of(book));

        when(cartRepository.findByUserId(10L))
                .thenReturn(Optional.of(cart));

        when(cartItemRepository.findByCartIdAndBookId(1L, 100L))
                .thenReturn(Optional.empty());

        when(cartItemRepository.findByCartId(1L))
                .thenReturn(List.of(cartItem));

        when(cartItem.getId()).thenReturn(5L);
        when(cartItem.getBook()).thenReturn(book);
        when(cartItem.getQuantity()).thenReturn(2);

        var response = cartService.addToCart(10L, request);

        assertNotNull(response);
        assertEquals(1L, response.cartId());
        assertEquals(1400.0, response.totalPrice());

        verify(cartItemRepository).save(any(CartItem.class));
    }

    @Test
    void addToCart_WhenBookDoesNotExist_ShouldThrowException() {

        AddToCartRequest request = new AddToCartRequest(999L, 1);

        when(bookRepository.findById(999L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> cartService.addToCart(10L, request)
        );

        verify(cartItemRepository, never()).save(any());
    }

    @Test
    void getCart_ShouldReturnCartDetails() {

        when(cartRepository.findByUserId(10L))
                .thenReturn(Optional.of(cart));

        when(cartItemRepository.findByCartId(1L))
                .thenReturn(List.of());

        var response = cartService.getCart(10L);

        assertNotNull(response);
        assertEquals(1L, response.cartId());
        assertEquals(10L, response.userId());
        assertEquals(0.0, response.totalPrice());
    }

    @Test
    void updateCartItem_ShouldUpdateQuantity() {

        UpdateCartItemRequest request = new UpdateCartItemRequest(4);

        when(cartRepository.findByUserId(10L))
                .thenReturn(Optional.of(cart));

        when(cartItemRepository.findById(5L))
                .thenReturn(Optional.of(cartItem));

        when(cartItem.getCart()).thenReturn(cart);
        when(cartItem.getId()).thenReturn(5L);
        when(cartItem.getBook()).thenReturn(book);
        when(cartItem.getQuantity()).thenReturn(4);

        when(cartItemRepository.findByCartId(1L))
                .thenReturn(List.of(cartItem));

        var response = cartService.updateCartItem(10L, 5L, request);

        verify(cartItem).setQuantity(4);
        verify(cartItemRepository).save(cartItem);
        assertEquals(2800.0, response.totalPrice());
    }

    @Test
    void removeCartItem_ShouldDeleteItem() {

        when(cartRepository.findByUserId(10L))
                .thenReturn(Optional.of(cart));

        when(cartItemRepository.findById(5L))
                .thenReturn(Optional.of(cartItem));

        when(cartItem.getCart()).thenReturn(cart);

        cartService.removeCartItem(10L, 5L);

        verify(cartItemRepository).delete(cartItem);
    }

    @Test
    void clearCart_ShouldDeleteAllItems() {

        when(cartRepository.findByUserId(10L))
                .thenReturn(Optional.of(cart));

        cartService.clearCart(10L);

        verify(cartItemRepository).deleteByCartId(1L);
    }

    @Test
    void updateCartItem_WhenItemBelongsToAnotherCart_ShouldThrowException() {

        Cart anotherCart = mock(Cart.class);

        when(cartRepository.findByUserId(10L))
                .thenReturn(Optional.of(cart));

        when(cartItemRepository.findById(5L))
                .thenReturn(Optional.of(cartItem));

        when(cartItem.getCart()).thenReturn(anotherCart);
        when(anotherCart.getId()).thenReturn(2L);

        assertThrows(
                ResourceNotFoundException.class,
                () -> cartService.updateCartItem(
                        10L,
                        5L,
                        new UpdateCartItemRequest(3)
                )
        );

        verify(cartItemRepository, never()).save(any());
    }
}
