package ps.qaryati.village;

public record NameOrigin(String explanation, String source) {

    public NameOrigin {
        if (explanation == null || explanation.isBlank()) {
            throw new IllegalArgumentException("A name origin explanation is required.");
        }

        if (source == null || source.isBlank()) {
            throw new IllegalArgumentException("A source for the name origin is required.");
        }

        explanation = explanation.strip();
        source = source.strip();
    }
}