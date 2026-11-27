package ps.qaryati.heritage;

import ps.qaryati.api.ApiResponses;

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
        return ApiResponses.found(heritage.findByVillageId(villageId), "Heritage information was not found for this village.");
    }
}
