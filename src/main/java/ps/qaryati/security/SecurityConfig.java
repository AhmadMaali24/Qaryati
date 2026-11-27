package ps.qaryati.security;

import jakarta.servlet.DispatcherType;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import javax.sql.DataSource;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.provisioning.JdbcUserDetailsManager;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
@Configuration
public class SecurityConfig {

    @Bean
    SecurityFilterChain apiSecurity(HttpSecurity http) throws Exception {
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

        http.httpBasic(Customizer.withDefaults());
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