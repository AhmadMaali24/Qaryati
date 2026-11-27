package ps.qaryati.population;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import jakarta.persistence.EntityManager;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;
import ps.qaryati.village.VillageEntity;
import ps.qaryati.village.VillageRepository;

@SpringBootTest
@Transactional
class PopulationCorrectionApiTest {
    @Autowired private WebApplicationContext context;
    @Autowired private VillageRepository villages;
    @Autowired private PopulationService population;
    @Autowired private JdbcTemplate jdbc;
    @Autowired private EntityManager entityManager;
    private MockMvc mvc;
    private long villageId;
    private long recordId;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
        villageId = villages.saveAndFlush(new VillageEntity("Correction test village", null)).getId();
        recordId = population.add(villageId, new PopulationRecord(120, 2020, "Test census"));
    }

    private MockHttpServletRequestBuilder request(long village, String json) {
        return patch("/api/v1/villages/{id}/population/{recordId}", village, recordId)
                .contentType(MediaType.APPLICATION_JSON).content(json);
    }

    private void assertCountAndCorrections(int count, int corrections) {
        entityManager.flush();
        entityManager.clear();
        assertEquals(List.of(new PopulationRecord(count, 2020, "Test census")),
                population.history(villageId).orElseThrow().records());
        assertEquals(corrections, jdbc.queryForObject("""
                SELECT COUNT(*) FROM population_audit
                WHERE record_id = ? AND previous_population IS NOT NULL
                """, Integer.class, recordId).intValue());
    }

    @Test
    void editorCanCorrectToZeroAndRepeatingTheValueAddsNoAuditEvent() throws Exception {
        for (int attempt = 0; attempt < 2; attempt++) {
            mvc.perform(request(villageId, "{\"population\":0}")
                            .with(user("local-editor").roles("EDITOR")).with(csrf()))
                    .andExpect(status().isNoContent());
        }
        assertCountAndCorrections(0, 1);
        assertEquals("local-editor", jdbc.queryForObject("""
                SELECT actor_username FROM population_audit
                WHERE record_id = ? AND previous_population = 120 AND new_population = 0
                """, String.class, recordId));
    }

    @Test
    void anonymousCorrectionNeedsLogin() throws Exception {
        mvc.perform(request(villageId, "{\"population\":125}").with(csrf()))
                .andExpect(status().isUnauthorized());
        assertCountAndCorrections(120, 0);
    }

    @Test
    void aReaderCannotCorrectTheCount() throws Exception {
        mvc.perform(request(villageId, "{\"population\":125}").with(csrf())
                        .with(user("reader").roles("READER")))
                .andExpect(status().isForbidden());
        assertCountAndCorrections(120, 0);
    }

    @Test
    void editorNeedsCsrfForCorrection() throws Exception {
        mvc.perform(request(villageId, "{\"population\":125}").with(user("editor").roles("EDITOR")))
                .andExpect(status().isForbidden());
        assertCountAndCorrections(120, 0);
    }

    @Test
    void aRecordInAnotherVillageIsNotFound() throws Exception {
        long other = villages.saveAndFlush(new VillageEntity("Other village", null)).getId();
        mvc.perform(request(other, "{\"population\":125}").with(csrf()).with(user("editor").roles("EDITOR")))
                .andExpect(status().isNotFound());
        assertCountAndCorrections(120, 0);
    }

    @Test
    void rejectsInvalidCountsAndChangesToEvidence() throws Exception {
        var bodies = List.of("{}", "{\"population\":null}", "{\"population\":-1}",
                "{\"population\":1.5}", "{\"population\":\"125\"}", "{\"population\":2147483648}",
                "{\"population\":125,\"source\":\"Different source\"}",
                "{\"referenceYear\":2025}");
        for (String body : bodies) {
            mvc.perform(request(villageId, body).with(csrf()).with(user("editor").roles("EDITOR")))
                    .andExpect(status().isBadRequest());
        }
        assertCountAndCorrections(120, 0);
    }
}
