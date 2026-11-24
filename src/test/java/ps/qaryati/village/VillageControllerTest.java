package ps.qaryati.village;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;
import java.util.UUID;
@SpringBootTest
@Transactional
class VillageControllerTest {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private VillageRepository villages;

    @Autowired
    private VillageAliasRepository aliases;

    @Autowired
    private EntityManager entityManager;

    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.webAppContextSetup(context).build();
    }

    @Test
    void returnsVillageIdentityAsJson() throws Exception {
        VillageEntity village = villages.saveAndFlush(
                new VillageEntity("Olive Hill", "Olive Hill Village"));

        VillageAlias oldName = new VillageAlias(
                "Old Olive Hill", VillageAlias.Type.FORMER_NAME, "Test map");
        aliases.saveAndFlush(new VillageAliasEntity(village, oldName));

        long id = village.getId();
        entityManager.clear();

        mvc.perform(get("/api/v1/villages/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.currentName").value("Olive Hill"))
                .andExpect(jsonPath("$.englishName").value("Olive Hill Village"))
                .andExpect(jsonPath("$.aliases[0].name").value("Old Olive Hill"))
                .andExpect(jsonPath("$.aliases[0].type").value("FORMER_NAME"));
    }

    @Test
    void returnsNotFoundForMissingVillage() throws Exception {
        VillageEntity village = villages.saveAndFlush(
                new VillageEntity("Temporary Village", null));
        long id = village.getId();

        villages.delete(village);
        villages.flush();
        entityManager.clear();

        mvc.perform(get("/api/v1/villages/{id}", id))
                .andExpect(status().isNotFound());
    }
    
    @Test
    void listsMatchingVillagesWithSortingAndPagination() throws Exception {
        String governorate = "Test-" + UUID.randomUUID();
        var affiliation = new AdministrativeAffiliation(governorate, null, null);

        VillageEntity hill = new VillageEntity("Olive Hill", null);
        hill.assignAdministrativeAffiliation(affiliation);
        villages.saveAndFlush(hill);

        VillageEntity valley = new VillageEntity("Olive Valley", null);
        valley.assignAdministrativeAffiliation(affiliation);
        villages.saveAndFlush(valley);

        VillageEntity unrelated = new VillageEntity("Pine Hill", null);
        unrelated.assignAdministrativeAffiliation(affiliation);
        villages.saveAndFlush(unrelated);

        villages.saveAndFlush(new VillageEntity("Olive Woods", null));
        entityManager.clear();

        mvc.perform(get("/api/v1/villages")
                        .param("q", "olive")
                        .param("governorate", governorate)
                        .param("page", "0")
                        .param("size", "1")
                        .param("sort", "name,desc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items.length()").value(1))
                .andExpect(jsonPath("$.items[0].currentName").value("Olive Valley"))
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.totalItems").value(2))
                .andExpect(jsonPath("$.totalPages").value(2));
    }

    @Test
    void rejectsInvalidPageSize() throws Exception {
        mvc.perform(get("/api/v1/villages").param("size", "0"))
                .andExpect(status().isBadRequest());
    }
}