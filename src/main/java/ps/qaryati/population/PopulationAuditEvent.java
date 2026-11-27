package ps.qaryati.population;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "population_audit")
public class PopulationAuditEvent {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "record_id", nullable = false, updatable = false)
    private PopulationEntry entry;

    @Column(name = "changed_at", nullable = false, updatable = false)
    private Instant changedAt;

    @Column(name = "actor_username", length = 50, updatable = false)
    private String actorUsername;

    @Column(name = "previous_population", updatable = false)
    private Integer previousPopulation;

    @Column(name = "new_population", nullable = false, updatable = false)
    private int newPopulation;

    protected PopulationAuditEvent() {}

    PopulationAuditEvent(PopulationEntry entry, String actorUsername,
                         Integer previousPopulation, int newPopulation) {
        this.entry = entry;
        this.actorUsername = actorUsername;
        this.previousPopulation = previousPopulation;
        this.newPopulation = newPopulation;
        this.changedAt = Instant.now();
    }
}
