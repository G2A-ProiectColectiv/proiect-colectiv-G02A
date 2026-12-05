package ro.rentalplatform.alert.unsubscribe;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** Linkul „Dezabonează-mă” din email; public, fără autentificare (ALERT-09). */
@RestController
@RequestMapping("/api/alerts/unsubscribe")
public class UnsubscribeController {

    private final AlertUnsubscribeService unsubscribeService;

    public UnsubscribeController(AlertUnsubscribeService unsubscribeService) {
        this.unsubscribeService = unsubscribeService;
    }

    /** Doar arată pentru ce căutare se oprește alerta, ca pagina de dezabonare să ceară o confirmare. */
    @GetMapping
    public ResponseEntity<UnsubscribePreviewDto> preview(@RequestParam(required = false) String token) {
        return ResponseEntity.ok(new UnsubscribePreviewDto(unsubscribeService.preview(token)));
    }

    @PostMapping
    public ResponseEntity<Void> unsubscribe(@RequestParam(required = false) String token) {
        unsubscribeService.unsubscribe(token);
        return ResponseEntity.noContent().build();
    }
}
