
package com.bookmyshow.payment.controller;

import com.bookmyshow.payment.dto.InitiatePaymentRequest;
import com.bookmyshow.payment.dto.PaymentResponse;
import com.bookmyshow.payment.service.PaymentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PaymentResponse initiatePayment(
            @AuthenticationPrincipal Jwt jwt,
            @RequestHeader("Idempotency-Key") String idempotencyKey,
            @Valid @RequestBody InitiatePaymentRequest request) {

        if (idempotencyKey == null || idempotencyKey.isBlank()) {
            throw new IllegalArgumentException("Idempotency-Key header is required");
        }

        String userId = jwt.getSubject();
        String accessToken = jwt.getTokenValue();

        return paymentService.initiatePayment(
                userId,
                accessToken,
                idempotencyKey,
                request
        );
    }

    @PostMapping("/{paymentId}/process")
    public PaymentResponse processPayment(
            @PathVariable Long paymentId,
            @RequestParam(defaultValue = "true") boolean success,
            @AuthenticationPrincipal Jwt jwt) {

        return paymentService.processPayment(
                paymentId,
                jwt.getSubject(),
                jwt.getTokenValue(),
                success
        );
    }

    @PostMapping("/{paymentId}/refund")
    public PaymentResponse initiateRefund(
            @PathVariable Long paymentId,
            @AuthenticationPrincipal Jwt jwt) {

        return paymentService.initiateRefund(
                paymentId,
                jwt.getSubject()
        );
    }

    @PostMapping("/{paymentId}/refund/process")
    public PaymentResponse processRefund(
            @PathVariable Long paymentId,
            @RequestParam(defaultValue = "true") boolean success,
            @AuthenticationPrincipal Jwt jwt) {

        return paymentService.processRefund(
                paymentId,
                jwt.getSubject(),
                jwt.getTokenValue(),
                success
        );
    }
}
