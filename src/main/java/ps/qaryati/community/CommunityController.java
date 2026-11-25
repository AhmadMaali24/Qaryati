package ps.qaryati.community;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class CommunityController {
    private final CommunityService community;

    public CommunityController(CommunityService community) {
        this.community = community;
    }

    @GetMapping("/api/v1/villages/{id}/community")
    public ResponseEntity<VillageCommunity> find(@PathVariable("id") long villageId) {
        return ResponseEntity.of(community.findByVillageId(villageId));
    }
}
