package ps.qaryati.geography;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import jakarta.persistence.EntityManager;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;
import ps.qaryati.village.AdministrativeAffiliation;
import ps.qaryati.village.VillageEntity;
import ps.qaryati.village.VillageRepository;

@SpringBootTest
@Transactional
class GeographyTest {

    @Autowired private WebApplicationContext context;
    @Autowired private VillageRepository villages;
    @Autowired private GeographyRepository geography;
    @Autowired private EntityManager entityManager;

    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.webAppContextSetup(context).build();
    }

    @Test
    void readsCoordinatesGovernorateAndNearbyPlacesForOneVillage() throws Exception {
        VillageEntity village = new VillageEntity("Test Hill", null);
        village.assignAdministrativeAffiliation(
                new AdministrativeAffiliation("Test Governorate", null, null));
        villages.saveAndFlush(village);
        VillageEntity other = villages.saveAndFlush(new VillageEntity("Test Valley", null));

        geography.saveAndFlush(new VillageGeography(village, new BigDecimal("32.125"),
                new BigDecimal("35.25"), "West of Test City", List.of(
                new NearbyPlace("Test City", NearbyPlace.Kind.CITY),
                new NearbyPlace("Test Spring", NearbyPlace.Kind.VILLAGE))));
        geography.saveAndFlush(new VillageGeography(other, BigDecimal.ZERO,
                BigDecimal.ONE, "Test plain", List.of(new NearbyPlace("Other City", NearbyPlace.Kind.CITY))));
        long villageId = village.getId();
        entityManager.clear();

        mvc.perform(get("/api/v1/villages/{id}/geography", villageId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.villageId").value(villageId))
                .andExpect(jsonPath("$.latitude").value(32.125))
                .andExpect(jsonPath("$.longitude").value(35.25))
                .andExpect(jsonPath("$.governorate").value("Test Governorate"))
                .andExpect(jsonPath("$.locationDescription").value("West of Test City"))
                .andExpect(jsonPath("$.nearbyPlaces.length()").value(2))
                .andExpect(jsonPath("$.nearbyPlaces[0].name").value("Test City"))
                .andExpect(jsonPath("$.nearbyPlaces[0].kind").value("CITY"))
                .andExpect(jsonPath("$.nearbyPlaces[1].name").value("Test Spring"))
                .andExpect(jsonPath("$.nearbyPlaces[1].kind").value("VILLAGE"));
    }

    @Test
    void returnsNotFoundForVillageWithoutGeography() throws Exception {
        VillageEntity village = villages.saveAndFlush(new VillageEntity("Unmapped village", null));
        mvc.perform(get("/api/v1/villages/{id}/geography", village.getId()))
                .andExpect(status().isNotFound());
    }

    @Test
    void rejectsOutOfRangeCoordinates() {
        VillageEntity village = new VillageEntity("Test Hill", null);
        assertThrows(IllegalArgumentException.class, () -> new VillageGeography(village,
                new BigDecimal("90.000001"), BigDecimal.ZERO, "Test hill", List.of()));
        assertThrows(IllegalArgumentException.class, () -> new VillageGeography(village,
                BigDecimal.ZERO, new BigDecimal("-180.000001"), "Test hill", List.of()));
    }

    @Test
    void acceptsBoundaryCoordinatesWithoutNearbyPlaces() throws Exception {
        VillageEntity village = villages.saveAndFlush(new VillageEntity("Test boundary", null));
        geography.saveAndFlush(new VillageGeography(village, new BigDecimal("-90"),
                new BigDecimal("180"), "Synthetic boundary example", List.of()));
        long villageId = village.getId();
        entityManager.clear();
        mvc.perform(get("/api/v1/villages/{id}/geography", villageId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.latitude").value(-90.0))
                .andExpect(jsonPath("$.longitude").value(180.0))
                .andExpect(jsonPath("$.nearbyPlaces.length()").value(0));
    }
}
