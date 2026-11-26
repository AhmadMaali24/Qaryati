package ps.qaryati.population;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class PopulationController {

    private final PopulationService population;

    public PopulationController(PopulationService population) {
        this.population = population;
    }

    @GetMapping("/api/v1/villages/{id}/population")
    public ResponseEntity<VillagePopulationHistory> history(@PathVariable("id") long villageId) {
        return ResponseEntity.of(population.history(villageId));
    }
}
