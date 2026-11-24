package ps.qaryati.village;

public record AdministrativeAffiliation(
        String governorate,
        AuthorityType authorityType,
        String authorityName) {

    public enum AuthorityType {
        VILLAGE_COUNCIL,
        MUNICIPALITY
    }

    public AdministrativeAffiliation {
        if (governorate == null || governorate.isBlank()) {
            throw new IllegalArgumentException("Governorate is required.");
        }
        governorate = governorate.strip();

        if (authorityName != null) {
            authorityName = authorityName.strip();
            if (authorityName.isEmpty()) {
                authorityName = null;
            }
        }

        boolean hasType = authorityType != null;
        boolean hasName = authorityName != null;

        if (hasType != hasName) {
            throw new IllegalArgumentException(
                    "Local authority type and name must be provided together.");
        }
    }
}