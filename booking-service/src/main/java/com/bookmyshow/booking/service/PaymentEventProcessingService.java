
package com.bookmyshow.booking.service;

import com.bookmyshow.booking.repository.ProcessedEventRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

@Service
@RequiredArgsConstructor
public class PaymentEventProcessingService {

    private final ProcessedEventRepository processedEventRepository;

    @Transactional
    public void processEvent(Map<String, Object> event, String eventType) {

        Object eventIdValue = event.get("eventId");

        if (eventIdValue == null || eventIdValue.toString().isBlank()) {
            throw new IllegalArgumentException("Event ID is missing");
        }

        String eventId = eventIdValue.toString();

        int insertedRows = processedEventRepository.insertIfNotExists(
                eventId,
                eventType
        );

        if (insertedRows == 0) {
            System.out.println("Duplicate event ignored: " + eventId);
            return;
        }

        // Actual business processing will be added here.

        System.out.println("Processing event: " + eventType);
        System.out.println("Event details: " + event);
    }
}
