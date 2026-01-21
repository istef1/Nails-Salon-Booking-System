package com.nailappointments;

import java.io.Serializable;
import java.util.*;

/**
 * Reprezintă o imagine de ansamblu (snapshot) a tuturor datelor din sistem la un moment dat.
 * Această clasă colectează listele de clienți și programări extrase din baza de date
 * pentru a fi procesate și afișate unitar în calendarul aplicației.
 * Implementează {@link Serializable} pentru a facilita stocarea sau transferul stării sistemului.
 *
 */
public class DataSnapshot implements Serializable {

    /** * Lista tuturor clienților înregistrați în salon.
     * Utilizată pentru verificări de cont și afișarea loialității.
     *
     */
    private final List<Client> clients = new ArrayList<>();

    /** * Lista tuturor intrărilor din calendar (sloturi libere, cereri sau confirmări).
     *
     */
    private final List<TimetableEntry> entries = new ArrayList<>();

    /**
     * Returnează lista de clienți conținută în acest snapshot.
     * @return {@link List} de obiecte {@link Client}.
     */
    public List<Client> getClients() {
        return clients;
    }

    /**
     * Returnează lista de programări și sloturi orare conținută în acest snapshot.
     * Această metodă este esențială pentru popularea grid-ului din ScheduleView.
     * @return {@link List} de obiecte {@link TimetableEntry}.
     */
    public List<TimetableEntry> getEntries() {
        return entries;
    }
}