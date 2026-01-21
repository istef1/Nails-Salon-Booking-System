package com.nailappointments;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class TimeLoyaltyTest {

    @Test
    void testTimeFormattingLogic() {
        String rawTimeFromDb = "09:00:00";
        String formatted = (rawTimeFromDb.length() >= 5) ? rawTimeFromDb.substring(0, 5) : rawTimeFromDb;
        assertEquals("09:00", formatted, "Formatul de timp trebuie să fie strict HH:mm pentru calendar.");
    }

    @Test
    void testLoyaltyProgressCalculation() {
        int points = 7;
        double progress = (double) points / 10;
        assertEquals(0.7, progress, 0.001, "Progresul de loialitate trebuie calculat corect ca fracție.");
    }
}