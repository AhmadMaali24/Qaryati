package ps.qaryati.population;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class PopulationRecordTest {

    @Test
    void rejectsNegativePopulation() {
        assertThrows(IllegalArgumentException.class, () -> {
            new PopulationRecord(-1, 2017, "Test census");
        });
    }

    @Test
    void acceptsZeroPopulation() {
        PopulationRecord record = new PopulationRecord(0, 2017, "Test census");

        assertEquals(0, record.population());
    }
    
    @Test
    void rejectsYearZero() {
        assertThrows(IllegalArgumentException.class, () -> {
            new PopulationRecord(500, 0, "Test census");
        });
    }

    @Test
    void rejectsBlankSource() {
        assertThrows(IllegalArgumentException.class, () -> {
            new PopulationRecord(500, 2017, "   ");
        });
    }
}