package ro.rentalplatform.storage.privatefile;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Getter
@Setter
@ConfigurationProperties(prefix = "app.private-storage")
public class PrivateStorageProperties {

    private String root = "../private-uploads";
    private long maxSize = 10L * 1024 * 1024;
    private String encryptionKey = "";
}
