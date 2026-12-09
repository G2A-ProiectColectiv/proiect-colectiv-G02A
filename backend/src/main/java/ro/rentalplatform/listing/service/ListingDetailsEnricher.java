package ro.rentalplatform.listing.service;

import ro.rentalplatform.listing.dto.ListingDetailsDto;

/** Punct de extindere pentru îmbogățirea detaliilor publice ale unui anunț (OCP, etapa 2.6). */
public interface ListingDetailsEnricher {

    ListingDetailsDto enrich(ListingDetailsDto details);
}
