package ps.qaryati.population;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import jakarta.persistence.EntityManager;
import java.util.List;
import java.util.NoSuchElementException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;
import ps.qaryati.village.VillageEntity;
import ps.qaryati.village.VillageRepository;

@SpringBootTest
@Transactional
class PopulationHistoryTest {
    @Autowired private WebApplicationContext context;
    @Autowired private VillageRepository villages;
    @Autowired private PopulationService population;
    @Autowired private EntityManager entityManager;

    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.webAppContextSetup(context).build();
    }

    private long createVillage(String name) {
        return villages.saveAndFlush(new VillageEntity(name, null)).getId();
    }

    @Test
    void readsOnlyTheRequestedVillagesHistoryInYearOrder() throws Exception {
        long villageId = createVillage("Test Hill");
        long otherId = createVillage("Test Valley");
        population.add(villageId, new PopulationRecord(1100, 2020, "Register B"));
        population.add(villageId, new PopulationRecord(850, 2010, "Register A"));
        population.add(otherId, new PopulationRecord(4000, 1995, "Other register"));
        entityManager.clear();

        mvc.perform(get("/api/v1/villages/{id}/population", villageId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.villageId").value(villageId))
                .andExpect(jsonPath("$.records.length()").value(2))
                .andExpect(jsonPath("$.records[0].referenceYear").value(2010))
                .andExpect(jsonPath("$.records[0].population").value(850))
                .andExpect(jsonPath("$.records[0].source").value("Register A"))
                .andExpect(jsonPath("$.records[1].referenceYear").value(2020))
                .andExpect(jsonPath("$.records[1].population").value(1100));
    }

    @Test
    void returnsAnEmptyHistoryWhenVillageHasNoRecords() throws Exception {
        long id = createVillage("Uncounted village");
        mvc.perform(get("/api/v1/villages/{id}/population", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.records.length()").value(0));
    }

    @Test
    void returnsNotFoundForMissingVillage() throws Exception {
        long id = createVillage("Temporary village");
        villages.deleteById(id);
        villages.flush();
        entityManager.clear();
        mvc.perform(get("/api/v1/villages/{id}/population", id))
                .andExpect(status().isNotFound());
    }

    @Test
    void keepsIndependentSourcesForTheSameYear() {
        long id = createVillage("Documented village");
        var first = new PopulationRecord(950, 2020, "Census A");
        var second = new PopulationRecord(970, 2020, "Registry B");
        population.add(id, second);
        population.add(id, first);
        entityManager.clear();
        assertEquals(List.of(first, second), population.history(id).orElseThrow().records());
    }

    @Test
    void rejectsDuplicateSourceForSameVillageAndYear() {
        long id = createVillage("Documented village");
        population.add(id, new PopulationRecord(950, 2020, "Test register"));
        assertThrows(DataIntegrityViolationException.class,
                () -> population.add(id, new PopulationRecord(999, 2020, " Test register ")));
    }

    @Test
    void correctsAnExistingCountKeepingItsYearAndSource() {
        long id = createVillage("Test village");
        long entryId = population.add(id, new PopulationRecord(950, 2020, "Test register"));
        population.revisePopulation(id, entryId, 955);
        entityManager.flush();
        entityManager.clear();
        assertEquals(List.of(new PopulationRecord(955, 2020, "Test register")),
                population.history(id).orElseThrow().records());
    }

    @Test
    void refusesToEditAnotherVillagesRecord() {
        long id = createVillage("Test Hill");
        long otherId = createVillage("Test Valley");
        long entryId = population.add(id, new PopulationRecord(950, 2020, "Test register"));
        assertThrows(NoSuchElementException.class,
                () -> population.revisePopulation(otherId, entryId, 42));
    }

    @Test
    void rejectsNegativeCorrections() {
        long id = createVillage("Test Hill");
        long entryId = population.add(id, new PopulationRecord(950, 2020, "Test register"));
        assertThrows(IllegalArgumentException.class,
                () -> population.revisePopulation(id, entryId, -1));
    }
}
