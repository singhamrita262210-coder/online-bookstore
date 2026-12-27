
package com.amrita.online_bookstore.cart.dto;

public record CartItemResponse(
        Long itemId,
        Long bookId,
        String title,
        String author,
        Double price,
        Integer quantity,
        Double subtotal
) {}
