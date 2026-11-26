package ps.qaryati.geography;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import ps.qaryati.village.VillageEntity;

@Entity
@Table(name = "village_geography")
public class VillageGeography {

    @Id
    @Column(name = "village_id")
    private Long id;

    @MapsId
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "village_id")
    private VillageEntity village;

    @Column(nullable = false, precision = 9, scale = 6)
    private BigDecimal latitude;

    @Column(nullable = false, precision = 9, scale = 6)
    private BigDecimal longitude;

    @Column(name = "location_description", nullable = false, length = 1000)
    private String description;

    @ElementCollection
    @CollectionTable(name = "village_nearby_places", joinColumns = @JoinColumn(name = "village_id"))
    @OrderColumn(name = "place_index")
    private List<NearbyPlace> nearbyPlaces = new ArrayList<>();

    protected VillageGeography() {
    }

    public VillageGeography(VillageEntity village, BigDecimal latitude, BigDecimal longitude,
                            String description, List<NearbyPlace> nearbyPlaces) {
        this.village = Objects.requireNonNull(village, "Village is required.");
        this.latitude = coordinate(latitude, 90, "Latitude");
        this.longitude = coordinate(longitude, 180, "Longitude");
        if (description == null || description.isBlank() || description.strip().length() > 1000) {
            throw new IllegalArgumentException("Location description must contain 1 to 1000 characters.");
        }
        this.description = description.strip();
        this.nearbyPlaces.addAll(List.copyOf(nearbyPlaces));
    }

    private static BigDecimal coordinate(BigDecimal value, int limit, String label) {
        if (value == null || value.abs().compareTo(BigDecimal.valueOf(limit)) > 0) {
            throw new IllegalArgumentException(label + " must be between -" + limit + " and " + limit + ".");
        }
        if (value.stripTrailingZeros().scale() > 6) {
            throw new IllegalArgumentException(label + " supports up to six decimal places.");
        }
        return value;
    }

    public VillageEntity getVillage() { return village; }
    public BigDecimal getLatitude() { return latitude; }
    public BigDecimal getLongitude() { return longitude; }
    public String getDescription() { return description; }
    public List<NearbyPlace> getNearbyPlaces() { return List.copyOf(nearbyPlaces); }
}
