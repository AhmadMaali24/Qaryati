package ps.qaryati.geography;

import java.math.BigDecimal;
import java.util.List;

public record GeographyDetails(long villageId, BigDecimal latitude, BigDecimal longitude,
                               String locationDescription, String governorate,
                               List<NearbyPlace> nearbyPlaces) {
}
