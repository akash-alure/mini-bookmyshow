package com.bookmyshow.payment.repository;

import com.bookmyshow.payment.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    Optional<Payment> findByPaymentReference(String paymentReference);

    List<Payment> findByBookingId(Long bookingId);

    List<Payment> findByUserIdOrderByCreatedAtDesc(String userId);

    boolean existsByProviderTransactionId(String providerTransactionId);

    Optional<Payment> findByUserIdAndIdempotencyKey(
            String userId,
            String idempotencyKey
    );
}