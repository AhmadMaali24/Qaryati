package ps.qaryati.village;

public record VillageAlias(String name, Type type, String source) {

    public enum Type {
        ALTERNATIVE_SPELLING,
        TRANSLITERATION,
        FORMER_NAME,
        HISTORICAL_NAME
    }

    public VillageAlias {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("An alternative name is required.");
        }

        if (type == null) {
            throw new IllegalArgumentException("The name type is required.");
        }

        name = name.strip();

        if (source != null) {
            source = source.strip();
            if (source.isEmpty()) {
                source = null;
            }
        }
    }
}