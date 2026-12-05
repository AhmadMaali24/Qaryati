package ps.qaryati.api;

import java.net.URI;
import java.util.List;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.ErrorResponse;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration(proxyBeanMethods = false)
public class ProblemDetailConfig implements WebMvcConfigurer {

    private static final Logger log = LoggerFactory.getLogger(ProblemDetailConfig.class);

    @Override
    public void addErrorResponseInterceptors(List<ErrorResponse.Interceptor> interceptors) {
        interceptors.add((problem, error) -> {
            if (problem.getInstance() == null) {
                problem.setInstance(URI.create("urn:uuid:" + UUID.randomUUID()));
            }

            log.info("API problem status={} instance={}", problem.getStatus(), problem.getInstance());
        });
    }
}