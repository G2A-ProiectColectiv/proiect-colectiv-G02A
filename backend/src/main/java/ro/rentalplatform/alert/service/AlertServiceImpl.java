package ro.rentalplatform.alert.service;

import org.springframework.stereotype.Service;
import ro.rentalplatform.alert.domain.AlertReason;
import ro.rentalplatform.alert.repository.AlertDeliveryRepository;

import java.time.Clock;
import java.time.Instant;

@Service
public class AlertServiceImpl implements AlertService {

    private final AlertDeliveryRepository repository;
    private final Clock clock;

    public AlertServiceImpl(AlertDeliveryRepository repository, Clock clock) {
        this.repository = repository;
        this.clock = clock;
    }

    @Override
    public boolean record(Long savedSearchId, Long listingId, AlertReason reason) {
        return repository.insertIfAbsent(savedSearchId, listingId, reason.name(), Instant.now(clock)) == 1;
    }
}
