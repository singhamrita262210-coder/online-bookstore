
package com.amrita.online_bookstore.order.service;

import com.amrita.online_bookstore.order.dto.CheckoutRequest;
import com.amrita.online_bookstore.order.dto.OrderResponse;

import java.util.List;

public interface OrderService {

    OrderResponse checkout(CheckoutRequest request);

    OrderResponse getOrderById(Long orderId);

    List<OrderResponse> getOrdersByUserId(Long userId);
}
