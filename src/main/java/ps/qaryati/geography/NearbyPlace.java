package ps.qaryati.geography;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import java.util.Objects;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Embeddable
public record NearbyPlace(
        @Column(name = "place_name", nullable = false, length = 200) String name,
        @Enumerated(EnumType.STRING)
        @JdbcTypeCode(SqlTypes.VARCHAR)
        @Column(name = "place_kind", nullable = false, length = 20) Kind kind) {

    public enum Kind { VILLAGE, CITY }

    public NearbyPlace {
        if (name == null || name.isBlank() || name.strip().length() > 200) {
            throw new IllegalArgumentException("Place name must contain 1 to 200 characters.");
        }
        name = name.strip();
        Objects.requireNonNull(kind, "Place kind is required.");
    }
}
