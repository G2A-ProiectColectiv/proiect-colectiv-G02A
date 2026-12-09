package ro.rentalplatform.verification.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Getter
@Setter
@ConfigurationProperties(prefix = "app.verification")
public class VerificationProperties {

    private int validityMonths = 12;
    private int expiryWarningDays = 30;
    private int documentRetentionDays = 30;
    private int maxSubmissionsPerWindow = 3;
    private int submissionWindowDays = 30;
    private double maxCoordinateMoveMeters = 100.0;
}
