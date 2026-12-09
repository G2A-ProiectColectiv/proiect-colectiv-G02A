package ro.rentalplatform.zone.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ro.rentalplatform.zone.dto.NearbyPlacesDto;
import ro.rentalplatform.zone.service.NearbyPlacesService;

/** Expune facilitățile calculate din apropierea unui anunț activ (ZONA-01, ZONA-07). */
@RestController
@RequestMapping("/api/listings")
public class NearbyPlacesController {

    private final NearbyPlacesService nearbyPlacesService;

    public NearbyPlacesController(NearbyPlacesService nearbyPlacesService) {
        this.nearbyPlacesService = nearbyPlacesService;
    }

    @GetMapping("/{id}/nearby")
    public NearbyPlacesDto getNearby(@PathVariable Long id) {
        return nearbyPlacesService.getNearbyPlaces(id);
    }
}
