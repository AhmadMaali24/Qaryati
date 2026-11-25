package ps.qaryati.heritage;

import jakarta.persistence.*;
import ps.qaryati.village.VillageEntity;

@Entity
@Table(name = "village_history_overviews")
public class HistoryOverviewEntity {
    @Id
    @Column(name = "village_id")
    private Long villageId;

    @MapsId
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "village_id")
    private VillageEntity village;

    @Column(name = "overview_text", nullable = false, columnDefinition = "TEXT")
    private String text;

    @Column(name = "source_reference", columnDefinition = "TEXT")
    private String source;

    protected HistoryOverviewEntity() {}

    HistoryOverviewEntity(VillageEntity village, HistoryOverview overview) {
        this.village = village;
        this.text = overview.text();
        this.source = overview.source();
    }

    HistoryOverview toDomain() {
        return new HistoryOverview(text, source);
    }
}
