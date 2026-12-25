package com.bookmyshow.payment.client;

import com.bookmyshow.payment.client.dto.GatewayPaymentResult;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class MockPaymentGateway {

    public GatewayPaymentResult processPayment(
            String paymentReference,
            boolean shouldSucceed) {

        String transactionId = "TXN-" +
                UUID.randomUUID()
                        .toString()
                        .substring(0, 12)
                        .toUpperCase();

        if (shouldSucceed) {
            return new GatewayPaymentResult(
                    transactionId,
                    true,
                    "Payment successful"
            );
        }

        return new GatewayPaymentResult(
                transactionId,
                false,
                "Payment declined by bank"
        );
    }
}