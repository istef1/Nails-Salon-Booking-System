package com.nailappointments;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Testează modelele de date și stocarea prețurilor.
 */
public class TimetableEntryTest {

    @Test
    void testPriceAndStatusIntegrity() {
        TimetableEntry e = new TimetableEntry(
                "2026-05-20", "10:00", AppointmentStatus.CONFIRMED,
                "Maria", "150", "French Tips", "Oval"
        );

        assertEquals("150", e.getImagePath(), "Prețul trebuie să fie salvat corect.");
        assertEquals(AppointmentStatus.CONFIRMED, e.getStatus(), "Statusul trebuie să fie CONFIRMED.");
        assertEquals("Maria", e.getClientName());
    }
}