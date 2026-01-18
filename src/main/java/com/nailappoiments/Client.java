package com.nailappoiments;
import java.io.Serializable;

public class Client implements Serializable {
    private String name;
    private String phone;
    private int appointmentCount;

    public Client(String name, String phone) {
        this.name = name;
        this.phone = phone;
        this.appointmentCount = 0;
    }


    public String getName() { return name; }
    public String getPhone() { return phone; }
    public int getAppointmentCount() { return appointmentCount; }
    public void setAppointmentCount(int count) { this.appointmentCount = count; }
    public void setName(String name) { this.name = name; }
    public void setPhone(String phone) { this.phone = phone; }
}