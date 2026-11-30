package ps.qaryati.elevation;

import java.util.Optional;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;
import ps.qaryati.geography.VillageGeography;

interface ElevationCoordinatesRepository extends Repository<VillageGeography, Long> {

    @Query(value = """
            SELECT latitude, longitude
            FROM village_geography
            WHERE village_id = :id
            """, nativeQuery = true)
    Optional<Coordinates> coordinates(@Param("id") long villageId);
}