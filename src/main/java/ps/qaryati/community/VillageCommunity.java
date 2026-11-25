package ps.qaryati.community;

import java.util.ArrayList;
import java.util.List;

public record VillageCommunity(long villageId, List<CommunityEntry> agriculture,
                               List<CommunityEntry> localEconomy, List<CommunityEntry> facilities) {
    public VillageCommunity {
        agriculture = List.copyOf(agriculture);
        localEconomy = List.copyOf(localEconomy);
        facilities = List.copyOf(facilities);
    }

    static VillageCommunity fromEntries(long villageId, List<CommunityEntry> entries) {
        var agriculture = new ArrayList<CommunityEntry>();
        var economy = new ArrayList<CommunityEntry>();
        var facilities = new ArrayList<CommunityEntry>();
        for (var entry : entries) {
            switch (entry.type().section) {
                case AGRICULTURE -> agriculture.add(entry);
                case ECONOMY -> economy.add(entry);
                case FACILITIES -> facilities.add(entry);
            }
        }
        return new VillageCommunity(villageId, agriculture, economy, facilities);
    }
}
