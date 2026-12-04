package ps.qaryati.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import jakarta.persistence.EntityManager;
import org.springframework.http.MediaType;
import org.springframework.transaction.annotation.Transactional;
import ps.qaryati.village.VillageEntity;
import ps.qaryati.village.VillageRepository;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
class PopulationAccessTest {

    @Autowired
    private WebApplicationContext context;

    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.webAppContextSetup(context)
                .apply(springSecurity())
                .build();
    }

    @Test
    void anyoneCanReadTheVillageList() throws Exception {
        mvc.perform(get("/api/v1/villages").param("size", "1"))
                .andExpect(status().isOk());
    }

    @Test
    void anonymousUserGets401WhenAddingPopulation() throws Exception {
        mvc.perform(post("/api/v1/villages/1/population")
                        .with(csrf()))
                .andExpect(status().isUnauthorized())
                .andExpect(header().string("WWW-Authenticate", "Basic realm=\"Realm\""))
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.title").value("Unauthorized"))
                .andExpect(jsonPath("$.detail").value("Valid HTTP Basic credentials are required."))
                .andExpect(jsonPath("$.instance").isNotEmpty());
    }

    @Test
    void readerGets403WhenAddingPopulation() throws Exception {
        mvc.perform(post("/api/v1/villages/1/population")
                        .with(user("reader").roles("READER"))
                        .with(csrf()))
                .andExpect(status().isForbidden())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(jsonPath("$.title").value("Forbidden"))
                .andExpect(jsonPath("$.detail").value("You do not have permission to perform this operation."))
                .andExpect(jsonPath("$.instance").isNotEmpty());
    }
    @Test
    void editorWithoutCsrfGetsProblemDetails() throws Exception {
        mvc.perform(post("/api/v1/villages/1/population")
                        .with(user("editor").roles("EDITOR")))
                .andExpect(status().isForbidden())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(jsonPath("$.detail").value("A valid CSRF token is required."));
    }

@Autowired
private VillageRepository villages;

@Autowired
private EntityManager entityManager;

@Test
@Transactional
void editorCanCreatePopulationRecordAndReadItBack() throws Exception {
    long villageId = villages.saveAndFlush(
            new VillageEntity("Population test village", null)).getId();

    mvc.perform(post("/api/v1/villages/{id}/population", villageId)
                    .with(user("editor").roles("EDITOR"))
                    .with(csrf())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""
                            {
                              "population": 1250,
                              "referenceYear": 2020,
                              "source": "Test census"
                            }
                            """))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.id").isNumber())
            .andExpect(jsonPath("$.villageId").value(villageId));

    entityManager.flush();
    entityManager.clear();

    mvc.perform(get("/api/v1/villages/{id}/population", villageId))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.records.length()").value(1))
            .andExpect(jsonPath("$.records[0].population").value(1250))
            .andExpect(jsonPath("$.records[0].referenceYear").value(2020))
            .andExpect(jsonPath("$.records[0].source").value("Test census"));
}
}