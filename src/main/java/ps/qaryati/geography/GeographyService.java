package ps.qaryati.geography;

import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class GeographyService {
    private final GeographyRepository geography;

    public GeographyService(GeographyRepository geography) {
        this.geography = geography;
    }

    @Transactional(readOnly = true)
    public Optional<GeographyDetails> findByVillageId(long villageId) {
        return geography.findById(villageId).map(row -> {
            var affiliation = row.getVillage().getAdministrativeAffiliation();
            return new GeographyDetails(villageId, row.getLatitude(), row.getLongitude(),
                    row.getDescription(), affiliation == null ? null : affiliation.governorate(),
                    row.getNearbyPlaces());
        });
    }
}
