package com.hotel.reservation.service;

import jakarta.ejb.ApplicationException;

@ApplicationException(rollback = true)
public class BookingException extends RuntimeException {

    private final int statusCode;

    public BookingException(String message, int statusCode) {
        super(message);
        this.statusCode = statusCode;
    }

    public int getStatusCode() {
        return statusCode;
    }
}