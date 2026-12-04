package ps.qaryati.security;

import java.io.IOException;
import java.util.Map;
import java.util.UUID;

import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import tools.jackson.databind.ObjectMapper;

final class SecurityProblems {
    private final ObjectMapper mapper;

    SecurityProblems(ObjectMapper mapper) {
        this.mapper = mapper;
    }

    void write(HttpServletResponse response, HttpStatus status, String detail) throws IOException {
        response.setStatus(status.value());
        response.setContentType(MediaType.APPLICATION_PROBLEM_JSON_VALUE);
        mapper.writeValue(response.getOutputStream(), Map.of(
                "status", status.value(),
                "title", status.getReasonPhrase(),
                "detail", detail,
                "instance", "urn:uuid:" + UUID.randomUUID()));
    }
}
