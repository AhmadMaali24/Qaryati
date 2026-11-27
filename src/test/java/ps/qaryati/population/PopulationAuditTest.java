package ps.qaryati.population;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.transaction.TestTransaction;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;
import ps.qaryati.village.VillageEntity;
import ps.qaryati.village.VillageRepository;

@SpringBootTest
@Transactional
class PopulationAuditTest {
    @Autowired private PopulationService population;
    @Autowired private VillageRepository villages;
    @Autowired private WebApplicationContext context;
    @Autowired private EntityManager entityManager;
    @Autowired private JdbcTemplate jdbc;

    private long newVillage() {
        return villages.saveAndFlush(new VillageEntity("Audit test village", null)).getId();
    }

    @Test
    void recordsTheEditorAndTimeForAnHttpCreation() throws Exception {
        long villageId = newVillage();
        var mvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
        mvc.perform(post("/api/v1/villages/{id}/population", villageId)
                        .with(user("audit-editor").roles("EDITOR")).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"population":1250,"referenceYear":2020,"source":"Audit census"}
                                """))
                .andExpect(status().isCreated());
        entityManager.flush();
        var rows = jdbc.queryForList("""
                SELECT a.actor_username, a.previous_population, a.new_population, a.changed_at
                FROM population_audit a JOIN population_records r ON r.id = a.record_id
                WHERE r.village_id = ?
                """, villageId);
        assertEquals(1, rows.size());
        var row = rows.get(0);
        assertEquals("audit-editor", row.get("actor_username"));
        assertNull(row.get("previous_population"));
        assertEquals(1250, ((Number) row.get("new_population")).intValue());
        assertNotNull(row.get("changed_at"));
    }

    @Test
    @WithMockUser(username = "corrections-editor", roles = "EDITOR")
    void recordsTheOldAndNewValuesForAnActualCorrection() {
        long villageId = newVillage();
        long id = population.add(villageId, new PopulationRecord(70, 2017, "Audit census"));
        population.revisePopulation(villageId, id, 74);
        population.revisePopulation(villageId, id, 74);
        entityManager.flush();
        var changes = jdbc.queryForList("""
                SELECT actor_username, previous_population, new_population
                FROM population_audit WHERE record_id = ? ORDER BY id
                """, id);
        assertEquals(2, changes.size());
        var correction = changes.get(1);
        assertEquals("corrections-editor", correction.get("actor_username"));
        assertEquals(70, ((Number) correction.get("previous_population")).intValue());
        assertEquals(74, ((Number) correction.get("new_population")).intValue());
    }

    @Test
    void rollingBackThePopulationChangeRollsBackItsAuditEntry() {
        long villageId = newVillage();
        long id = population.add(villageId, new PopulationRecord(30, 2018, "Rollback example"));
        entityManager.flush();
        assertEquals(1, jdbc.queryForObject(
                "SELECT COUNT(*) FROM population_audit WHERE record_id = ?", Integer.class, id).intValue());
        TestTransaction.flagForRollback();
        TestTransaction.end();
        assertEquals(0, jdbc.queryForObject(
                "SELECT COUNT(*) FROM population_audit WHERE record_id = ?", Integer.class, id).intValue());
        assertEquals(0, jdbc.queryForObject(
                "SELECT COUNT(*) FROM population_records WHERE id = ?", Integer.class, id).intValue());
    }
}
