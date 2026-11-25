package ps.qaryati.community;

import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static ps.qaryati.community.CommunityEntry.Type.*;

class CommunityRulesTest {
    @Test
    void trimsNamesAndSourcesAndAcceptsMissingDetails() {
        var entry = new CommunityEntry(CROP, "  زيتون  ", "   ", "  Test register  ");
        assertEquals("زيتون", entry.name());
        assertNull(entry.description());
        assertEquals("Test register", entry.source());
    }

    @Test
    void requiresATypeAndAUsableName() {
        assertThrows(IllegalArgumentException.class, () -> new CommunityEntry(null, "School", null, null));
        assertThrows(IllegalArgumentException.class, () -> new CommunityEntry(SCHOOL, "  ", null, null));
        assertThrows(IllegalArgumentException.class,
                () -> new CommunityEntry(SCHOOL, "a".repeat(201), null, null));
    }

    @Test
    void separatesProduceEconomicActivitiesAndPublicFacilities() {
        var oil = new CommunityEntry(AGRICULTURAL_PRODUCT, "Olive oil", null, null);
        var weaving = new CommunityEntry(CRAFT, "Weaving workshop", null, null);
        var press = new CommunityEntry(INDUSTRY, "Local press", null, null);
        var clinic = new CommunityEntry(CLINIC, "Clinic", null, null);
        var details = VillageCommunity.fromEntries(7, List.of(oil, clinic, weaving, press));
        assertEquals(List.of(oil), details.agriculture());
        assertEquals(List.of(weaving, press), details.localEconomy());
        assertEquals(List.of(clinic), details.facilities());
    }
}
