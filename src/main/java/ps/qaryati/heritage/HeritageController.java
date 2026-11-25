package ps.qaryati.heritage;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HeritageController {
    private final HeritageService heritage;

    public HeritageController(HeritageService heritage) {
        this.heritage = heritage;
    }

    @GetMapping("/api/v1/villages/{id}/heritage")
    public ResponseEntity<VillageHeritage> find(@PathVariable("id") long villageId) {
        return ResponseEntity.of(heritage.findByVillageId(villageId));
    }
}
