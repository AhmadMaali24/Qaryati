package ps.qaryati.population;

import java.util.NoSuchElementException;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ps.qaryati.village.VillageRepository;

@Service
public class PopulationService {

    private final VillageRepository villages;
    private final PopulationRepository entries;

    public PopulationService(VillageRepository villages, PopulationRepository entries) {
        this.villages = villages;
        this.entries = entries;
    }

    @Transactional(readOnly = true)
    public Optional<VillagePopulationHistory> history(long villageId) {
        if (!villages.existsById(villageId)) {
            return Optional.empty();
        }
        var records = entries.findByVillage_IdOrderByReferenceYearAscSourceAscIdAsc(villageId)
                .stream().map(PopulationEntry::toRecord).toList();
        return Optional.of(new VillagePopulationHistory(villageId, records));
    }

    @Transactional
    public long add(long villageId, PopulationRecord record) {
        var village = villages.findById(villageId)
                .orElseThrow(() -> new NoSuchElementException("Village not found."));
        return entries.saveAndFlush(new PopulationEntry(village, record)).getId();
    }

    @Transactional
    public void revisePopulation(long villageId, long entryId, int value) {
        var entry = entries.findByIdAndVillage_Id(entryId, villageId)
                .orElseThrow(() -> new NoSuchElementException("Population record not found for village."));
        entry.revisePopulation(value);
    }
}
