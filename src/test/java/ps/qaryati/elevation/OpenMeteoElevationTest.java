package ps.qaryati.elevation;

import static org.junit.jupiter.api.Assertions.*;
import com.sun.net.httpserver.HttpServer;
import java.math.BigDecimal;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.http.HttpClient;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;

class OpenMeteoElevationTest {
    private HttpServer server;
    private URI endpoint;
    private final Coordinates point = new Coordinates(new BigDecimal("32.125"), new BigDecimal("35.25"));
    private final AtomicReference<String> query = new AtomicReference<>();

    @BeforeEach
    void startLocalProvider() throws Exception {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        endpoint = URI.create("http://127.0.0.1:" + server.getAddress().getPort() + "/v1/elevation");
        server.start();
    }

    @AfterEach
    void stopLocalProvider() {
        server.stop(0);
    }

    private void reply(int status, String body, String retryAfter) {
        server.createContext("/v1/elevation", exchange -> {
            query.set(exchange.getRequestURI().getRawQuery());
            byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
            if (retryAfter != null) exchange.getResponseHeaders().set("Retry-After", retryAfter);
            exchange.sendResponseHeaders(status, bytes.length);
            try (var output = exchange.getResponseBody()) {
                output.write(bytes);
            }
        });
    }

    private OpenMeteoElevation adapter(Duration timeout) {
        return new OpenMeteoElevation(HttpClient.newHttpClient(), JsonMapper.builder().build(), endpoint, timeout);
    }

    @Test
    void sendsCoordinatesAndReadsAnElevationBelowSeaLevel() {
        reply(200, "{\"elevation\":[-250.5]}", null);
        var reading = adapter(Duration.ofSeconds(5)).lookup(point);
        assertEquals(-250.5, reading.meters());
        assertEquals("latitude=32.125&longitude=35.25", query.get());
        assertTrue(reading.source().contains("Copernicus"));
    }

    @Test
    void rejectsAnEmptyArrayInsteadOfReturningZero() {
        reply(200, "{\"elevation\":[]}", null);
        assertEquals(ElevationFailure.Kind.INVALID_RESPONSE,
                assertThrows(ElevationFailure.class, () -> adapter(Duration.ofSeconds(5)).lookup(point)).kind);
    }

    @Test
    void propagatesRateLimitDelay() {
        reply(429, "{}", "75");
        var error = assertThrows(ElevationFailure.class, () -> adapter(Duration.ofSeconds(5)).lookup(point));
        assertEquals(ElevationFailure.Kind.UNAVAILABLE, error.kind);
        assertEquals(Duration.ofSeconds(75), error.retryAfter);
    }

    @Test
    void timesOutWithoutWaitingForAnUnresponsiveProvider() {
        server.createContext("/v1/elevation", exchange -> { /* no reply */ });
        assertEquals(ElevationFailure.Kind.TIMEOUT,
                assertThrows(ElevationFailure.class, () -> adapter(Duration.ofMillis(200)).lookup(point)).kind);
    }
}
