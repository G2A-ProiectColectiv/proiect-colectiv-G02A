package ro.rentalplatform.notification.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Getter
@Setter
@ConfigurationProperties(prefix = "app.notifications")
public class NotificationProperties {

    private int mailRetryMax = 3;
    private long mailBackoffMs = 1000L;
}
