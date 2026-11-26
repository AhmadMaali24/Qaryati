package ps.qaryati.village;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "village_aliases")
public class VillageAliasEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "village_id", nullable = false)
    private VillageEntity village;

    @Column(name = "name", nullable = false, length = 200)
    private String name;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "name_type", nullable = false, length = 30)
    private VillageAlias.Type type;

    @Column(name = "source", columnDefinition = "TEXT")
    private String source;

    protected VillageAliasEntity() {
        // Used by JPA when reading from the database.
    }

    public VillageAliasEntity(VillageEntity village, VillageAlias alias) {
        this.village = village;
        this.name = alias.name();
        this.type = alias.type();
        this.source = alias.source();
    }

    public VillageAlias toDomain() {
        return new VillageAlias(name, type, source);
    }
}