package ps.qaryati.village;

import ps.qaryati.api.ApiResponses;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
@RestController
@RequestMapping("/api/v1/villages")
public class VillageController {

    private final VillageService villageService;

    public VillageController(VillageService villageService) {
        this.villageService = villageService;
    }

    @GetMapping("/{id}")
    public ResponseEntity<Village> findById(@PathVariable("id") long id) {
        return ApiResponses.found(villageService.findById(id), "Village was not found.");
        
    }
    @GetMapping
    public VillagePage list(
            @RequestParam(name = "q", required = false) String query,
            @RequestParam(name = "governorate", required = false) String governorate,
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "20") int size,
            @RequestParam(name = "sort", defaultValue = "name,asc") String sort) {

        if (page < 0 || size < 1 || size > 100) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Page must be non-negative and size must be between 1 and 100.");
        }

        if ((long) page * size > Integer.MAX_VALUE) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Page is too large.");
        }

        Sort.Direction direction = switch (sort) {
            case "name,asc" -> Sort.Direction.ASC;
            case "name,desc" -> Sort.Direction.DESC;
            default -> throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Sort must be name,asc or name,desc.");
        };

        Sort order = Sort.by(direction, "currentName").and(Sort.by("id"));
        return villageService.search(query, governorate, PageRequest.of(page, size, order));
    }
}