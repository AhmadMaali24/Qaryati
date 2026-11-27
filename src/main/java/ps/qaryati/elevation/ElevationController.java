package ps.qaryati.elevation;

import ps.qaryati.api.ApiResponses;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ElevationController {
    private final ElevationCoordinatesRepository geography;
    private final ElevationLookup elevation;

    ElevationController(ElevationCoordinatesRepository geography, ElevationLookup elevation) {
        this.geography = geography;
        this.elevation = elevation;
    }

    public record Result(long villageId, double elevationMeters, String source) {}

    @GetMapping("/api/v1/villages/{id}/elevation")
    public ResponseEntity<Result> get(@PathVariable("id") long id) {
        return ApiResponses.found(geography.coordinates(id).map(point -> {
            var reading = elevation.get(point);
            return new Result(id, reading.meters(), reading.source());
        }), "No coordinates are available for this village.");
    }

    @ExceptionHandler(ElevationFailure.class)
    ResponseEntity<ProblemDetail> handle(ElevationFailure ex) {
        HttpStatus status = switch (ex.kind) {
            case UNAVAILABLE -> HttpStatus.SERVICE_UNAVAILABLE;
            case TIMEOUT -> HttpStatus.GATEWAY_TIMEOUT;
            case INVALID_RESPONSE -> HttpStatus.BAD_GATEWAY;
        };
        var response = ResponseEntity.status(status);
        if (!ex.retryAfter.isZero()) {
            long seconds = ex.retryAfter.getSeconds() + (ex.retryAfter.getNano() == 0 ? 0 : 1);
            response.header(HttpHeaders.RETRY_AFTER, Long.toString(seconds));
        }
        return response.body(ProblemDetail.forStatusAndDetail(status, ex.getMessage()));
    }
}
