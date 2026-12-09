package ro.rentalplatform.route.controller;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import ro.rentalplatform.location.exception.TooManyRequestsException;
import ro.rentalplatform.route.domain.TravelMode;
import ro.rentalplatform.route.dto.RouteDto;
import ro.rentalplatform.route.service.RouteIpRateLimiter;
import ro.rentalplatform.route.service.RouteService;

/** Expune traseele pe hartă către facilitățile din apropiere, cu limită de cereri pe IP (TRASEU-03, NF-25). */
@RestController
@RequestMapping("/api/listings")
public class RouteController {

    private final RouteService routeService;
    private final RouteIpRateLimiter routeIpRateLimiter;

    public RouteController(RouteService routeService, RouteIpRateLimiter routeIpRateLimiter) {
        this.routeService = routeService;
        this.routeIpRateLimiter = routeIpRateLimiter;
    }

    @GetMapping("/{id}/routes")
    public RouteDto getRoute(
            @PathVariable Long id,
            @RequestParam Long placeId,
            @RequestParam(defaultValue = "FOOT") TravelMode mode,
            HttpServletRequest request
    ) {
        String clientIp = extractClientIp(request);
        if (!routeIpRateLimiter.tryAcquire(clientIp)) {
            throw new TooManyRequestsException(
                    "Prea multe cereri de calcul al traseului. Încearcă din nou într-un minut."
            );
        }
        return routeService.getRoute(id, placeId, mode);
    }

    private String extractClientIp(HttpServletRequest request) {
        String forwarded = request.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.isBlank()) {
            int comma = forwarded.indexOf(',');
            return (comma >= 0 ? forwarded.substring(0, comma) : forwarded).trim();
        }
        return request.getRemoteAddr();
    }
}
