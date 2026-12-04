package ps.qaryati.security;
import java.util.List;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import jakarta.servlet.DispatcherType;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.csrf.CsrfException;
import tools.jackson.databind.ObjectMapper;
import javax.sql.DataSource;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.provisioning.JdbcUserDetailsManager;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
@Configuration
public class SecurityConfig {

    @Bean
    SecurityFilterChain apiSecurity(HttpSecurity http, ObjectMapper mapper) throws Exception {
        var problems = new SecurityProblems(mapper);
        AuthenticationEntryPoint unauthorized = (request, response, failure) -> {
            response.setHeader(HttpHeaders.WWW_AUTHENTICATE, "Basic realm=\"Realm\"");
            problems.write(response, HttpStatus.UNAUTHORIZED, "Valid HTTP Basic credentials are required.");
        };

        http.authorizeHttpRequests(auth -> auth
                .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
                .requestMatchers(HttpMethod.GET,
                        "/api/v1/villages",
                        "/api/v1/villages/{id}",
                        "/api/v1/villages/{id}/geography",
                        "/api/v1/villages/{id}/elevation",
                        "/api/v1/villages/{id}/population",
                        "/api/v1/villages/{id}/heritage",
                        "/api/v1/villages/{id}/community").permitAll()
                .requestMatchers(HttpMethod.PATCH,
                        "/api/v1/villages/{id}/population/{recordId}").hasRole("EDITOR")
                .requestMatchers(HttpMethod.POST,
                        "/api/v1/villages/{id}/population").hasRole("EDITOR")
		.requestMatchers(HttpMethod.GET, 				"/api/v1/auth/csrf").authenticated()

                .anyRequest().denyAll());

        http.httpBasic(basic -> basic.authenticationEntryPoint(unauthorized));
        http.exceptionHandling(errors -> errors
                .authenticationEntryPoint(unauthorized)
                .accessDeniedHandler((request, response, failure) -> problems.write(
                        response, HttpStatus.FORBIDDEN, failure instanceof CsrfException
                                ? "A valid CSRF token is required."
                                : "You do not have permission to perform this operation.")));
CorsConfiguration swaggerCors = new CorsConfiguration();
swaggerCors.setAllowedOrigins(List.of("http://127.0.0.1:8083"));
swaggerCors.setAllowedMethods(List.of("GET"));
swaggerCors.setAllowedHeaders(List.of("Accept"));

        UrlBasedCorsConfigurationSource corsSource = new 	UrlBasedCorsConfigurationSource();
	corsSource.registerCorsConfiguration("/api/v1/villages", 	swaggerCors);
	http.cors(cors -> cors.configurationSource(corsSource));
        return http.build();
    }

	@Bean
UserDetailsService users(DataSource dataSource) {
    return new JdbcUserDetailsManager(dataSource);
}

@Bean
PasswordEncoder passwordEncoder() {
    return PasswordEncoderFactories.createDelegatingPasswordEncoder();
}
}