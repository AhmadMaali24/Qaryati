package ps.qaryati.population;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.persistence.Version;
import ps.qaryati.village.VillageEntity;

@Entity
@Table(name = "population_records", uniqueConstraints = @UniqueConstraint(
        name = "uq_population_evidence", columnNames = {"village_id", "reference_year", "source"}))
public class PopulationEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "village_id", nullable = false, updatable = false)
    private VillageEntity village;

    @Column(nullable = false)
    private int population;

    @Column(name = "reference_year", nullable = false, updatable = false)
    private int referenceYear;

    @Column(nullable = false, length = 512, updatable = false)
    private String source;

    @Version
    private long version;

    protected PopulationEntry() {
    }

    PopulationEntry(VillageEntity village, PopulationRecord record) {
        if (record.source().codePointCount(0, record.source().length()) > 512) {
            throw new IllegalArgumentException("Source is limited to 512 characters.");
        }
        this.village = village;
        this.population = record.population();
        this.referenceYear = record.referenceYear();
        this.source = record.source();
    }

    public Long getId() {
        return id;
    }

    PopulationRecord toRecord() {
        return new PopulationRecord(population, referenceYear, source);
    }

    void revisePopulation(int value) {
        population = new PopulationRecord(value, referenceYear, source).population();
    }
}
