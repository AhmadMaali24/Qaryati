package ps.qaryati.village;
import java.util.ArrayList;
import java.util.List;
public class Village {

    private final long id;
    private final String currentName;
    private final String englishName;
    private final List<VillageAlias> aliases = new ArrayList<>();
    private NameOrigin nameOrigin;
    private AdministrativeAffiliation administrativeAffiliation;
    public Village(long id, String currentName, String englishName) {
        if (id <= 0) {
            throw new IllegalArgumentException("Village ID must be positive.");
        }

        if (currentName == null || currentName.isBlank()) {
            throw new IllegalArgumentException("Current village name is required.");
        }

        this.id = id;
        this.currentName = currentName.strip();

        if (englishName == null || englishName.isBlank()) {
            this.englishName = null;
        } else {
            this.englishName = englishName.strip();
        }
    }

    public long getId() {
        return id;
    }

    public String getCurrentName() {
        return currentName;
    }

    public String getEnglishName() {
        return englishName;
    }
    
    public void addAlias(String name, VillageAlias.Type type, String source) {
        aliases.add(new VillageAlias(name, type, source));
    }

    public List<VillageAlias> getAliases() {
        return List.copyOf(aliases);
    }
    
    public void documentNameOrigin(String explanation, String source) {
        this.nameOrigin = new NameOrigin(explanation, source);
    }

    public NameOrigin getNameOrigin() {
        return nameOrigin;
    }
    
    public void assignAdministrativeAffiliation(
            String governorate,
            AdministrativeAffiliation.AuthorityType authorityType,
            String authorityName) {

        this.administrativeAffiliation =
                new AdministrativeAffiliation(governorate, authorityType, authorityName);
    }

    public AdministrativeAffiliation getAdministrativeAffiliation() {
        return administrativeAffiliation;
    } 
}