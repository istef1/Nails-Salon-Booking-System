package com.nailappoiments;

public class AIService {
    public static String getPinterestLink(String keywords) {
        // Generează un link de căutare Pinterest bazat pe keywords
        String query = keywords.replace(" ", "%20");
        return "https://ro.pinterest.com/search/pins/?q=nails%20" + query;
    }
}