package ro.rentalplatform.rentalrequest.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ro.rentalplatform.rentalrequest.repository.RentalRequestRepository;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

@Service
public class RentalRequestCountServiceImpl implements RentalRequestCountService {

    private final RentalRequestRepository requestRepository;

    public RentalRequestCountServiceImpl(RentalRequestRepository requestRepository) {
        this.requestRepository = requestRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public Map<Long, Long> countByTenantIds(Collection<Long> tenantIds) {
        if (tenantIds == null || tenantIds.isEmpty()) {
            return Map.of();
        }
        Map<Long, Long> counts = new HashMap<>();
        for (Object[] row : requestRepository.countGroupedByTenantIds(tenantIds)) {
            counts.put(((Number) row[0]).longValue(), ((Number) row[1]).longValue());
        }
        return counts;
    }
}
