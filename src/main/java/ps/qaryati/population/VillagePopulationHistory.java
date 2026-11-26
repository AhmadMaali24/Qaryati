package ps.qaryati.population;

import java.util.Comparator;
import java.util.List;

public record VillagePopulationHistory(long villageId, List<PopulationRecord> records) {

    public VillagePopulationHistory {
        if (villageId <= 0) {
            throw new IllegalArgumentException("Village ID must be positive.");
        }

        records = records.stream()
                .sorted(Comparator.comparingInt(PopulationRecord::referenceYear))
                .toList();
    }
}