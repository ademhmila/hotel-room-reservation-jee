package com.hotel.reservation.service;

import jakarta.ejb.Singleton;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.concurrent.ConcurrentLinkedDeque;

@Singleton
public class NotificationHubBean {

    public static final String STANDARD_CHECKOUT_TIME = "11:00";
    public static final String STANDARD_CHECKIN_TIME = "14:00";

    private final Deque<String> housekeepingNotifications = new ConcurrentLinkedDeque<>();
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("HH:mm:ss");

    public void notifyHousekeeping(String roomNumber, String message) {
        String entry = "[" + LocalDateTime.now().format(FMT) + "] Room " + roomNumber + " — " + message;
        housekeepingNotifications.addFirst(entry);
        while (housekeepingNotifications.size() > 30) {
            housekeepingNotifications.removeLast();
        }
    }

    public List<String> getRecentNotifications() {
        return new ArrayList<>(housekeepingNotifications);
    }
}