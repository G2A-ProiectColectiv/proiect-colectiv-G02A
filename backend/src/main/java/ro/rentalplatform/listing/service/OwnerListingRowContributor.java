package ro.rentalplatform.listing.service;

import ro.rentalplatform.listing.dto.ListingSummaryDto;

import java.util.List;

/** Punct de extindere pentru îmbogățirea rândurilor din „Anunțurile mele” în lot (OCP, etapa 2.6). */
public interface OwnerListingRowContributor {

    List<ListingSummaryDto> contribute(Long ownerId, List<ListingSummaryDto> items);
}
