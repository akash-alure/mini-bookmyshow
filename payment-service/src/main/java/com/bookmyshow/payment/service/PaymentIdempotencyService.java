package com.bookmyshow.payment.service;

import com.bookmyshow.payment.entity.Payment;
import com.bookmyshow.payment.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PaymentIdempotencyService {

    private final PaymentRepository paymentRepository;

    /*
    Why REQUIRES_NEW?
    - It starts an independent transaction.
    - It doesn't participate in the failed payment insertion transaction.
    - It can retrieve the payment committed by the competing request.
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public Payment findExistingPayment(
            String userId,
            String idempotencyKey) {

        return paymentRepository
                .findByUserIdAndIdempotencyKey(userId, idempotencyKey)
                .orElse(null);
    }
}

/*
PaymentIdempotencyService must be a separate Spring bean so the transactional method is invoked through Spring's transaction proxy.
 */