package ro.rentalplatform.listing.service;

import ro.rentalplatform.listing.dto.ListingSummaryDto;

import java.util.List;

/** Punct de extindere pentru îmbogățirea în lot a anunțurilor din căutarea publică (OCP, etapa 2.6). */
public interface ListingSummaryEnricher {

    List<ListingSummaryDto> enrich(List<ListingSummaryDto> items);
}
