
package com.amrita.online_bookstore.order.dto;

import java.time.LocalDateTime;
import java.util.List;

public record OrderResponse(
        Long orderId,
        Long userId,
        Double totalAmount,
        String status,
        LocalDateTime orderDate,
        List<OrderItemResponse> items
) {}
