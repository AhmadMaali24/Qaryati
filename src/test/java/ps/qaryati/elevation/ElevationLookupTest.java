package ps.qaryati.elevation;

import static org.junit.jupiter.api.Assertions.*;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;

class ElevationLookupTest {
    private final Coordinates point = new Coordinates(new BigDecimal("32.125"), new BigDecimal("35.25"));
    private final MutableClock clock = new MutableClock();

    @Test
    void cachesEquivalentCoordinatesUntilExpiry() {
        var calls = new AtomicInteger();
        var lookup = new ElevationLookup(p -> new ElevationProvider.Reading(calls.incrementAndGet(), "stub"), clock);
        assertEquals(1.0, lookup.get(point).meters());
        var same = new Coordinates(new BigDecimal("32.125000"), new BigDecimal("35.250000"));
        assertEquals(1.0, lookup.get(same).meters());
        clock.now = clock.now.plus(Duration.ofDays(1));
        assertEquals(2.0, lookup.get(point).meters());
    }

    @Test
    void observesProviderCooldownAndRetriesOnlyOnALaterRequest() {
        var calls = new AtomicInteger();
        var lookup = new ElevationLookup(p -> {
            if (calls.incrementAndGet() == 1) {
                throw new ElevationFailure(ElevationFailure.Kind.UNAVAILABLE, "busy", Duration.ofSeconds(60));
            }
            return new ElevationProvider.Reading(621, "stub");
        }, clock);
        assertThrows(ElevationFailure.class, () -> lookup.get(point));
        clock.now = clock.now.plusSeconds(12);
        assertEquals(Duration.ofSeconds(48),
                assertThrows(ElevationFailure.class, () -> lookup.get(point)).retryAfter);
        assertEquals(1, calls.get());
        clock.now = clock.now.plusSeconds(48);
        assertEquals(621.0, lookup.get(point).meters());
    }

    private static class MutableClock extends Clock {
        Instant now = Instant.parse("2025-01-01T00:00:00Z");
        public ZoneId getZone() { return ZoneOffset.UTC; }
        public Clock withZone(ZoneId zone) { return Clock.fixed(now, zone); }
        public Instant instant() { return now; }
    }
}
