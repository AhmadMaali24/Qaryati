package ps.qaryati.heritage;

import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import ps.qaryati.village.VillageEntity;

@Entity
@Table(name = "village_heritage_items")
public class HeritageItemEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "village_id", nullable = false)
    private VillageEntity village;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "item_kind", nullable = false, length = 32)
    private HeritageItem.Kind kind;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String description;

    @Column(name = "event_year")
    private Integer year;

    @Column(name = "source_reference", columnDefinition = "TEXT")
    private String source;

    protected HeritageItemEntity() {}

    HeritageItemEntity(VillageEntity village, HeritageItem item) {
        this.village = village;
        this.kind = item.kind();
        this.title = item.title();
        this.description = item.description();
        this.year = item.year();
        this.source = item.source();
    }

    HeritageItem toDomain() {
        return new HeritageItem(kind, title, description, year, source);
    }
}
