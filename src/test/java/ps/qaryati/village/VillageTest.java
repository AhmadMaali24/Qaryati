package ps.qaryati.village;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class VillageTest {

    @Test
    void acceptsVillageWithoutEnglishName() {
        Village village = new Village(1, "بيتا", null);

        assertEquals(1L, village.getId());
        assertEquals("بيتا", village.getCurrentName());
        assertNull(village.getEnglishName());
    }

    @Test
    void rejectsBlankCurrentNameEvenWhenEnglishNameExists() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Village(1, "   ", "Beita");
        });
    }
    @Test
    void keepsHistoricalNameAndAlternativeSpelling() {
        Village village = new Village(1, "بئر اللوز", null);

        village.addAlias("خربة اللوز", VillageAlias.Type.HISTORICAL_NAME, "سجل تجريبي");
        village.addAlias("بير اللوز", VillageAlias.Type.ALTERNATIVE_SPELLING, null);

        assertEquals("بئر اللوز", village.getCurrentName());
        assertEquals(2, village.getAliases().size());

        assertEquals(
                new VillageAlias("خربة اللوز", VillageAlias.Type.HISTORICAL_NAME, "سجل تجريبي"),
                village.getAliases().get(0)
        );

        assertEquals(
                new VillageAlias("بير اللوز", VillageAlias.Type.ALTERNATIVE_SPELLING, null),
                village.getAliases().get(1)
        );
    }
    @Test
    void storesNameOriginWithItsSource() {
        Village village = new Village(1, "بئر اللوز", null);
        assertNull(village.getNameOrigin());

        village.documentNameOrigin("سُمّيت نسبةً إلى بئر بجانب شجرة لوز", "سجل تجريبي");

        NameOrigin origin = village.getNameOrigin();
        assertEquals("سُمّيت نسبةً إلى بئر بجانب شجرة لوز", origin.explanation());
        assertEquals("سجل تجريبي", origin.source());
    }

    @Test
    void rejectsNameOriginWithoutSource() {
        Village village = new Village(1, "بئر اللوز", null);

        assertThrows(IllegalArgumentException.class, () -> {
            village.documentNameOrigin("سُمّيت نسبةً إلى بئر بجانب شجرة لوز", " ");
        });

        assertNull(village.getNameOrigin());
    }
    
    @Test
    void storesGovernorateAndVillageCouncil() {
        Village village = new Village(1, "بئر اللوز", null);

        village.assignAdministrativeAffiliation(
                "نابلس",
                AdministrativeAffiliation.AuthorityType.VILLAGE_COUNCIL,
                "مجلس قروي بئر اللوز");

        AdministrativeAffiliation affiliation = village.getAdministrativeAffiliation();

        assertEquals("نابلس", affiliation.governorate());
        assertEquals(AdministrativeAffiliation.AuthorityType.VILLAGE_COUNCIL,
                affiliation.authorityType());
        assertEquals("مجلس قروي بئر اللوز", affiliation.authorityName());
    }

    @Test
    void acceptsGovernorateWhenLocalAuthorityIsUnknown() {
        Village village = new Village(1, "بئر اللوز", null);

        village.assignAdministrativeAffiliation("نابلس", null, null);

        AdministrativeAffiliation affiliation = village.getAdministrativeAffiliation();

        assertEquals("نابلس", affiliation.governorate());
        assertNull(affiliation.authorityType());
        assertNull(affiliation.authorityName());
    }

    @Test
    void rejectsLocalAuthorityTypeWithoutName() {
        Village village = new Village(1, "بئر اللوز", null);

        assertThrows(IllegalArgumentException.class, () -> {
            village.assignAdministrativeAffiliation(
                    "نابلس",
                    AdministrativeAffiliation.AuthorityType.MUNICIPALITY,
                    " ");
        });
    }
}