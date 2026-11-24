package ps.qaryati.population;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PopulationRepository extends JpaRepository<PopulationEntry, Long> {

    List<PopulationEntry> findByVillage_IdOrderByReferenceYearAscSourceAscIdAsc(long villageId);

    Optional<PopulationEntry> findByIdAndVillage_Id(long id, long villageId);
}
