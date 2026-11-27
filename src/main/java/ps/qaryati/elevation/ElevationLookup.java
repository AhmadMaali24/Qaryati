package ps.qaryati.elevation;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.LinkedHashMap;

// One application instance shares a bounded cache and a provider-wide request budget.
final class ElevationLookup {
    private record Cached(ElevationProvider.Reading reading, Instant expiresAt) {}
    private final LinkedHashMap<Coordinates, Cached> cache = new LinkedHashMap<>(16, 0.75f, true);
    private final ElevationProvider provider;
    private final Clock clock;
    private Instant nextCall = Instant.MIN;

    ElevationLookup(ElevationProvider provider, Clock clock) {
        this.provider = provider;
        this.clock = clock;
    }

    ElevationProvider.Reading get(Coordinates point) {
        synchronized (this) {
            Instant now = clock.instant();
            Cached hit = cache.get(point);
            if (hit != null && now.isBefore(hit.expiresAt())) {
                return hit.reading();
            }
            if (now.isBefore(nextCall)) {
                throw new ElevationFailure(ElevationFailure.Kind.UNAVAILABLE,
                        "Elevation lookup is temporarily rate limited.", Duration.between(now, nextCall));
            }
            nextCall = now.plusSeconds(10);
        }

        ElevationProvider.Reading reading;
        try {
            reading = provider.lookup(point);
        } catch (ElevationFailure failure) {
            synchronized (this) {
                Instant until = clock.instant().plus(failure.retryAfter);
                if (until.isAfter(nextCall)) {
                    nextCall = until;
                }
            }
            throw failure;
        }

        synchronized (this) {
            cache.put(point, new Cached(reading, clock.instant().plus(Duration.ofDays(1))));
            if (cache.size() > 1024) {
                cache.pollFirstEntry();
            }
        }
        return reading;
    }
}
