
package com.amrita.online_bookstore.order.dto;

import jakarta.validation.constraints.NotNull;

public record CheckoutRequest(

        @NotNull(message = "User ID is required")
        Long userId

) {}
