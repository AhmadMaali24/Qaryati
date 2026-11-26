package ps.qaryati.village;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "villages")
public class VillageEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "current_name", nullable = false, length = 200)
    private String currentName;

    @Column(name = "english_name", length = 200)
    private String englishName;
    
    @Column(name = "name_origin_explanation", columnDefinition = "TEXT")
    private String nameOriginExplanation;

    @Column(name = "name_origin_source", columnDefinition = "TEXT")
    private String nameOriginSource;

    @Column(name = "governorate", length = 100)
    private String governorate;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "authority_type", length = 30)
    private AdministrativeAffiliation.AuthorityType authorityType;

    @Column(name = "authority_name", length = 200)
    private String authorityName;
    protected VillageEntity() {
        // Used by JPA when reading a village from the database.
    }

    public VillageEntity(String currentName, String englishName) {
        if (currentName == null || currentName.isBlank()) {
            throw new IllegalArgumentException("Current village name is required.");
        }

        this.currentName = currentName.strip();
        this.englishName = (englishName == null || englishName.isBlank())
                ? null
                : englishName.strip();
    }

    public Long getId() {
        return id;
    }

    public String getCurrentName() {
        return currentName;
    }

    public String getEnglishName() {
        return englishName;
    }
    
    public void documentNameOrigin(NameOrigin origin) {
        this.nameOriginExplanation = origin.explanation();
        this.nameOriginSource = origin.source();
    }

    public NameOrigin getNameOrigin() {
        if (nameOriginExplanation == null) {
            return null;
        }
        return new NameOrigin(nameOriginExplanation, nameOriginSource);
    }

    public void assignAdministrativeAffiliation(AdministrativeAffiliation affiliation) {
        this.governorate = affiliation.governorate();
        this.authorityType = affiliation.authorityType();
        this.authorityName = affiliation.authorityName();
    }

    public AdministrativeAffiliation getAdministrativeAffiliation() {
        if (governorate == null) {
            return null;
        }
        return new AdministrativeAffiliation(governorate, authorityType, authorityName);
    }
}