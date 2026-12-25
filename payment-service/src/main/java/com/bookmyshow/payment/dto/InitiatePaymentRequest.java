package com.bookmyshow.payment.dto;

import com.bookmyshow.payment.entity.Payment;
import jakarta.validation.constraints.NotNull;

public record InitiatePaymentRequest(

        @NotNull(message = "Booking ID is required")
        Long bookingId,

        @NotNull(message = "Payment method is required")
        Payment.PaymentMethod paymentMethod

) {}