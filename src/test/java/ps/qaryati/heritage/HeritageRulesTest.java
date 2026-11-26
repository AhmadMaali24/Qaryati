package ps.qaryati.heritage;

import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static ps.qaryati.heritage.HeritageItem.Kind.*;

class HeritageRulesTest {
    @Test
    void normalizesDocumentedTextAndAllowsUnknownReferences() {
        var overview = new HistoryOverview("  Test history  ", "  Test register  ");
        assertEquals("Test history", overview.text());
        assertEquals("Test register", overview.source());
        assertNull(new HeritageItem(FOOD, "Test food", "Test description", null, "  ").source());
    }

    @Test
    void rejectsBlankOverviewAndItemText() {
        assertThrows(IllegalArgumentException.class, () -> new HistoryOverview(" ", null));
        assertThrows(IllegalArgumentException.class, () -> new HeritageItem(CRAFT, " ", "Weaving", null, null));
        assertThrows(IllegalArgumentException.class, () -> new HeritageItem(SPRING, "Spring", " ", null, null));
    }

    @Test
    void rejectsYearZeroAndYearOnNonEvent() {
        assertThrows(IllegalArgumentException.class,
                () -> new HeritageItem(HISTORICAL_EVENT, "Event", "Test", 0, null));
        assertThrows(IllegalArgumentException.class,
                () -> new HeritageItem(SPRING, "Spring", "Test", 1930, null));
    }

    @Test
    void timelineOrdersDatedEventsAndKeepsUndatedEventsLast() {
        var ancient = new HeritageItem(HISTORICAL_EVENT, "Early", "Test", -15, null);
        var modern = new HeritageItem(HISTORICAL_EVENT, "Later", "Test", 1950, null);
        var undated = new HeritageItem(HISTORICAL_EVENT, "Unknown date", "Test", null, null);
        var result = VillageHeritage.assemble(1, null, List.of(undated, modern, ancient));
        assertEquals(List.of(ancient, modern, undated), result.timeline());
    }
}
