package ps.qaryati.heritage;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public record VillageHeritage(long villageId, HistoryOverview overview, List<HeritageItem> timeline,
                             List<HeritageItem> landmarks, List<HeritageItem> traditions) {
    public VillageHeritage {
        timeline = List.copyOf(timeline);
        landmarks = List.copyOf(landmarks);
        traditions = List.copyOf(traditions);
    }

    static VillageHeritage assemble(long villageId, HistoryOverview overview, List<HeritageItem> items) {
        var timeline = new ArrayList<HeritageItem>();
        var landmarks = new ArrayList<HeritageItem>();
        var traditions = new ArrayList<HeritageItem>();
        for (var item : items) {
            switch (item.kind().section) {
                case TIMELINE -> timeline.add(item);
                case LANDMARKS -> landmarks.add(item);
                case TRADITIONS -> traditions.add(item);
            }
        }
        timeline.sort(Comparator.comparing(HeritageItem::year, Comparator.nullsLast(Integer::compareTo)));
        return new VillageHeritage(villageId, overview, timeline, landmarks, traditions);
    }
}
