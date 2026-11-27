package ps.qaryati.api;

import java.util.Optional;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.server.ResponseStatusException;

public final class ApiResponses {
    private ApiResponses() {}

    public static <T> ResponseEntity<T> found(Optional<T> result, String missingDetail) {
        return ResponseEntity.ok(result.orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, missingDetail)));
    }
}
