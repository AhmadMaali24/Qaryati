package ps.qaryati.community;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

interface CommunityEntryRepository extends JpaRepository<CommunityEntryEntity, Long> {
    List<CommunityEntryEntity> findByVillage_IdOrderByNameAscIdAsc(long villageId);
}
