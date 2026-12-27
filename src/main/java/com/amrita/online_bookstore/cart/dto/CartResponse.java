
package com.amrita.online_bookstore.cart.dto;

import java.util.List;

public record CartResponse(
        Long cartId,
        Long userId,
        List<CartItemResponse> items,
        Double totalPrice
) {}
