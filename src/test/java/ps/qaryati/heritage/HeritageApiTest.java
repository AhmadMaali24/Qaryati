package ps.qaryati.heritage;

import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;
import ps.qaryati.village.VillageEntity;
import ps.qaryati.village.VillageRepository;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static ps.qaryati.heritage.HeritageItem.Kind.*;

@SpringBootTest
@Transactional
class HeritageApiTest {
    @Autowired private WebApplicationContext context;
    @Autowired private VillageRepository villages;
    @Autowired private HeritageService heritage;
    @Autowired private EntityManager entityManager;
    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.webAppContextSetup(context).build();
    }

    private long village(String name) {
        return villages.saveAndFlush(new VillageEntity(name, null)).getId();
    }

    @Test
    void readsDocumentedHistoryAndHeritageOnlyForTheRequestedVillage() throws Exception {
        long id = village("Test Valley");
        long otherId = village("Test Hill");
        heritage.addOverview(id, new HistoryOverview("Village overview", "Register A"));
        heritage.addItem(id, new HeritageItem(HISTORICAL_EVENT, "School opened", "Test event", 1950, "Register B"));
        heritage.addItem(id, new HeritageItem(HISTORICAL_EVENT, "Earlier settlement", "Test event", 1900, "Register C"));
        heritage.addItem(id, new HeritageItem(SPRING, "Village spring", "Test landmark", null, "Field notes"));
        heritage.addItem(id, new HeritageItem(CRAFT, "Weaving", "Test craft", null, "Interview"));
        heritage.addItem(otherId, new HeritageItem(VIEWPOINT, "Other hill", "Different village", null, null));
        entityManager.clear();

        mvc.perform(get("/api/v1/villages/{id}/heritage", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.villageId").value(id))
                .andExpect(jsonPath("$.overview.text").value("Village overview"))
                .andExpect(jsonPath("$.overview.source").value("Register A"))
                .andExpect(jsonPath("$.timeline.length()").value(2))
                .andExpect(jsonPath("$.timeline[0].title").value("Earlier settlement"))
                .andExpect(jsonPath("$.timeline[0].year").value(1900))
                .andExpect(jsonPath("$.timeline[1].source").value("Register B"))
                .andExpect(jsonPath("$.landmarks.length()").value(1))
                .andExpect(jsonPath("$.landmarks[0].kind").value("SPRING"))
                .andExpect(jsonPath("$.traditions[0].kind").value("CRAFT"))
                .andExpect(jsonPath("$.traditions[0].source").value("Interview"));
    }

    @Test
    void separatesEmptyHeritageFromMissingVillage() throws Exception {
        long id = village("Undocumented village");
        mvc.perform(get("/api/v1/villages/{id}/heritage", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.timeline").isEmpty())
                .andExpect(jsonPath("$.traditions").isEmpty())
                .andExpect(jsonPath("$.landmarks").isEmpty());
        villages.deleteById(id);
        villages.flush();
        entityManager.clear();
        mvc.perform(get("/api/v1/villages/{id}/heritage", id)).andExpect(status().isNotFound());
    }

    @Test
    void refusesToSilentlyReplaceAnOverview() {
        long id = village("Documented village");
        heritage.addOverview(id, new HistoryOverview("Initial history", "Source A"));
        assertThrows(IllegalStateException.class,
                () -> heritage.addOverview(id, new HistoryOverview("Different account", "Source B")));
    }
}
