package ro.rentalplatform.alert.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import ro.rentalplatform.alert.config.AlertProperties;
import ro.rentalplatform.alert.domain.AlertDelivery;
import ro.rentalplatform.alert.repository.AlertDeliveryRepository;
import ro.rentalplatform.listing.dto.ListingSummaryDto;
import ro.rentalplatform.listing.service.ListingSearchService;
import ro.rentalplatform.notification.EmailService;
import ro.rentalplatform.savedsearch.domain.AlertFrequency;
import ro.rentalplatform.savedsearch.service.AlertableSearch;
import ro.rentalplatform.savedsearch.service.SavedSearchAlertSource;
import ro.rentalplatform.user.domain.UserStatus;
import ro.rentalplatform.user.dto.UserDto;
import ro.rentalplatform.user.service.UserService;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Service
public class AlertDispatchServiceImpl implements AlertDispatchService {

    private static final String TEMPLATE = "email/saved-search-alert";

    private final AlertDeliveryRepository deliveryRepository;
    private final SavedSearchAlertSource alertSource;
    private final ListingSearchService listingSearchService;
    private final UserService userService;
    private final EmailService emailService;
    private final AlertEmailModelBuilder modelBuilder;
    private final AlertProperties properties;
    private final Clock clock;
    private final TransactionTemplate transactionTemplate;

    public AlertDispatchServiceImpl(AlertDeliveryRepository deliveryRepository,
                                    SavedSearchAlertSource alertSource,
                                    ListingSearchService listingSearchService,
                                    UserService userService,
                                    EmailService emailService,
                                    AlertEmailModelBuilder modelBuilder,
                                    AlertProperties properties,
                                    Clock clock,
                                    PlatformTransactionManager transactionManager) {
        this.deliveryRepository = deliveryRepository;
        this.alertSource = alertSource;
        this.listingSearchService = listingSearchService;
        this.userService = userService;
        this.emailService = emailService;
        this.modelBuilder = modelBuilder;
        this.properties = properties;
        this.clock = clock;
        this.transactionTemplate = new TransactionTemplate(transactionManager);
    }

    @Override
    public int dispatchDueInstant() {
        Instant threshold = Instant.now(clock).minus(Duration.ofMinutes(properties.getInstantWindowMinutes()));
        return dispatchFor(deliveryRepository.findSearchIdsPendingSince(threshold), AlertFrequency.INSTANT);
    }

    @Override
    public int dispatchDigest(AlertFrequency frequency) {
        return dispatchFor(deliveryRepository.findSearchIdsWithPending(), frequency);
    }

    /** O căutare cu probleme nu oprește celelalte alerte. */
    private int dispatchFor(List<Long> savedSearchIds, AlertFrequency frequency) {
        int sent = 0;
        for (Long savedSearchId : savedSearchIds) {
            try {
                AlertableSearch search = alertSource.findById(savedSearchId).orElse(null);
                if (search == null || search.frequency() != frequency) {
                    continue;
                }
                if (dispatch(search, deliveryRepository.findPending(savedSearchId))) {
                    sent++;
                }
            } catch (RuntimeException ex) {
                log.error("Alerta pentru căutarea {} nu a putut fi procesată", savedSearchId, ex);
            }
        }
        return sent;
    }

    @Override
    public boolean dispatch(AlertableSearch search, List<AlertDelivery> deliveries) {
        if (search.frequency() == AlertFrequency.OFF || deliveries.isEmpty()) {
            return false;
        }
        UserDto user = userService.getById(search.userId());
        if (!UserStatus.ACTIVE.name().equals(user.status())) {
            return false;
        }

        List<AlertDelivery> fresh = dropStale(search.id(), deliveries);
        Map<Long, ListingSummaryDto> active = listingSearchService
                .findActiveByIds(fresh.stream().map(AlertDelivery::listingId).toList()).stream()
                .collect(Collectors.toMap(ListingSummaryDto::id, listing -> listing));
        fresh = dropInactive(search.id(), fresh, active.keySet());
        if (fresh.isEmpty()) {
            return false;
        }

        List<ListingSummaryDto> ordered = fresh.stream().map(delivery -> active.get(delivery.listingId())).toList();
        int shownCount = Math.min(ordered.size(), properties.getMaxListingsPerEmail());
        Map<String, Object> model = new HashMap<>(
                modelBuilder.build(search, ordered.subList(0, shownCount), ordered.size() - shownCount));

        try {
            emailService.send(user.email(), modelBuilder.subject(search), TEMPLATE, model);
        } catch (RuntimeException ex) {
            // Potrivirile rămân în așteptare și se reîncearcă la următoarea rulare; anunțul nu e afectat (ALERT-11).
            log.error("Emailul de alertă pentru căutarea {} nu a putut fi trimis", search.id(), ex);
            return false;
        }

        List<Long> listingIds = fresh.stream().map(AlertDelivery::listingId).toList();
        Instant now = Instant.now(clock);
        transactionTemplate.executeWithoutResult(status -> {
            deliveryRepository.markSent(search.id(), listingIds, now);
            alertSource.markSent(search.id(), now);
        });
        return true;
    }

    /** Potrivirile rămase netrimise prea mult (de exemplu cât alerta a fost oprită) nu mai sunt „noutăți”. */
    private List<AlertDelivery> dropStale(Long savedSearchId, List<AlertDelivery> deliveries) {
        Instant oldest = Instant.now(clock).minus(Duration.ofDays(properties.getPendingMaxAgeDays()));
        List<Long> staleIds = deliveries.stream()
                .filter(delivery -> delivery.getCreatedAt().isBefore(oldest))
                .map(AlertDelivery::listingId)
                .toList();
        if (staleIds.isEmpty()) {
            return deliveries;
        }
        deliveryRepository.deleteByListingIds(savedSearchId, staleIds);
        return deliveries.stream().filter(delivery -> !staleIds.contains(delivery.listingId())).toList();
    }

    /** Un anunț închiriat, șters sau blocat între timp nu se mai trimite; rândul se șterge. */
    private List<AlertDelivery> dropInactive(Long savedSearchId, List<AlertDelivery> deliveries, Set<Long> activeIds) {
        List<Long> inactiveIds = deliveries.stream()
                .map(AlertDelivery::listingId)
                .filter(id -> !activeIds.contains(id))
                .toList();
        if (inactiveIds.isEmpty()) {
            return deliveries;
        }
        deliveryRepository.deleteByListingIds(savedSearchId, inactiveIds);
        return deliveries.stream().filter(delivery -> activeIds.contains(delivery.listingId())).toList();
    }
}
