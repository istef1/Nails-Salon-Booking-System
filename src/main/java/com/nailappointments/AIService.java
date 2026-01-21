package com.nailappointments;

import java.awt.Desktop;
import java.net.URI;

public class AIService {

    public static String getPinterestLink(String keywords) {
        if (keywords == null || keywords.isEmpty()) keywords = "nails aesthetic";
        String encodedKeywords = keywords.trim().replace(" ", "%20");
        return "https://ro.pinterest.com/search/pins/?q=nails%20" + encodedKeywords;
    }

    public static void openPinterestInBrowser(String keywords) {
        try {
            String url = getPinterestLink(keywords);
            if (Desktop.isDesktopSupported()) {
                Desktop.getDesktop().browse(new URI(url));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static String analyzeHandAndSuggestStyle(String imagePath) {
        if (imagePath == null || imagePath.isEmpty()) return "Formă recomandată: Ovală (Naturală)";
        String path = imagePath.toLowerCase();
        if (path.contains("long") || path.contains("slim")) return "Formă recomandată: Migdală (Elegante)";
        if (path.contains("short") || path.contains("wide")) return "Formă recomandată: Pătrată (Sport)";
        return "Formă recomandată: Balerină (Modern)";
    }
}