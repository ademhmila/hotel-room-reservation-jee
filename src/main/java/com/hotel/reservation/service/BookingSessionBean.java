package com.hotel.reservation.service;

import jakarta.enterprise.context.SessionScoped;
import java.io.Serializable;
import java.time.LocalDate;

@SessionScoped
public class BookingSessionBean implements Serializable {

    private LocalDate lastCheckIn;
    private LocalDate lastCheckOut;
    private int lastGuestsCount = 1;

    public void rememberSearch(LocalDate checkIn, LocalDate checkOut, int guestsCount) {
        this.lastCheckIn = checkIn;
        this.lastCheckOut = checkOut;
        this.lastGuestsCount = guestsCount;
    }

    public LocalDate getLastCheckIn() { return lastCheckIn; }
    public LocalDate getLastCheckOut() { return lastCheckOut; }
    public int getLastGuestsCount() { return lastGuestsCount; }
}