package ro.rentalplatform.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;

/** Pornește {@code @Async} (de exemplu potrivirea alertelor, care nu trebuie să blocheze publicarea). */
@Configuration
@EnableAsync
public class AsyncConfig {
}
