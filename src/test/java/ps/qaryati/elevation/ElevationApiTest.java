package ps.qaryati.elevation;

import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import jakarta.persistence.EntityManager;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;
import ps.qaryati.geography.GeographyRepository;
import ps.qaryati.geography.VillageGeography;
import ps.qaryati.village.VillageEntity;
import ps.qaryati.village.VillageRepository;

@SpringBootTest
@Transactional
class ElevationApiTest {
    @Autowired private WebApplicationContext context;
    @Autowired private VillageRepository villages;
    @Autowired private GeographyRepository geography;
    @Autowired private EntityManager em;
    @MockitoBean private ElevationProvider provider;
    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
    }

    @Test
    void publicEndpointUsesStoredCoordinatesAndCachesTheResult() throws Exception {
        var village = villages.saveAndFlush(new VillageEntity("Test ridge", null));
        var point = new Coordinates(new BigDecimal("32.125"), new BigDecimal("35.25"));
        geography.saveAndFlush(new VillageGeography(village, point.latitude(), point.longitude(), "Test ridge", List.of()));
        long id = village.getId();
        em.clear();
        when(provider.lookup(point)).thenReturn(new ElevationProvider.Reading(621.0, "Local test source"));
        for (int i = 0; i < 2; i++) {
            mvc.perform(get("/api/v1/villages/{id}/elevation", id))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.villageId").value(id))
                    .andExpect(jsonPath("$.elevationMeters").value(621.0))
                    .andExpect(jsonPath("$.source").value("Local test source"));
        }
        verify(provider, times(1)).lookup(point);
    }

    @Test
    void missingCoordinatesReturn404WithoutCallingProvider() throws Exception {
        long id = villages.saveAndFlush(new VillageEntity("Unmapped village", null)).getId();
        mvc.perform(get("/api/v1/villages/{id}/elevation", id)).andExpect(status().isNotFound());
        verifyNoInteractions(provider);
    }
}
