
package com.amrita.online_bookstore.order.service;

import com.amrita.online_bookstore.order.dto.PaymentResponse;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class DummyPaymentService implements PaymentService {

    @Override
    public PaymentResponse processPayment(Double amount) {

        if (amount == null || amount <= 0) {
            return new PaymentResponse(
                    false,
                    null,
                    "Invalid payment amount"
            );
        }

        // Simulate a successful payment
        String transactionId = UUID.randomUUID().toString();

        return new PaymentResponse(
                true,
                transactionId,
                "Payment successful"
        );
    }
}
