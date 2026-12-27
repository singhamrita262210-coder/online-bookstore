
package com.amrita.online_bookstore.order.dto;

public record OrderItemResponse(
        Long bookId,
        String title,
        Integer quantity,
        Double price,
        Double subtotal
) {
}
