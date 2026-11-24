package ps.qaryati.village;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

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
}