package ro.rentalplatform.rentalrequest.service;

import java.util.Collection;
import java.util.Map;

/** Numără cererile grupate pe chiriaș (PADM-03). */
public interface RentalRequestCountService {

    Map<Long, Long> countByTenantIds(Collection<Long> tenantIds);
}
