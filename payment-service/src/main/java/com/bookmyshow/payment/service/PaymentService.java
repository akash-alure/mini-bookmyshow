
package com.bookmyshow.payment.service;

import com.bookmyshow.payment.client.BookingClient;
import com.bookmyshow.payment.client.MockPaymentGateway;
import com.bookmyshow.payment.client.MockRefundGateway;
import com.bookmyshow.payment.client.dto.BookingResponse;
import com.bookmyshow.payment.client.dto.GatewayPaymentResult;
import com.bookmyshow.payment.dto.InitiatePaymentRequest;
import com.bookmyshow.payment.dto.PaymentResponse;
import com.bookmyshow.payment.entity.Payment;
import com.bookmyshow.payment.producer.KafkaProducerService;
import com.bookmyshow.payment.producer.PaymentEventFactory;
import com.bookmyshow.payment.repository.PaymentRepository;
import com.bookmyshow.payment.util.PaymentReferenceGenerator;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.Optional;

/*
Validation	                    Reason
Booking ownership	            Prevent paying for another user's booking
Booking status	                Only pending bookings can be paid
Expiry check	                Prevent payment initiation after the booking hold expires
Amount from Booking Service	    Prevent client-side amount manipulation

Payment Service now supports:
1. Duplicate prevention: Same user and key cannot create multiple payment records.
2. Safe retries: Returns the existing payment for an identical request.
3. Request consistency: Rejects reuse of a key with different booking or payment details.
4. Database protection: Composite unique constraint on (user_id, idempotency_key).
5. Concurrent insert handling: Attempts to recover when simultaneous requests conflict.
 */
