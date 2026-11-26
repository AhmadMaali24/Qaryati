package ps.qaryati.community;

import jakarta.persistence.EntityManager;
import java.util.NoSuchElementException;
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
import static ps.qaryati.community.CommunityEntry.Type.*;

@SpringBootTest
@Transactional
class CommunityApiTest {
    @Autowired private WebApplicationContext context;
    @Autowired private VillageRepository villages;
    @Autowired private CommunityService community;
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
    void readsOnlyTheRequestedVillagesEntriesAndOrdersEachListByName() throws Exception {
        long id = village("Test Valley");
        long other = village("Test Hill");
        community.addEntry(id, new CommunityEntry(CROP, "Olives", "Test orchard", "Farm survey"));
        community.addEntry(id, new CommunityEntry(CROP, "Figs", null, null));
        community.addEntry(id, new CommunityEntry(CRAFT, "Pottery", "Local workshop", "Test interview"));
        community.addEntry(id, new CommunityEntry(LIBRARY, "Village library", null, "Test directory"));
        community.addEntry(other, new CommunityEntry(SCHOOL, "Another school", null, null));
        entityManager.clear();

        mvc.perform(get("/api/v1/villages/{id}/community", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.villageId").value(id))
                .andExpect(jsonPath("$.agriculture.length()").value(2))
                .andExpect(jsonPath("$.agriculture[0].name").value("Figs"))
                .andExpect(jsonPath("$.agriculture[1].type").value("CROP"))
                .andExpect(jsonPath("$.agriculture[1].description").value("Test orchard"))
                .andExpect(jsonPath("$.agriculture[1].source").value("Farm survey"))
                .andExpect(jsonPath("$.localEconomy[0].name").value("Pottery"))
                .andExpect(jsonPath("$.facilities.length()").value(1))
                .andExpect(jsonPath("$.facilities[0].type").value("LIBRARY"));
    }

    @Test
    void returnsThreeEmptyListsForAnUndocumentedVillage() throws Exception {
        long id = village("Undocumented");
        mvc.perform(get("/api/v1/villages/{id}/community", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.agriculture").isEmpty())
                .andExpect(jsonPath("$.localEconomy").isEmpty())
                .andExpect(jsonPath("$.facilities").isEmpty());
    }

    @Test
    void rejectsReadingOrAddingEntriesForAMissingVillage() throws Exception {
        long id = village("Temporary");
        villages.deleteById(id);
        villages.flush();
        entityManager.clear();
        mvc.perform(get("/api/v1/villages/{id}/community", id)).andExpect(status().isNotFound());
        assertThrows(NoSuchElementException.class,
                () -> community.addEntry(id, new CommunityEntry(PARK, "Test park", null, null)));
    }
}
