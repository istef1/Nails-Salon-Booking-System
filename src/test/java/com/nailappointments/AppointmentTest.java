package com.nailappointments;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Testează automat fluxul logic al unei programări.
 * Verifică tranzițiile de stare și integritatea datelor între Client și Admin.
 *
 */
public class AppointmentTest {

    @Test
    void testAppointmentLifecycle() {
        String aiAdvice = AIService.analyzeHandAndSuggestStyle("client_hand_long.jpg");

        TimetableEntry request = new TimetableEntry(
                "2026-06-15",
                "14:00",
                AppointmentStatus.PENDING,
                "Andreea",
                "link_poza",
                "French Manicure",
                aiAdvice
        );

        assertEquals(AppointmentStatus.PENDING, request.getStatus(), "O programare nouă trebuie să fie PENDING.");
        assertEquals("Formă recomandată: Migdală (Elegante)", request.getAiSuggestion(), "Sugestia AI trebuie să corespundă input-ului.");

        TimetableEntry approved = new TimetableEntry(
                request.getDay(),
                request.getStartTime(),
                AppointmentStatus.CONFIRMED,
                request.getClientName(),
                "150",
                request.getKeywords(),
                request.getAiSuggestion()
        );

        assertEquals(AppointmentStatus.CONFIRMED, approved.getStatus(), "Statusul trebuie să devină CONFIRMED.");
        assertEquals("150", approved.getImagePath(), "Prețul (150 RON) trebuie să fie salvat în câmpul dedicat.");
        assertEquals("Andreea", approved.getClientName(), "Numele clientului trebuie să rămână neschimbat.");
    }

    @Test
    void testAdminFreeSlot() {
        TimetableEntry freeSlot = new TimetableEntry("2026-06-15", "16:00", AppointmentStatus.FREE, "Admin", "", "", "");

        assertEquals(AppointmentStatus.FREE, freeSlot.getStatus());
        assertEquals("Admin", freeSlot.getClientName(), "Sloturile libere create de Admin trebuie să aibă numele 'Admin'.");
    }
}