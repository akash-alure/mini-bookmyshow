package com.bookmyshow.payment.util;

import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class PaymentReferenceGenerator {

    //PAY-A12BC34DEF56
    public String generate() {
        return "PAY-" + UUID.randomUUID()
                .toString()
                .replace("-", "")
                .substring(0, 12)
                .toUpperCase();
    }
}
/*
Why separate payment and booking references?
- Booking reference identifies the customer's booking.
- Payment reference identifies an individual payment attempt.
- One booking may have multiple payment attempts, for example, if the first payment fails.
    This separation also helps with retries and payment reconciliation.
 */