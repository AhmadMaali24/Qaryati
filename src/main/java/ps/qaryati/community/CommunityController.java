package ps.qaryati.community;

import ps.qaryati.api.ApiResponses;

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
        return ApiResponses.found(community.findByVillageId(villageId), "Community information was not found for this village.");
    }
}
