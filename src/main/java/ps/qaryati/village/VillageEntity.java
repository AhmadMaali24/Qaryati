package ps.qaryati.village;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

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
}