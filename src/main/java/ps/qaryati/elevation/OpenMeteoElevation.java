package ps.qaryati.elevation;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpTimeoutException;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

final class OpenMeteoElevation implements ElevationProvider {
    private final HttpClient client;
    private final ObjectMapper mapper;
    private final URI endpoint;
    private final Duration timeout;

    OpenMeteoElevation(HttpClient client, ObjectMapper mapper, URI endpoint, Duration timeout) {
        this.client = client;
        this.mapper = mapper;
        this.endpoint = endpoint;
        this.timeout = timeout;
    }

    @Override
    public Reading lookup(Coordinates point) {
        URI uri = URI.create(endpoint + "?latitude=" + point.latitude().toPlainString()
                + "&longitude=" + point.longitude().toPlainString());
        var request = HttpRequest.newBuilder(uri).timeout(timeout).header("Accept", "application/json").GET().build();
        var pending = client.sendAsync(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        HttpResponse<String> response;
        try {
            response = pending.get(timeout.toMillis(), TimeUnit.MILLISECONDS);
        } catch (InterruptedException ex) {
            pending.cancel(true);
            Thread.currentThread().interrupt();
            throw new ElevationFailure(ElevationFailure.Kind.UNAVAILABLE, "Elevation lookup was interrupted.");
        } catch (TimeoutException ex) {
            pending.cancel(true);
            throw timeoutFailure();
        } catch (ExecutionException ex) {
            if (ex.getCause() instanceof HttpTimeoutException) {
                throw timeoutFailure();
            }
            throw new ElevationFailure(ElevationFailure.Kind.UNAVAILABLE, "Elevation provider cannot be reached.");
        }

        int status = response.statusCode();
        if (status == 429 || status == 503) {
            var delay = retryDelay(response.headers().firstValue("Retry-After").orElse(""));
            throw new ElevationFailure(ElevationFailure.Kind.UNAVAILABLE,
                    "Elevation provider is temporarily unavailable.", delay);
        }
        if (status != 200) {
            throw new ElevationFailure(ElevationFailure.Kind.INVALID_RESPONSE, "Elevation provider returned an error.");
        }
        try {
            var root = mapper.readTree(response.body());
            var values = root == null ? null : root.get("elevation");
            if (values != null && values.isArray() && values.size() == 1 && values.get(0).isNumber()) {
                double meters = values.get(0).asDouble();
                if (Double.isFinite(meters)) {
                    return new Reading(meters, "Open-Meteo; Copernicus DEM GLO-90");
                }
            }
        } catch (JacksonException ex) {
            // Treat malformed JSON and invalid shapes as the same upstream error.
        }
        throw new ElevationFailure(ElevationFailure.Kind.INVALID_RESPONSE, "Elevation provider returned invalid data.");
    }

    private static ElevationFailure timeoutFailure() {
        return new ElevationFailure(ElevationFailure.Kind.TIMEOUT, "Elevation provider timed out.");
    }

    private static Duration retryDelay(String value) {
        try {
            long seconds = Long.parseLong(value);
            if (seconds >= 0) {
                return Duration.ofSeconds(Math.min(seconds, Integer.MAX_VALUE));
            }
        } catch (NumberFormatException ignored) {
            try {
                var time = ZonedDateTime.parse(value, DateTimeFormatter.RFC_1123_DATE_TIME).toInstant();
                return Duration.ofSeconds(Math.max(1, Duration.between(Instant.now(), time).toSeconds() + 1));
            } catch (DateTimeParseException invalidDate) {
                // Use a conservative wait when the provider omits or malforms the header.
            }
        }
        return Duration.ofMinutes(1);
    }
}
