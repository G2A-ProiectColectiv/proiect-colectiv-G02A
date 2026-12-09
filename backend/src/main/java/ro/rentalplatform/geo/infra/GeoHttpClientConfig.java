package ro.rentalplatform.geo.infra;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.RestClient;
import ro.rentalplatform.geo.config.GeoProperties;

import java.net.http.HttpClient;
import java.time.Duration;

/** Clienți HTTP izolați pentru Overpass și OpenRouteService, cu timeout-uri configurate (GEOD-03, NF-21). */
@Configuration
@EnableConfigurationProperties(GeoProperties.class)
public class GeoHttpClientConfig {

    private static final String USER_AGENT = "rental-platform/1.0";

    @Bean(name = "overpassRestClient")
    public RestClient overpassRestClient(GeoProperties properties) {
        GeoProperties.OverpassProperties overpass = properties.getOverpass();
        return buildClient(overpass.getBaseUrl(), overpass.getConnectTimeout(), overpass.getReadTimeout());
    }

    @Bean(name = "orsRestClient")
    public RestClient orsRestClient(GeoProperties properties) {
        GeoProperties.OrsProperties ors = properties.getOrs();
        return buildClient(ors.getBaseUrl(), ors.getConnectTimeout(), ors.getReadTimeout());
    }

    private RestClient buildClient(String baseUrl, Duration connectTimeout, Duration readTimeout) {
        HttpClient httpClient = HttpClient.newBuilder()
                .version(HttpClient.Version.HTTP_1_1)
                .connectTimeout(connectTimeout)
                .build();
        JdkClientHttpRequestFactory requestFactory = new JdkClientHttpRequestFactory(httpClient);
        requestFactory.setReadTimeout(readTimeout);
        return RestClient.builder()
                .baseUrl(baseUrl)
                .requestFactory(requestFactory)
                .defaultHeader(HttpHeaders.USER_AGENT, USER_AGENT)
                .build();
    }
}
