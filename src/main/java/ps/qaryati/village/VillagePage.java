package ps.qaryati.village;

import java.util.List;

public record VillagePage(
        List<Item> items,
        int page,
        int size,
        long totalItems,
        int totalPages) {

    public record Item(long id, String currentName, String englishName) {
    }
}