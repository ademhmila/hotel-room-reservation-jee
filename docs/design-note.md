# Design Note — Hotel Room Reservation System (Project 6)
**Student:** Adem Hmila | **Platform:** Jakarta EE 11 (WildFly 36+)

## 1. The Problem
A guesthouse manages bookings by phone and paper notebooks, causing summer double bookings, pricing errors, and poor coordination between front-desk staff and housekeeping during same-day turnovers.

## 2. Users & Roles
- **Guest (Public, no login):** Searches available rooms by date range and guest count, creates a booking, views and cancels reservations using a confirmation code.
- **Staff (`STAFF`):** Views daily arrivals/departures, performs check-in (blocked if room is not `READY`), and performs check-out (automatically triggers housekeeping).
- **Housekeeping (`HOUSEKEEPING`):** Receives real-time in-app notifications for dirty rooms, claims cleaning tasks, and marks rooms `READY`.
- **Admin (`ADMIN`):** Manages room types, nightly rates, rooms, and staff/housekeeping user accounts.

## 3. User Stories
1. As a Guest, I can search available rooms for a date range and guest count so I only see free rooms.
2. As a Guest, I can book a room and receive a confirmation code with the exact total price (nights × rate).
3. As a Guest, I can look up or cancel my reservation using my confirmation code.
4. As Staff, I can check out a guest, which marks the room `DIRTY` and creates a `PENDING` cleaning task.
5. As Housekeeping, I can claim a pending cleaning task so no two cleaners work on the same room.
6. As Housekeeping, I can mark a claimed room `READY` so it becomes available for check-in.
7. As Staff, I am prevented from checking in a guest if the room is still `DIRTY` or `CLEANING`.
8. As Admin, I can create/edit room types, rooms, and user accounts.

## 4. ER Diagram (6 Entities)
`RoomType (1) ─── (*) Room (1) ─── (*) Reservation (*) ─── (1) Guest`
`Room (1) ─── (*) CleaningTask (*) ─── (0..1) User`

## 5. The Hard Part: Date-Range Overlap, Pricing & Turnovers
- **Half-open intervals:** A room is unavailable if `existing.checkInDate < requested.checkOutDate AND existing.checkOutDate > requested.checkInDate` (ignoring `CANCELLED` reservations). Same-day turnover (check-out on the 10th, check-in on the 10th) is legal.
- **Pricing:** `ChronoUnit.DAYS.between(checkInDate, checkOutDate) * nightlyRate` using `LocalDate` and `BigDecimal`.
- **Hotel Policy:** Standard check-out `11:00`, cleaning window `11:00–14:00`, standard check-in `14:00`.

## 6. Top Two Risks & Mitigations
1. **Concurrent Double Booking:** Two guests booking the last available room simultaneously. *Mitigation:* Acquire `LockModeType.PESSIMISTIC_WRITE` on the `Room` row inside `@Transactional` before checking overlap and persisting.
2. **Double-Claimed Cleaning Task:** Two housekeepers claiming the same dirty room simultaneously. *Mitigation:* Optimistic locking (`@Version`) on `CleaningTask` returning HTTP 409 on conflict.