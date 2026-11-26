package ps.qaryati.heritage;

public record HeritageItem(Kind kind, String title, String description, Integer year, String source) {
    enum Section { TIMELINE, LANDMARKS, TRADITIONS }

    public enum Kind {
        HISTORICAL_EVENT(Section.TIMELINE),
        HERITAGE_SITE(Section.LANDMARKS),
        ARCHAEOLOGICAL_SITE(Section.LANDMARKS),
        TRADITIONAL_BUILDING(Section.LANDMARKS),
        SPRING(Section.LANDMARKS),
        RELIGIOUS_SITE(Section.LANDMARKS),
        VIEWPOINT(Section.LANDMARKS),
        OTHER_LANDMARK(Section.LANDMARKS),
        CRAFT(Section.TRADITIONS),
        FOOD(Section.TRADITIONS),
        AGRICULTURAL_TRADITION(Section.TRADITIONS),
        OTHER_TRADITION(Section.TRADITIONS);

        final Section section;

        Kind(Section section) {
            this.section = section;
        }
    }

    public HeritageItem {
        if (kind == null) {
            throw new IllegalArgumentException("Heritage item kind is required.");
        }
        if (year != null && (kind != Kind.HISTORICAL_EVENT || year == 0)) {
            throw new IllegalArgumentException("Only historical events may have a year, and year zero is invalid.");
        }
        title = HeritageText.required(title, 200, "Title");
        description = HeritageText.required(description, 12000, "Description");
        source = HeritageText.reference(source);
    }
}
