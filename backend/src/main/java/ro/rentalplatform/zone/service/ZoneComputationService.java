package ro.rentalplatform.zone.service;

/** Calculează și persistă facilitățile din apropierea unui anunț activ (ZONA-03, ZONA-05). */
public interface ZoneComputationService {

    void compute(Long listingId);
}
