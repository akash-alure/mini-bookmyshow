
package com.bookmyshow.booking.service;

import com.bookmyshow.booking.repository.ProcessedEventRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class EventIdempotencyService {

    private final ProcessedEventRepository processedEventRepository;

    @Transactional
    public boolean markAsProcessed(String eventId, String eventType) {

        int insertedRows = processedEventRepository.insertIfNotExists(
                eventId,
                eventType
        );

        return insertedRows == 1;
    }
}
