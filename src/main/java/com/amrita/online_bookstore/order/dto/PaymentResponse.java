
package com.amrita.online_bookstore.order.dto;

public record PaymentResponse(
        boolean successful,
        String transactionId,
        String message
) {}
