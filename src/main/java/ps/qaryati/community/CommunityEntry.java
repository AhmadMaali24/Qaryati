package ps.qaryati.community;

public record CommunityEntry(Type type, String name, String description, String source) {
    enum Section { AGRICULTURE, ECONOMY, FACILITIES }

    public enum Type {
        CROP(Section.AGRICULTURE),
        AGRICULTURAL_PRODUCT(Section.AGRICULTURE),
        CRAFT(Section.ECONOMY),
        INDUSTRY(Section.ECONOMY),
        OTHER_ECONOMIC_ACTIVITY(Section.ECONOMY),
        SCHOOL(Section.FACILITIES),
        CLINIC(Section.FACILITIES),
        LIBRARY(Section.FACILITIES),
        COMMUNITY_CENTER(Section.FACILITIES),
        PARK(Section.FACILITIES),
        SPORTS_FACILITY(Section.FACILITIES),
        OTHER_PUBLIC_FACILITY(Section.FACILITIES);

        final Section section;

        Type(Section section) {
            this.section = section;
        }
    }

    public CommunityEntry {
        if (type == null) {
            throw new IllegalArgumentException("Entry type is required.");
        }
        name = clean(name, 200, "Name");
        if (name == null) {
            throw new IllegalArgumentException("Entry name is required.");
        }
        description = clean(description, 12000, "Description");
        source = clean(source, 4000, "Source");
    }

    private static String clean(String value, int maxLength, String label) {
        if (value == null || value.isBlank()) {
            return null;
        }
        String text = value.strip();
        if (text.codePointCount(0, text.length()) > maxLength) {
            throw new IllegalArgumentException(label + " exceeds " + maxLength + " characters.");
        }
        return text;
    }
}
