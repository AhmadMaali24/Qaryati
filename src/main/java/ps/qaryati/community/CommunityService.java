package ps.qaryati.community;

import java.util.NoSuchElementException;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ps.qaryati.village.VillageRepository;

@Service
public class CommunityService {
    private final VillageRepository villages;
    private final CommunityEntryRepository entries;

    public CommunityService(VillageRepository villages, CommunityEntryRepository entries) {
        this.villages = villages;
        this.entries = entries;
    }

    @Transactional
    public void addEntry(long villageId, CommunityEntry entry) {
        var village = villages.findById(villageId)
                .orElseThrow(() -> new NoSuchElementException("Village not found."));
        entries.saveAndFlush(new CommunityEntryEntity(village, entry));
    }

    @Transactional(readOnly = true)
    public Optional<VillageCommunity> findByVillageId(long villageId) {
        if (!villages.existsById(villageId)) {
            return Optional.empty();
        }
        var rows = entries.findByVillage_IdOrderByNameAscIdAsc(villageId);
        return Optional.of(VillageCommunity.fromEntries(villageId,
                rows.stream().map(CommunityEntryEntity::toEntry).toList()));
    }
}
