package ps.qaryati.village;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VillageAliasRepository extends JpaRepository<VillageAliasEntity, Long> {

    List<VillageAliasEntity> findByVillage_IdOrderByIdAsc(Long villageId);
}