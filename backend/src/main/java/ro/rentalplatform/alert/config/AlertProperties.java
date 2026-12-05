package ro.rentalplatform.alert.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Getter
@Setter
@ConfigurationProperties(prefix = "app.alerts")
public class AlertProperties {

    /** Cât se așteaptă de la prima potrivire înainte să plece alerta „imediat”, ca anunțurile apropiate să se grupeze (ALERT-06). */
    private int instantWindowMinutes = 15;

    /** Câte anunțuri intră într-un email; restul apar ca „și încă N” (ALERT-08). */
    private int maxListingsPerEmail = 10;

    /** Potrivirile mai vechi de atât, rămase netrimise (de exemplu cât alerta a fost oprită), se aruncă. */
    private int pendingMaxAgeDays = 14;

    /** Cât timp rămâne valid un link de dezabonare. */
    private int unsubscribeTokenTtlDays = 365;

    /** Secretul cu care se semnează linkurile de dezabonare ({@code UNSUBSCRIBE_SECRET}). */
    private String unsubscribeSecret;
}
