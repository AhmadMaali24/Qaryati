package ps.qaryati.population;

import ps.qaryati.api.ApiResponses;

import java.util.Map;
import java.util.NoSuchElementException;

import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/v1/villages/{id}/population")
public class PopulationController {

    private final PopulationService population;

    public PopulationController(PopulationService population) {
        this.population = population;
    }

    @GetMapping
    public ResponseEntity<VillagePopulationHistory> history(
            @PathVariable("id") long villageId) {
        return ApiResponses.found(population.history(villageId), "Population history was not found for this village.");
    }

    @PostMapping
    public ResponseEntity<CreatedRecord> add(
            @PathVariable("id") long villageId,
            @RequestBody CreateRecord request) {

        if (request.population() == null || request.referenceYear() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Population and reference year are required.");
        }

        try {
            PopulationRecord record = new PopulationRecord(
                    request.population(), request.referenceYear(), request.source());

            long recordId = population.add(villageId, record);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(new CreatedRecord(recordId, villageId));

        } catch (IllegalArgumentException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, ex.getMessage(), ex);
        } catch (NoSuchElementException ex) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, ex.getMessage(), ex);
        }
    }

    @PatchMapping("/{recordId}")
    public ResponseEntity<Void> correctPopulation(
            @PathVariable("id") long villageId,
            @PathVariable("recordId") long recordId,
            @RequestBody Map<String, Object> changes) {
        if (changes.size() != 1 || !(changes.get("population") instanceof Integer value)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Provide only population as a whole number within the integer range.");
        }
        if (value < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Population cannot be negative.");
        }
        try {
            population.revisePopulation(villageId, recordId, value);
        } catch (NoSuchElementException ex) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, ex.getMessage(), ex);
        } catch (OptimisticLockingFailureException ex) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "The record was updated concurrently. Read it again before retrying.", ex);
        }
        return ResponseEntity.noContent().build();
    }

    public record CreateRecord(Integer population, Integer referenceYear, String source) {}

    public record CreatedRecord(long id, long villageId) {}
}