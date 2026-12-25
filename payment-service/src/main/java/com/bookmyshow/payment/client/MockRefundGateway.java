package com.bookmyshow.payment.client;

import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class MockRefundGateway {

    public RefundResult processRefund(
            String paymentReference,
            boolean shouldSucceed) {

        String refundTransactionId =
                "REF-" + UUID.randomUUID()
                        .toString()
                        .substring(0, 12)
                        .toUpperCase();

        if (shouldSucceed) {
            return new RefundResult(
                    refundTransactionId,
                    true,
                    "Refund successful"
            );
        }

        return new RefundResult(
                refundTransactionId,
                false,
                "Refund failed at payment gateway"
        );
    }

    public record RefundResult(
            String refundTransactionId,
            boolean successful,
            String message
    ) {}
}