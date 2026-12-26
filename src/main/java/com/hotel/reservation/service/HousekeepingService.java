package com.hotel.reservation.service;

import com.hotel.reservation.model.*;
import com.hotel.reservation.repository.CleaningTaskRepository;
import com.hotel.reservation.repository.RoomRepository;
import com.hotel.reservation.repository.UserRepository;
import jakarta.ejb.Stateless;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.time.LocalDateTime;
import java.util.List;

@Stateless
public class HousekeepingService {

    @Inject
    private CleaningTaskRepository cleaningTaskRepository;

    @Inject
    private RoomRepository roomRepository;

    @Inject
    private UserRepository userRepository;

    @Inject
    private NotificationHubBean notificationHub;

    public List<CleaningTask> listActiveTasks() {
        return cleaningTaskRepository.findActiveTasks();
    }

    public List<CleaningTask> listRecentCompleted() {
        return cleaningTaskRepository.findRecentCompleted();
    }

    @Transactional
    public CleaningTask claimTask(Long taskId, Long housekeeperUserId) {
        CleaningTask task = cleaningTaskRepository.findById(taskId)
                .orElseThrow(() -> new BookingException("Cleaning task not found.", 404));

        if (task.getStatus() != CleaningTaskStatus.PENDING) {
            throw new BookingException("Task is already claimed or completed.", 409);
        }

        User cleaner = userRepository.findById(housekeeperUserId)
                .orElseThrow(() -> new BookingException("Housekeeper user not found.", 404));

        task.setAssignedTo(cleaner);
        task.setStatus(CleaningTaskStatus.IN_PROGRESS);
        task.setClaimedAt(LocalDateTime.now());

        Room room = task.getRoom();
        room.setHousekeepingStatus(HousekeepingStatus.CLEANING);
        roomRepository.save(room);

        return cleaningTaskRepository.save(task);
    }

    @Transactional
    public CleaningTask completeTask(Long taskId, Long housekeeperUserId) {
        CleaningTask task = cleaningTaskRepository.findById(taskId)
                .orElseThrow(() -> new BookingException("Cleaning task not found.", 404));

        if (task.getStatus() != CleaningTaskStatus.IN_PROGRESS) {
            throw new BookingException("Task must be IN_PROGRESS before completing.", 409);
        }

        if (task.getAssignedTo() != null && !task.getAssignedTo().getId().equals(housekeeperUserId)) {
            throw new BookingException("Only the assigned housekeeper can complete this task.", 403);
        }

        task.setStatus(CleaningTaskStatus.COMPLETED);
        task.setCompletedAt(LocalDateTime.now());

        Room room = task.getRoom();
        room.setHousekeepingStatus(HousekeepingStatus.READY);
        roomRepository.save(room);

        notificationHub.notifyHousekeeping(room.getRoomNumber(), "Marked READY for check-in.");

        return cleaningTaskRepository.save(task);
    }
}