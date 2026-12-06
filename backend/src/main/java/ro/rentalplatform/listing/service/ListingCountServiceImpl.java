package ro.rentalplatform.listing.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ro.rentalplatform.listing.repository.ListingRepository;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

@Service
public class ListingCountServiceImpl implements ListingCountService {

    private final ListingRepository listingRepository;

    public ListingCountServiceImpl(ListingRepository listingRepository) {
        this.listingRepository = listingRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public Map<Long, Long> countByLandlordIds(Collection<Long> landlordIds) {
        if (landlordIds == null || landlordIds.isEmpty()) {
            return Map.of();
        }
        Map<Long, Long> counts = new HashMap<>();
        for (Object[] row : listingRepository.countGroupedByLandlordIds(landlordIds)) {
            counts.put(((Number) row[0]).longValue(), ((Number) row[1]).longValue());
        }
        return counts;
    }
}
