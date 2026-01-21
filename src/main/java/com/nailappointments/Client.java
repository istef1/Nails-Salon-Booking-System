package com.nailappointments;

import java.io.Serializable;

/**
 * Reprezinta un client în sistemul de booking la Nail Salon din Timisoara
 * Aceasta clasă este utilizata pentru gestionarea profilului utilizatorului
 * si pentru monitorizarea numarului de vizite în cadrul sistemului de loialitate.
 * Implementeaza {@link Serializable} pentru a permite transferul de date.
 *
 */
public class Client implements Serializable {

    /** Numele unic de utilizator al clientului. */
    private String name;

    /** Numărul de telefon pentru contact. */
    private String phone;

    /** Numărul total de programări confirmate, utilizat pentru punctele de loialitate. */
    private int appointmentCount;

    /**
     * Construiește un obiect nou de tip Client.
     * * @param name Numele clientului (trebuie să fie unic în baza de date)
     * @param phone Numărul de telefon al clientului
     * @param appointmentCount Numărul inițial de vizite (de regulă 0 la înregistrare)
     */
    public Client(String name, String phone, int appointmentCount) {
        this.name = name;
        this.phone = phone;
        this.appointmentCount = appointmentCount;
    }

    /**
     * Returnează numele clientului
     * @return String reprezentând numele
     */
    public String getName() { return name; }

    /**
     * Returnează numărul de telefon al clientului
     * @return String reprezentând telefonul
     */
    public String getPhone() { return phone; }

    /**
     * Returnează numărul de programări confirmate ale clientului
     * Acest număr este utilizat pentru a calcula progresul în bara de loialitate
     * @return int reprezentând numărul de vizite
     */
    public int getAppointmentCount() { return appointmentCount; }

    /**
     * Actualizează numărul de programări. Utilizată după aprobarea unei noi vizite de către Admin
     * @param count Noul număr de vizite
     */
    public void setAppointmentCount(int count) { this.appointmentCount = count; }

    /**
     * Actualizează numele clientului
     * @param name Noul nume
     */
    public void setName(String name) { this.name = name; }

    /**
     * Actualizează numărul de telefon
     * @param phone Noul număr de telefon
     */
    public void setPhone(String phone) { this.phone = phone; }
}