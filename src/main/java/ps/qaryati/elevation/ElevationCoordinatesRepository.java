package ps.qaryati.elevation;

import java.util.Optional;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;
import ps.qaryati.geography.VillageGeography;

interface ElevationCoordinatesRepository extends Repository<VillageGeography, Long> {
    @Query("""
            select new ps.qaryati.elevation.Coordinates(g.latitude, g.longitude)
            from VillageGeography g where g.id = :id
            """)
    Optional<Coordinates> coordinates(@Param("id") long villageId);
}
