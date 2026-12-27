
package com.amrita.online_bookstore.order.service;

import com.amrita.online_bookstore.order.dto.PaymentResponse;

public interface PaymentService {

    PaymentResponse processPayment(Double amount);

}
