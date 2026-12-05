package ro.rentalplatform.alert.unsubscribe;

import org.springframework.stereotype.Service;
import ro.rentalplatform.common.exception.NotFoundException;
import ro.rentalplatform.savedsearch.service.AlertableSearch;
import ro.rentalplatform.savedsearch.service.SavedSearchAlertSource;

@Service
public class AlertUnsubscribeServiceImpl implements AlertUnsubscribeService {

    private final UnsubscribeTokenService tokenService;
    private final SavedSearchAlertSource alertSource;

    public AlertUnsubscribeServiceImpl(UnsubscribeTokenService tokenService, SavedSearchAlertSource alertSource) {
        this.tokenService = tokenService;
        this.alertSource = alertSource;
    }

    @Override
    public String preview(String token) {
        return find(token).name();
    }

    @Override
    public void unsubscribe(String token) {
        alertSource.turnOff(find(token).id());
    }

    private AlertableSearch find(String token) {
        UnsubscribeTokenService.UnsubscribeClaims claims = tokenService.parse(token);
        return alertSource.findById(claims.savedSearchId())
                .filter(search -> search.userId().equals(claims.userId()))
                .orElseThrow(() -> new NotFoundException("Căutarea nu mai există."));
    }
}
