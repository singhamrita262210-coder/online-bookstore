
package com.amrita.online_bookstore.cart.service;

import com.amrita.online_bookstore.book.entity.Book;
import com.amrita.online_bookstore.book.repository.BookRepository;
import com.amrita.online_bookstore.cart.dto.AddToCartRequest;
import com.amrita.online_bookstore.cart.dto.CartItemResponse;
import com.amrita.online_bookstore.cart.dto.CartResponse;
import com.amrita.online_bookstore.cart.dto.UpdateCartItemRequest;
import com.amrita.online_bookstore.cart.entity.Cart;
import com.amrita.online_bookstore.cart.entity.CartItem;
import com.amrita.online_bookstore.cart.repository.CartItemRepository;
import com.amrita.online_bookstore.cart.repository.CartRepository;
import com.amrita.online_bookstore.exception.ResourceNotFoundException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class CartServiceImpl implements CartService {

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final BookRepository bookRepository;

    public CartServiceImpl(
            CartRepository cartRepository,
            CartItemRepository cartItemRepository,
            BookRepository bookRepository) {

        this.cartRepository = cartRepository;
        this.cartItemRepository = cartItemRepository;
        this.bookRepository = bookRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public CartResponse getCart(Long userId) {

        Cart cart = getOrCreateCart(userId);

        return buildCartResponse(cart);
    }

    @Override
    public void removeCartItem(Long userId, Long itemId) {

        Cart cart = getExistingCart(userId);

        CartItem cartItem = cartItemRepository.findById(itemId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Cart item not found with ID: " + itemId
                        )
                );

        if (!cartItem.getCart().getId().equals(cart.getId())) {
            throw new ResourceNotFoundException(
                    "Cart item does not belong to this user's cart"
            );
        }

        cartItemRepository.delete(cartItem);
    }

    // 5. Clear entire cart
    @Override
    public void clearCart(Long userId) {

        Cart cart = getExistingCart(userId);

        cartItemRepository.deleteByCartId(cart.getId());
    }

    // Find existing cart or create a new one
    private Cart getOrCreateCart(Long userId) {

        return cartRepository.findByUserId(userId)
                .orElseGet(() ->
                        cartRepository.save(new Cart(userId))
                );
    }

    // Find existing cart
    private Cart getExistingCart(Long userId) {

        return cartRepository.findByUserId(userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Cart not found for user ID: " + userId
                        )
                );
    }

    // Build cart response with item subtotals and grand total
    private CartResponse buildCartResponse(Cart cart) {

        List<CartItem> cartItems =
                cartItemRepository.findByCartId(cart.getId());

        List<CartItemResponse> itemResponses = cartItems.stream()
                .map(item -> new CartItemResponse(
                        item.getId(),
                        item.getBook().getId(),
                        item.getBook().getTitle(),
                        item.getBook().getAuthor(),
                        item.getBook().getPrice(),
                        item.getQuantity(),
                        item.getBook().getPrice() * item.getQuantity()
                ))
                .toList();

        double totalPrice = itemResponses.stream()
                .mapToDouble(CartItemResponse::subtotal)
                .sum();

        return new CartResponse(
                cart.getId(),
                cart.getUserId(),
                itemResponses,
                totalPrice
        );
    }


    @Override
    public CartResponse addToCart(Long userId, AddToCartRequest request) {

        Book book = bookRepository.findById(request.bookId())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Book not found with ID: " + request.bookId()
                        )
                );

        Cart cart = getOrCreateCart(userId);

        CartItem cartItem = cartItemRepository
                .findByCartIdAndBookId(cart.getId(), book.getId())
                .orElse(null);

        int existingQuantity = cartItem != null
                ? cartItem.getQuantity()
                : 0;

        int requestedTotal = existingQuantity + request.quantity();

        if (requestedTotal > book.getStock()) {
            throw new IllegalStateException(
                    "Insufficient stock. Available stock: " + book.getStock()
            );
        }

        if (cartItem != null) {
            cartItem.setQuantity(requestedTotal);
        } else {
            cartItem = new CartItem(cart, book, request.quantity());
        }

        cartItemRepository.save(cartItem);

        return buildCartResponse(cart);
    }

    @Override
    public CartResponse updateCartItem(
            Long userId,
            Long itemId,
            UpdateCartItemRequest request) {

        Cart cart = getExistingCart(userId);

        CartItem cartItem = cartItemRepository.findById(itemId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Cart item not found with ID: " + itemId
                        )
                );

        if (!cartItem.getCart().getId().equals(cart.getId())) {
            throw new ResourceNotFoundException(
                    "Cart item does not belong to this user's cart"
            );
        }

        Book book = cartItem.getBook();

        if (request.quantity() > book.getStock()) {
            throw new IllegalStateException(
                    "Insufficient stock. Available stock: " + book.getStock()
            );
        }

        cartItem.setQuantity(request.quantity());

        cartItemRepository.save(cartItem);

        return buildCartResponse(cart);
    }


}
