package ps.qaryati.security;

import java.security.Principal;

import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AuthController {

    @GetMapping("/api/v1/auth/csrf")
    public SessionInfo session(Principal principal, CsrfToken csrf) {
        return new SessionInfo(
                principal.getName(), csrf.getHeaderName(), csrf.getToken());
    }

    public record SessionInfo(String username, String headerName, String token) {}
}