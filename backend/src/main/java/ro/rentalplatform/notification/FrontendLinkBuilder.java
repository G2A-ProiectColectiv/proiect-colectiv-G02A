package ro.rentalplatform.notification;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;

/** Linkurile către frontend din emailuri, pornind de la {@code app.frontend-url}. */
@Component
public class FrontendLinkBuilder {

    private final String frontendUrl;

    public FrontendLinkBuilder(@Value("${app.frontend-url:http://localhost:3000}") String frontendUrl) {
        this.frontendUrl = frontendUrl.endsWith("/") ? frontendUrl.substring(0, frontendUrl.length() - 1) : frontendUrl;
    }

    public String link(String path) {
        return frontendUrl + path;
    }

    /** Un link cu un parametru; valoarea este codificată pentru URL. */
    public String link(String path, String param, String value) {
        return UriComponentsBuilder.fromUriString(frontendUrl + path)
                .queryParam(param, value)
                .build()
                .encode()
                .toUriString();
    }
}
