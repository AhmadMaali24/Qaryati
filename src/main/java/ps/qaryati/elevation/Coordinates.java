package ps.qaryati.elevation;

import java.math.BigDecimal;

public record Coordinates(BigDecimal latitude, BigDecimal longitude) {
    public Coordinates {
        latitude = latitude.stripTrailingZeros();
        longitude = longitude.stripTrailingZeros();
    }
}
