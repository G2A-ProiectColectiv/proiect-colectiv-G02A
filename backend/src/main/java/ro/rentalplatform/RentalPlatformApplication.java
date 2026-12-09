package ro.rentalplatform;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import ro.rentalplatform.alert.config.AlertProperties;
import ro.rentalplatform.location.config.LocationProperties;
import ro.rentalplatform.notification.config.NotificationProperties;
import ro.rentalplatform.security.JwtProperties;
import ro.rentalplatform.storage.StorageProperties;
import ro.rentalplatform.storage.privatefile.PrivateStorageProperties;
import ro.rentalplatform.verification.config.VerificationProperties;

@SpringBootApplication
@EnableConfigurationProperties({JwtProperties.class, StorageProperties.class, PrivateStorageProperties.class,
        LocationProperties.class, AlertProperties.class, NotificationProperties.class, VerificationProperties.class})
public class RentalPlatformApplication {

    public static void main(String[] args) {
        SpringApplication.run(RentalPlatformApplication.class, args);
    }

}
