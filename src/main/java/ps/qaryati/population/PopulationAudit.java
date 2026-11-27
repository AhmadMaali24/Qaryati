package ps.qaryati.population;

import jakarta.persistence.EntityManager;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
public class PopulationAudit {
    private final EntityManager entityManager;

    public PopulationAudit(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    void append(PopulationEntry entry, Integer previous, int current) {
        var authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = null;
        if (authentication != null && authentication.isAuthenticated()
                && !(authentication instanceof AnonymousAuthenticationToken)) {
            username = authentication.getName();
        }
        entityManager.persist(new PopulationAuditEvent(entry, username, previous, current));
    }
}
