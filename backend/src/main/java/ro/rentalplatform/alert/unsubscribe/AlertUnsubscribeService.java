package ro.rentalplatform.alert.unsubscribe;

public interface AlertUnsubscribeService {

    /** Numele căutării pentru care se oprește alerta; nu schimbă nimic. Căutare ștearsă → 404. */
    String preview(String token);

    /** Pune frecvența căutării la OFF, fără autentificare (ALERT-09). Idempotent. */
    void unsubscribe(String token);
}