@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final BookingClient bookingClient;
    private final PaymentReferenceGenerator paymentReferenceGenerator;
    private final MockPaymentGateway mockPaymentGateway;
    private final MockRefundGateway mockRefundGateway;
    private final PaymentIdempotencyService paymentIdempotencyService;
    private final KafkaProducerService kafkaProducerService;
    private final PaymentEventFactory paymentEventFactory;
    private final OutboxService outboxService;

    @Transactional
    public PaymentResponse initiatePayment(
            String userId,
            String accessToken,
            String idempotencyKey,
            InitiatePaymentRequest request) {

        Optional<Payment> existingPayment =
                paymentRepository.findByUserIdAndIdempotencyKey(
                        userId,
                        idempotencyKey
                );

        if (existingPayment.isPresent()) {
            Payment payment = existingPayment.get();

            if (!payment.getBookingId().equals(request.bookingId())
                    || payment.getPaymentMethod() != request.paymentMethod()) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Idempotency-Key already used with a different request"
                );
            }

            return new PaymentResponse(
                    payment.getId(),
                    payment.getPaymentReference(),
                    payment.getBookingId(),
                    payment.getAmount(),
                    payment.getPaymentMethod().name(),
                    payment.getStatus().name(),
                    payment.getProviderTransactionId(),
                    payment.getRefundTransactionId(),
                    payment.getRefundFailureReason(),
                    payment.getBookingCancellationFailureReason(),
                    payment.getCreatedAt()
            );
        }

        // 1. Fetch booking details from Booking Service
        BookingResponse booking = bookingClient.getBooking(
                request.bookingId(),
                accessToken
        );

        // 2. Verify booking ownership
        if (!booking.userId().equals(userId)) {
            throw new IllegalArgumentException(
                    "You are not authorized to pay for this booking"
            );
        }

        // 3. Verify booking status
        if (!"PENDING".equalsIgnoreCase(booking.status())) {
            throw new IllegalArgumentException(
                    "Payment is not allowed for booking with status: "
                            + booking.status()
            );
        }

        // 4. Verify booking has not expired
        if (booking.expiresAt() == null
                || !booking.expiresAt().isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException(
                    "Booking has expired. Please create a new booking."
            );
        }

        // 5. Create payment
        Payment payment = new Payment();

        payment.setPaymentReference(
                paymentReferenceGenerator.generate()
        );

        payment.setBookingId(booking.bookingId());
        payment.setUserId(userId);
        payment.setIdempotencyKey(idempotencyKey);
        payment.setAmount(booking.totalAmount());
        payment.setPaymentMethod(request.paymentMethod());
        payment.setStatus(Payment.PaymentStatus.INITIATED);

        // 6. Persist payment
        Payment savedPayment;

        try {
            /*
            Why saveAndFlush() instead of save()?
            - save() may defer the SQL insert until transaction commit.
            - saveAndFlush() forces the insert immediately.
            - This lets us catch the unique-constraint violation here and
              retrieve the payment created by the competing request.
             */
            savedPayment = paymentRepository.saveAndFlush(payment);
        } catch (DataIntegrityViolationException ex) {

            Payment existing = paymentIdempotencyService.findExistingPayment(
                    userId,
                    idempotencyKey
            );

            if (existing == null) {
                throw ex;
            }

            if (!existing.getBookingId().equals(request.bookingId())
                    || existing.getPaymentMethod() != request.paymentMethod()) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Idempotency-Key already used with a different request"
                );
            }

            return new PaymentResponse(
                    existing.getId(),
                    existing.getPaymentReference(),
                    existing.getBookingId(),
                    existing.getAmount(),
                    existing.getPaymentMethod().name(),
                    existing.getStatus().name(),
                    existing.getProviderTransactionId(),
                    existing.getRefundTransactionId(),
                    existing.getRefundFailureReason(),
                    existing.getBookingCancellationFailureReason(),
                    existing.getCreatedAt()
            );
        }

        // 7. Return response
        return new PaymentResponse(
                savedPayment.getId(),
                savedPayment.getPaymentReference(),
                savedPayment.getBookingId(),
                savedPayment.getAmount(),
                savedPayment.getPaymentMethod().name(),
                savedPayment.getStatus().name(),
                savedPayment.getProviderTransactionId(),
                savedPayment.getRefundTransactionId(),
                savedPayment.getRefundFailureReason(),
                savedPayment.getBookingCancellationFailureReason(),
                savedPayment.getCreatedAt()
        );
    }

    @Transactional
    public PaymentResponse processPayment(
            Long paymentId,
            String userId,
            String accessToken,
            boolean shouldSucceed) {

        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() ->
                        new EntityNotFoundException("Payment not found: " + paymentId));

        if (!payment.getUserId().equals(userId)) {
            throw new EntityNotFoundException("Payment not found: " + paymentId);
        }

        if (payment.getStatus() != Payment.PaymentStatus.INITIATED) {
            throw new IllegalArgumentException(
                    "Payment cannot be processed. Current status: " + payment.getStatus());
        }

        // Recheck booking immediately before processing payment
        BookingResponse booking = bookingClient.getBooking(
                payment.getBookingId(), accessToken);

        if (!"PENDING".equalsIgnoreCase(booking.status())) {
            throw new IllegalArgumentException(
                    "Payment cannot be processed for booking with status: "
                            + booking.status());
        }

        if (booking.expiresAt() == null
                || !booking.expiresAt().isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException(
                    "Booking has expired. Please create a new booking.");
        }

        GatewayPaymentResult result =
                mockPaymentGateway.processPayment(
                        payment.getPaymentReference(), shouldSucceed);

        payment.setProviderTransactionId(result.transactionId());

        if (result.successful()) {
            payment.setStatus(Payment.PaymentStatus.SUCCESS);
            payment.setFailureReason(null);

            // Confirm booking after successful payment
            try {
                bookingClient.confirmBooking(
                        payment.getBookingId(),
                        accessToken
                );
            } catch (Exception ex) {
                // Payment succeeded, but booking confirmation failed.
                // Mark refund as pending for compensation.
                payment.setStatus(Payment.PaymentStatus.REFUND_PENDING);
                payment.setRefundFailureReason(
                        "Booking confirmation failed: " + ex.getMessage()
                );
            }

        } else {
            payment.setStatus(Payment.PaymentStatus.FAILED);
            payment.setFailureReason(result.message());
        }

        Payment updatedPayment = paymentRepository.save(payment);
        if (result.successful()) {

            var event = paymentEventFactory.success(updatedPayment);

            outboxService.saveEvent(
                    event.eventId(),
                    "PAYMENT",
                    updatedPayment.getId().toString(),
                    "PAYMENT_SUCCESS",
                    "payment-success",
                    updatedPayment.getBookingId().toString(),
                    event
            );

        } else {

            var event = paymentEventFactory.failed(updatedPayment);

            outboxService.saveEvent(
                    event.eventId(),
                    "PAYMENT",
                    updatedPayment.getId().toString(),
                    "PAYMENT_FAILED",
                    "payment-failed",
                    updatedPayment.getBookingId().toString(),
                    event
            );
        }

        return new PaymentResponse(
                updatedPayment.getId(),
                updatedPayment.getPaymentReference(),
                updatedPayment.getBookingId(),
                updatedPayment.getAmount(),
                updatedPayment.getPaymentMethod().name(),
                updatedPayment.getStatus().name(),
                updatedPayment.getProviderTransactionId(),
                updatedPayment.getRefundTransactionId(),
                updatedPayment.getRefundFailureReason(),
                updatedPayment.getBookingCancellationFailureReason(),
                updatedPayment.getCreatedAt()
        );
    }

    @Transactional
    public PaymentResponse initiateRefund(Long paymentId, String userId) {

        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() ->
                        new EntityNotFoundException("Payment not found: " + paymentId));

        if (!payment.getUserId().equals(userId)) {
            throw new EntityNotFoundException("Payment not found: " + paymentId);
        }

        if (payment.getStatus() != Payment.PaymentStatus.SUCCESS) {
            throw new IllegalArgumentException(
                    "Refund cannot be initiated for payment with status: "
                            + payment.getStatus());
        }

        payment.setStatus(Payment.PaymentStatus.REFUND_PENDING);

        Payment updatedPayment = paymentRepository.save(payment);

        return new PaymentResponse(
                updatedPayment.getId(),
                updatedPayment.getPaymentReference(),
                updatedPayment.getBookingId(),
                updatedPayment.getAmount(),
                updatedPayment.getPaymentMethod().name(),
                updatedPayment.getStatus().name(),
                updatedPayment.getProviderTransactionId(),
                updatedPayment.getRefundTransactionId(),
                updatedPayment.getRefundFailureReason(),
                updatedPayment.getBookingCancellationFailureReason(),
                updatedPayment.getCreatedAt()
        );
    }

    @Transactional
    public PaymentResponse processRefund(Long paymentId, String userId, String accessToken,
                                         boolean shouldSucceed) {
        {

            Payment payment = paymentRepository.findById(paymentId)
                    .orElseThrow(() ->
                            new EntityNotFoundException("Payment not found: " + paymentId));

            if (!payment.getUserId().equals(userId)) {
                throw new EntityNotFoundException("Payment not found: " + paymentId);
            }

            if (payment.getStatus() != Payment.PaymentStatus.REFUND_PENDING) {
                throw new IllegalArgumentException(
                        "Refund cannot be processed. Current status: " + payment.getStatus());
            }

            MockRefundGateway.RefundResult result =
                    mockRefundGateway.processRefund(
                            payment.getPaymentReference(),
                            shouldSucceed
                    );

            if (result.successful()) {

                // 1. Mark refund as successful
                payment.setStatus(Payment.PaymentStatus.REFUNDED);
                payment.setRefundTransactionId(result.refundTransactionId());
                payment.setRefundFailureReason(null);

                // 2. Automatically cancel the booking
                try {
                    bookingClient.cancelBooking(
                            payment.getBookingId(),
                            accessToken
                    );

                    // Cancellation successful
                    payment.setBookingCancellationFailureReason(null);

                } catch (Exception ex) {

                    // Refund is successful, but booking cancellation failed.
                    // Do NOT retry the refund.
                    payment.setBookingCancellationFailureReason(
                            "Refund successful, but booking cancellation failed: "
                                    + ex.getMessage()
                    );
                }

            } else {

                // Refund failed. Keep it pending for retry.
                payment.setRefundFailureReason(result.message());
            }

            Payment updatedPayment = paymentRepository.save(payment);

            if (result.successful()) {

                var event = paymentEventFactory.refundCompleted(updatedPayment);

                outboxService.saveEvent(
                        event.eventId(),
                        "PAYMENT",
                        updatedPayment.getId().toString(),
                        "REFUND_COMPLETED",
                        "refund-completed",
                        updatedPayment.getBookingId().toString(),
                        event
                );
            }

            return new PaymentResponse(
                    updatedPayment.getId(),
                    updatedPayment.getPaymentReference(),
                    updatedPayment.getBookingId(),
                    updatedPayment.getAmount(),
                    updatedPayment.getPaymentMethod().name(),
                    updatedPayment.getStatus().name(),
                    updatedPayment.getProviderTransactionId(),
                    updatedPayment.getRefundTransactionId(),
                    updatedPayment.getRefundFailureReason(),
                    updatedPayment.getBookingCancellationFailureReason(),
                    updatedPayment.getCreatedAt()
            );
        }
    }

    /*
    Why afterCommit()?
    Suppose your payment database transaction fails. We don't want to publish a Kafka
    event for a payment that was never committed.
    This ensures Kafka publishing starts only after the database transaction commits.
     */
    private void publishAfterCommit(String topic, String key, Object event) {

        TransactionSynchronizationManager.registerSynchronization(
                new TransactionSynchronization() {

                    @Override
                    public void afterCommit() {
                        kafkaProducerService.publishEvent(topic, key, event);
                    }
                }
        );
    }
}
