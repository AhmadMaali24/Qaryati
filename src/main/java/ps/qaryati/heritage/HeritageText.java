package ps.qaryati.heritage;

final class HeritageText {
    private HeritageText() {}

    static String required(String value, int max, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " is required.");
        }
        String text = value.strip();
        if (text.codePointCount(0, text.length()) > max) {
            throw new IllegalArgumentException(field + " exceeds " + max + " characters.");
        }
        return text;
    }

    static String reference(String value) {
        return value == null || value.isBlank() ? null : required(value, 4000, "Source reference");
    }
}
