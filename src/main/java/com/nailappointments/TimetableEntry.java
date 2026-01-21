package com.nailappointments;

/**
 * Reprezintă o intrare individuală în calendarul de programări.
 * Această clasă încapsulează toate informațiile despre un slot orar, inclusiv datele clientului,
 * starea programării, sugestiile AI și detaliile estetice (keywords).
 *
 */
public class TimetableEntry {
    /** Data programării în format String (ex: yyyy-MM-dd). */
    private String day;

    /** Ora de început a programării (ex: HH:mm). */
    private String startTime;

    /** Numele clientului asociat acestui slot. */
    private String clientName;

    /** * Calea către imaginea de referință sau prețul serviciului (după confirmare).
     *
     */
    private String imagePath;

    /** Cuvintele cheie descrise de client pentru modelul dorit. */
    private String keywords;

    /** Recomandarea generată de asistentul AI pe baza formei mâinii. */
    private String aiSuggestion;

    /** Statusul curent al slotului (FREE, PENDING, CONFIRMED, CLOSED). */
    private AppointmentStatus status;

    /**
     * Construiește o nouă intrare pentru calendar cu toate detaliile necesare.
     * * @param day Data programării.
     * @param startTime Ora de începere.
     * @param status Starea inițială a programării.
     * @param clientName Numele persoanei care a rezervat slotul.
     * @param imagePath Calea imaginii sau prețul (dacă este cazul).
     * @param keywords Descrierea stilului dorit.
     * @param aiSuggestion Sugestia oferită de modulul AI.
     */
    public TimetableEntry(String day, String startTime, AppointmentStatus status, String clientName, String imagePath, String keywords, String aiSuggestion) {
        this.day = day;
        this.startTime = startTime;
        this.status = status;
        this.clientName = clientName;
        this.imagePath = imagePath;
        this.keywords = keywords;
        this.aiSuggestion = aiSuggestion;
    }

    /**
     * @return Data programării.
     */
    public String getDay() { return day; }

    /**
     * @return Ora de început a slotului.
     */
    public String getStartTime() { return startTime; }

    /**
     * @return Statusul curent (ex: CONFIRMED).
     */
    public AppointmentStatus getStatus() { return status; }

    /**
     * @return Numele clientului.
     */
    public String getClientName() { return clientName; }

    /**
     * @return Cuvintele cheie pentru design.
     */
    public String getKeywords() { return keywords; }

    /**
     * @return Sugestia stocată de la analiza AI.
     */
    public String getAiSuggestion() { return aiSuggestion; }

    /**
     * Returnează calea imaginii sau prețul stabilit.
     * Asigură că nu se returnează null pentru a evita erori în UI.
     * * @return Un String reprezentând calea/prețul, sau un String gol dacă este null.
     */
    public String getImagePath() {
        return imagePath != null ? imagePath : "";
    }
}