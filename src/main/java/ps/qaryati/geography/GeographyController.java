package ps.qaryati.geography;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class GeographyController {
    private final GeographyService geography;

    public GeographyController(GeographyService geography) {
        this.geography = geography;
    }

    @GetMapping("/api/v1/villages/{id}/geography")
    public ResponseEntity<GeographyDetails> find(@PathVariable("id") long villageId) {
        return ResponseEntity.of(geography.findByVillageId(villageId));
    }
}
