package com.habitstep.service;

import com.habitstep.entity.Task;
import com.habitstep.entity.User;
import com.habitstep.repository.TaskRepository;
import com.habitstep.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class StreakService {

    private final UserRepository userRepository;
    private final TaskRepository taskRepository;

    public StreakService(UserRepository userRepository, TaskRepository taskRepository) {
        this.userRepository = userRepository;
        this.taskRepository = taskRepository;
    }

    @Transactional
    public int refreshForDisplay(Integer userId) {
        User user = userRepository.findById(userId).orElseThrow();
        LocalDate today = LocalDate.now();
        LocalDate yesterday = today.minusDays(1);
        LocalDate last = user.getLastAchievedDate();

        if (last != null && last.isBefore(yesterday)) {
            user.setStreakCount(0);
            userRepository.save(user);
        }
        return user.getStreakCount();
    }

    @Transactional
    public boolean addIfAllDone(Integer userId) {
        List<Task> habits = taskRepository.findHabitTasks(userId);
        if (habits.isEmpty()) return false;

        boolean allDone = habits.stream().allMatch(Task::isDoneToday);
        if (!allDone) return false;

        User user = userRepository.findById(userId).orElseThrow();
        LocalDate today = LocalDate.now();
        if (today.equals(user.getLastAchievedDate())) {
            return false;
        }

        LocalDate yesterday = today.minusDays(1);
        if (yesterday.equals(user.getLastAchievedDate())) {
            user.setStreakCount(user.getStreakCount() + 1);
        } else {
            user.setStreakCount(1);
        }
        user.setLastAchievedDate(today);
        userRepository.save(user);
        return true;
    }

    @Transactional
    public void cancelIfNotAllDone(Integer userId) {
        User user = userRepository.findById(userId).orElseThrow();
        LocalDate today = LocalDate.now();
        if (today.equals(user.getLastAchievedDate())) {
            int newCount = Math.max(0, user.getStreakCount() - 1);
            user.setStreakCount(newCount);
            user.setLastAchievedDate(newCount > 0 ? today.minusDays(1) : null);
            userRepository.save(user);
        }
    }

    @Transactional
    public void recalc(Integer userId) {
        List<Task> habits = taskRepository.findHabitTasks(userId);
        if (habits.isEmpty()) {
            cancelIfNotAllDone(userId);
            return;
        }
        boolean allDone = habits.stream().allMatch(Task::isDoneToday);
        if (allDone) {
            addIfAllDone(userId);
        } else {
            cancelIfNotAllDone(userId);
        }
    }
}
