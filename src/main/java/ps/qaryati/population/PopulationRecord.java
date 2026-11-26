package ps.qaryati.population;

public record PopulationRecord(int population, int referenceYear, String source) {

    public PopulationRecord {
        if (population < 0) {
            throw new IllegalArgumentException("Population cannot be negative.");
        }

        if (referenceYear <= 0) {
            throw new IllegalArgumentException("Reference year must be positive.");
        }

        if (source == null || source.isBlank()) {
            throw new IllegalArgumentException("A population source is required.");
        }

        source = source.strip();
    }
}