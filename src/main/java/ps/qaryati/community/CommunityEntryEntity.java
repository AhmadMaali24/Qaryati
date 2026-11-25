package ps.qaryati.community;

import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import ps.qaryati.village.VillageEntity;

@Entity
@Table(name = "village_community_entries")
public class CommunityEntryEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "village_id", nullable = false)
    private VillageEntity village;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "entry_type", nullable = false, length = 32)
    private CommunityEntry.Type type;

    @Column(nullable = false, length = 200)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "source_reference", columnDefinition = "TEXT")
    private String source;

    protected CommunityEntryEntity() {}

    CommunityEntryEntity(VillageEntity village, CommunityEntry entry) {
        this.village = village;
        type = entry.type();
        name = entry.name();
        description = entry.description();
        source = entry.source();
    }

    CommunityEntry toEntry() {
        return new CommunityEntry(type, name, description, source);
    }
}
