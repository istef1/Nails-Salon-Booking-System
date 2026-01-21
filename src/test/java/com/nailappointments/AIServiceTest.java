package com.nailappointments;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Teste automate pentru validarea diversității recomandărilor AI.
 *
 */
public class AIServiceTest {

    @Test
    void testRecommendationDifferentiation() {
        String thinHand = AIService.analyzeHandAndSuggestStyle("photo_long_thin.jpg");
        assertEquals("Formă recomandată: Migdală (Elegante)", thinHand, "Pentru degete subțiri ar trebui să recomande Migdală.");

        String regularHand = AIService.analyzeHandAndSuggestStyle("normal_hand.png");
        assertEquals("Formă recomandată: Balerină (Modern)", regularHand, "Pentru mâini obișnuite ar trebui să recomande Pătrată Sport.");
    }

    @Test
    void testPinterestSearchEncoding() {
        String complexSearch = AIService.getPinterestLink("french manicure glitter");
        assertTrue(complexSearch.contains("french%20manicure%20glitter"), "Spațiile trebuie înlocuite cu %20 pentru URL-uri valide.");
    }

    @Test
    void testNullSafety() {
        String result = AIService.analyzeHandAndSuggestStyle(null);
        assertNotNull(result, "Metoda nu trebuie să returneze null chiar dacă calea imaginii este invalidă.");
        assertTrue(result.contains("Formă recomandată: Ovală (Naturală"), "Trebuie să returneze o formă default la eroare.");
    }
}