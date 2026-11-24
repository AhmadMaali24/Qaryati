package ps.qaryati.village;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
@SpringBootTest
@Transactional
class VillageRepositoryTest {

    @Autowired
    private VillageRepository villages;

    @Autowired
    private EntityManager entityManager;

    @Test
    void savesVillageAndFindsItByGeneratedId() {
        VillageEntity saved = villages.saveAndFlush(
                new VillageEntity("Test Village", "Test Village EN"));

        Long id = saved.getId();
        assertNotNull(id);

        entityManager.clear();

        VillageEntity found = villages.findById(id).orElseThrow();
        assertEquals("Test Village", found.getCurrentName());
        assertEquals("Test Village EN", found.getEnglishName());
    }
    
    @Autowired
    private VillageAliasRepository aliases;
    @Autowired
    private VillageService villageService;
    @Test
    void findsHistoricalNameOnlyForItsVillage() {
        VillageEntity firstVillage = villages.saveAndFlush(
                new VillageEntity("Olive Hill", null));
        VillageEntity secondVillage = villages.saveAndFlush(
                new VillageEntity("Spring Valley", null));

        VillageAlias firstAlias = new VillageAlias(
                "Old Olive Hill", VillageAlias.Type.HISTORICAL_NAME, "Test register");
        VillageAlias secondAlias = new VillageAlias(
                "Old Spring Valley", VillageAlias.Type.FORMER_NAME, null);

        aliases.saveAndFlush(new VillageAliasEntity(firstVillage, firstAlias));
        aliases.saveAndFlush(new VillageAliasEntity(secondVillage, secondAlias));

        Long villageId = firstVillage.getId();
        entityManager.clear();

        List<VillageAliasEntity> found = aliases.findByVillage_IdOrderByIdAsc(villageId);

        assertEquals(1, found.size());
        assertEquals(firstAlias, found.get(0).toDomain());
    }
    @Test
    void savesNameOriginAndLocalAuthority() {
        VillageEntity village = new VillageEntity("Olive Hill", null);

        NameOrigin origin = new NameOrigin(
                "Named after the olive trees on the hill.", "Test village register");
        AdministrativeAffiliation affiliation = new AdministrativeAffiliation(
                "Nablus",
                AdministrativeAffiliation.AuthorityType.VILLAGE_COUNCIL,
                "Olive Hill Village Council");

        village.documentNameOrigin(origin);
        village.assignAdministrativeAffiliation(affiliation);

        Long id = villages.saveAndFlush(village).getId();
        entityManager.clear();

        VillageEntity found = villages.findById(id).orElseThrow();
        assertEquals(origin, found.getNameOrigin());
        assertEquals(affiliation, found.getAdministrativeAffiliation());
    }

    @Test
    void savesGovernorateWithoutLocalAuthorityOrNameOrigin() {
        VillageEntity village = new VillageEntity("Spring Valley", null);
        AdministrativeAffiliation affiliation =
                new AdministrativeAffiliation("Nablus", null, null);

        village.assignAdministrativeAffiliation(affiliation);

        Long id = villages.saveAndFlush(village).getId();
        entityManager.clear();

        VillageEntity found = villages.findById(id).orElseThrow();
        assertEquals(affiliation, found.getAdministrativeAffiliation());
        assertNull(found.getNameOrigin());
    }
    @Test
    void readsCompleteVillageIdentityById() {
        VillageEntity row = new VillageEntity("Olive Hill", "Olive Hill Village");
        NameOrigin origin = new NameOrigin("Named after its olive trees.", "Test register");
        AdministrativeAffiliation affiliation = new AdministrativeAffiliation(
                "Nablus",
                AdministrativeAffiliation.AuthorityType.VILLAGE_COUNCIL,
                "Olive Hill Council");

        row.documentNameOrigin(origin);
        row.assignAdministrativeAffiliation(affiliation);
        VillageEntity saved = villages.saveAndFlush(row);

        VillageAlias oldName = new VillageAlias(
                "Old Olive Hill", VillageAlias.Type.FORMER_NAME, "Test map");
        aliases.saveAndFlush(new VillageAliasEntity(saved, oldName));
        entityManager.clear();

        Village result = villageService.findById(saved.getId()).orElseThrow();

        assertEquals(saved.getId().longValue(), result.getId());
        assertEquals("Olive Hill", result.getCurrentName());
        assertEquals("Olive Hill Village", result.getEnglishName());
        assertEquals(origin, result.getNameOrigin());
        assertEquals(affiliation, result.getAdministrativeAffiliation());
        assertEquals(List.of(oldName), result.getAliases());
    }
    
}