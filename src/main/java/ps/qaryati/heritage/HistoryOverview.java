package ps.qaryati.heritage;

public record HistoryOverview(String text, String source) {
    public HistoryOverview {
        text = HeritageText.required(text, 12000, "Overview");
        source = HeritageText.reference(source);
    }
}
