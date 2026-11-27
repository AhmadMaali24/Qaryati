package ps.qaryati.elevation;

import java.net.URI;
import java.net.http.HttpClient;
import java.time.Clock;
import java.time.Duration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import tools.jackson.databind.ObjectMapper;

@Configuration
class ElevationConfig {
    @Bean
    ElevationProvider elevationProvider(ObjectMapper mapper) {
        var client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(2)).build();
        return new OpenMeteoElevation(client, mapper, URI.create("https://api.open-meteo.com/v1/elevation"),
                Duration.ofSeconds(3));
    }

    @Bean
    ElevationLookup elevationLookup(ElevationProvider provider) {
        return new ElevationLookup(provider, Clock.systemUTC());
    }
}
