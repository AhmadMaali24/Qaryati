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
}