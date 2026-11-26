package ps.qaryati.heritage;

import java.util.NoSuchElementException;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ps.qaryati.village.VillageEntity;
import ps.qaryati.village.VillageRepository;

@Service
public class HeritageService {
    private final VillageRepository villages;
    private final HistoryOverviewRepository overviews;
    private final HeritageItemRepository items;

    public HeritageService(VillageRepository villages, HistoryOverviewRepository overviews,
                           HeritageItemRepository items) {
        this.villages = villages;
        this.overviews = overviews;
        this.items = items;
    }

    @Transactional(readOnly = true)
    public Optional<VillageHeritage> findByVillageId(long villageId) {
        if (!villages.existsById(villageId)) {
            return Optional.empty();
        }
        var overview = overviews.findById(villageId).map(HistoryOverviewEntity::toDomain);
        var entries = items.findByVillage_IdOrderByIdAsc(villageId)
                .stream().map(HeritageItemEntity::toDomain).toList();
        return Optional.of(VillageHeritage.assemble(villageId, overview.orElse(null), entries));
    }

    @Transactional
    public void addOverview(long villageId, HistoryOverview overview) {
        VillageEntity village = requireVillage(villageId);
        if (overviews.existsById(villageId)) {
            throw new IllegalStateException("This village already has a historical overview.");
        }
        overviews.saveAndFlush(new HistoryOverviewEntity(village, overview));
    }

    @Transactional
    public void addItem(long villageId, HeritageItem item) {
        items.saveAndFlush(new HeritageItemEntity(requireVillage(villageId), item));
    }

    private VillageEntity requireVillage(long id) {
        return villages.findById(id).orElseThrow(() -> new NoSuchElementException("Village not found."));
    }
}
