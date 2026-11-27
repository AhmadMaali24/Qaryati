package ps.qaryati.elevation;

import java.time.Duration;

class ElevationFailure extends RuntimeException {
    enum Kind { UNAVAILABLE, TIMEOUT, INVALID_RESPONSE }
    final Kind kind;
    final Duration retryAfter;

    ElevationFailure(Kind kind, String message) {
        this(kind, message, Duration.ZERO);
    }

    ElevationFailure(Kind kind, String message, Duration retryAfter) {
        super(message);
        this.kind = kind;
        this.retryAfter = retryAfter;
    }
}
