package ps.qaryati.village;

import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
@Service
public class VillageService {

    private final VillageRepository villages;
    private final VillageAliasRepository aliases;

    public VillageService(VillageRepository villages, VillageAliasRepository aliases) {
        this.villages = villages;
        this.aliases = aliases;
    }

    @Transactional(readOnly = true)
    public Optional<Village> findById(long id) {
        return villages.findById(id).map(this::buildVillage);
    }

    private Village buildVillage(VillageEntity row) {
        Village village = new Village(
                row.getId(), row.getCurrentName(), row.getEnglishName());

        NameOrigin origin = row.getNameOrigin();
        if (origin != null) {
            village.documentNameOrigin(origin.explanation(), origin.source());
        }

        AdministrativeAffiliation affiliation = row.getAdministrativeAffiliation();
        if (affiliation != null) {
            village.assignAdministrativeAffiliation(
                    affiliation.governorate(),
                    affiliation.authorityType(),
                    affiliation.authorityName());
        }

        for (VillageAliasEntity aliasRow : aliases.findByVillage_IdOrderByIdAsc(row.getId())) {
            VillageAlias alias = aliasRow.toDomain();
            village.addAlias(alias.name(), alias.type(), alias.source());
        }

        return village;
    }
    @Transactional(readOnly = true)
    public VillagePage search(String query, String governorate, Pageable pageable) {
        Page<VillageEntity> result = villages.search(
                optionalText(query), optionalText(governorate), pageable);

        var items = result.getContent().stream()
                .map(row -> new VillagePage.Item(
                        row.getId(), row.getCurrentName(), row.getEnglishName()))
                .toList();

        return new VillagePage(
                items,
                result.getNumber(),
                result.getSize(),
                result.getTotalElements(),
                result.getTotalPages());
    }

    private static String optionalText(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.strip();
    }
}