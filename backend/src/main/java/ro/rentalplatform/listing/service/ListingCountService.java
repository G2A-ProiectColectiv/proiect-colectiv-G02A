package ro.rentalplatform.listing.service;

import java.util.Collection;
import java.util.Map;

/** Numără anunțurile grupate pe proprietar (PADM-03). */
public interface ListingCountService {

    Map<Long, Long> countByLandlordIds(Collection<Long> landlordIds);
}
