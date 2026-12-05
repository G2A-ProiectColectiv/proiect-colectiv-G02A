package ro.rentalplatform.alert.service;

import ro.rentalplatform.alert.domain.AlertDelivery;
import ro.rentalplatform.savedsearch.domain.AlertFrequency;
import ro.rentalplatform.savedsearch.service.AlertableSearch;

import java.util.List;

public interface AlertDispatchService {

    /**
     * Compune și trimite un singur email cu potrivirile date (ALERT-08). Anunțurile care între timp nu mai sunt
     * active se omit. Dacă trimiterea eșuează, potrivirile rămân în așteptare și eroarea se scrie în log.
     *
     * @return {@code true} dacă a plecat un email
     */
    boolean dispatch(AlertableSearch search, List<AlertDelivery> deliveries);

    /** Trimite alertele „imediat” al căror cel mai vechi rând în așteptare a depășit fereastra de grupare (ALERT-06). */
    int dispatchDueInstant();

    /** Rezumatul zilnic sau săptămânal: o căutare fără potriviri noi nu primește email (ALERT-07). */
    int dispatchDigest(AlertFrequency frequency);
}
