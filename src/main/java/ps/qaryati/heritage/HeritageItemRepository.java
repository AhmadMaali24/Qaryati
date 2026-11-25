package ps.qaryati.heritage;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

interface HeritageItemRepository extends JpaRepository<HeritageItemEntity, Long> {
    List<HeritageItemEntity> findByVillage_IdOrderByIdAsc(long villageId);
}
