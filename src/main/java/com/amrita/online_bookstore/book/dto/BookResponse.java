
package com.amrita.online_bookstore.book.dto;

public record BookResponse(
        Long id,
        String title,
        String author,
        Double price,
        String description,
        Integer stock
) {
}
