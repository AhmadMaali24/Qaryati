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

    private final PopulationAudit audit;

    public PopulationService(VillageRepository villages, PopulationRepository entries,
                             PopulationAudit audit) {
        this.villages = villages;
        this.entries = entries;
        this.audit = audit;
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
        var saved = entries.saveAndFlush(new PopulationEntry(village, record));
        audit.append(saved, null, record.population());
        return saved.getId();
    }

    @Transactional
    public void revisePopulation(long villageId, long entryId, int value) {
        var entry = entries.findByIdAndVillage_Id(entryId, villageId)
                .orElseThrow(() -> new NoSuchElementException("Population record not found for village."));
        int previous = entry.toRecord().population();
        entry.revisePopulation(value);
        if (previous != value) {
            audit.append(entry, previous, value);
        }
    }
}
