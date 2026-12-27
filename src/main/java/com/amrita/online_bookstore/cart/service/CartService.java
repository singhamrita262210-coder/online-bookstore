
package com.amrita.online_bookstore.cart.service;

import com.amrita.online_bookstore.cart.dto.AddToCartRequest;
import com.amrita.online_bookstore.cart.dto.CartResponse;
import com.amrita.online_bookstore.cart.dto.UpdateCartItemRequest;

public interface CartService {

    CartResponse addToCart(Long userId, AddToCartRequest request);

    CartResponse getCart(Long userId);

    CartResponse updateCartItem(
            Long userId,
            Long itemId,
            UpdateCartItemRequest request
    );

    void removeCartItem(Long userId, Long itemId);

    void clearCart(Long userId);
}
