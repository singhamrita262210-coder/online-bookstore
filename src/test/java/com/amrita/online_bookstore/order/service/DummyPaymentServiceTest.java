
package com.amrita.online_bookstore.order.service;

import com.amrita.online_bookstore.order.dto.PaymentResponse;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DummyPaymentServiceTest {

    private final DummyPaymentService paymentService =
            new DummyPaymentService();

    @Test
    void processPayment_WhenAmountIsValid_ShouldSucceed() {

        PaymentResponse response =
                paymentService.processPayment(1400.0);

        assertTrue(response.successful());
        assertNotNull(response.transactionId());
        assertEquals("Payment successful", response.message());
    }

    @Test
    void processPayment_WhenAmountIsZero_ShouldFail() {

        PaymentResponse response =
                paymentService.processPayment(0.0);

        assertFalse(response.successful());
        assertNull(response.transactionId());
        assertEquals("Invalid payment amount", response.message());
    }

    @Test
    void processPayment_WhenAmountIsNegative_ShouldFail() {

        PaymentResponse response =
                paymentService.processPayment(-100.0);

        assertFalse(response.successful());
        assertNull(response.transactionId());
        assertEquals("Invalid payment amount", response.message());
    }

    @Test
    void processPayment_WhenAmountIsNull_ShouldFail() {

        PaymentResponse response =
                paymentService.processPayment(null);

        assertFalse(response.successful());
        assertNull(response.transactionId());
        assertEquals("Invalid payment amount", response.message());
    }

    @Test
    void processPayment_WhenCalledTwice_ShouldGenerateDifferentTransactionIds() {

        PaymentResponse first =
                paymentService.processPayment(500.0);

        PaymentResponse second =
                paymentService.processPayment(500.0);

        assertNotNull(first.transactionId());
        assertNotNull(second.transactionId());

        assertNotEquals(
                first.transactionId(),
                second.transactionId()
        );
    }
}
