package com.habitstep.service;

import com.habitstep.entity.Task;
import com.habitstep.repository.TaskRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

@Service
public class TaskService {

    private final TaskRepository taskRepository;
    private final StreakService streakService;

    public TaskService(TaskRepository taskRepository, StreakService streakService) {
        this.taskRepository = taskRepository;
        this.streakService = streakService;
    }

    public List<Task> getHabitTasks(Integer userId) {
        return taskRepository.findHabitTasks(userId);
    }

    public List<Task> getLongTasks(Integer userId) {
        return taskRepository.findLongTasks(userId);
    }

    public List<Task> getAlertTasks(Integer userId) {
        return taskRepository.findAlertTasks(userId, LocalDate.now().plusDays(7));
    }

    public int getStreakCount(Integer userId) {
        return streakService.refreshForDisplay(userId);
    }

    public List<Task> getTasksByMonth(Integer userId, int year, int month) {
        YearMonth ym = YearMonth.of(year, month);
        return taskRepository.findLongInMonth(userId, ym.atDay(1), ym.atEndOfMonth());
    }

    public List<Task> getTasksByDate(Integer userId, LocalDate date) {
        return taskRepository.findLongByDate(userId, date);
    }

    public Task findTask(Integer id, Integer userId) {
        return taskRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new IllegalArgumentException("指定されたタスクが見つかりません。"));
    }

    @Transactional
    public void createTask(Integer userId, String taskName, Integer type, String memo, LocalDate deadline) {
        validateTask(taskName, type, deadline);
        Task task = new Task();
        task.setUserId(userId);
        task.setTaskName(taskName.trim());
        task.setType(type);
        task.setMemo(memo != null ? memo.trim() : null);
        task.setDeadline(type == Task.TYPE_LONG ? deadline : null);
        taskRepository.save(task);
        if (type == Task.TYPE_HABIT) {
            streakService.recalc(userId);
        }
    }

    @Transactional
    public void updateTask(Integer id, Integer userId, String taskName, Integer type, String memo, LocalDate deadline) {
        validateTask(taskName, type, deadline);
        Task task = findTask(id, userId);
        task.setTaskName(taskName.trim());
        task.setType(type);
        task.setMemo(memo != null ? memo.trim() : null);
        task.setDeadline(type == Task.TYPE_LONG ? deadline : null);
        if (type == Task.TYPE_LONG) {
            task.setLastDoneDate(null);
        }
        taskRepository.save(task);
        streakService.recalc(userId);
    }

    @Transactional
    public void deleteTask(Integer id, Integer userId) {
        Task task = findTask(id, userId);
        int type = task.getType();
        taskRepository.deleteById(task.getId());
        if (type == Task.TYPE_HABIT) {
            streakService.recalc(userId);
        }
    }

    @Transactional
    public boolean completeHabitTask(Integer id, Integer userId) {
        Task task = findTask(id, userId);
        if (task.getType() == Task.TYPE_HABIT) {
            task.setLastDoneDate(LocalDate.now());
            taskRepository.save(task);
            return streakService.addIfAllDone(userId);
        }
        return false;
    }

    @Transactional
    public void completeLongTask(Integer id, Integer userId) {
        Task task = findTask(id, userId);
        if (task.getType() == Task.TYPE_LONG) {
            taskRepository.deleteById(task.getId());
        }
    }

    @Transactional
    public void uncompleteHabitTask(Integer id, Integer userId) {
        Task task = findTask(id, userId);
        if (task.getType() == Task.TYPE_HABIT) {
            task.setLastDoneDate(null);
            taskRepository.save(task);
            streakService.cancelIfNotAllDone(userId);
        }
    }

    private void validateTask(String taskName, Integer type, LocalDate deadline) {
        if (taskName == null || taskName.isBlank()) {
            throw new IllegalArgumentException("タスク名を入力してください。");
        }
        if (taskName.trim().length() > 30) {
            throw new IllegalArgumentException("タスク名は30文字以内で入力してください。");
        }
        if (type == null || (type != Task.TYPE_HABIT && type != Task.TYPE_LONG)) {
            throw new IllegalArgumentException("タスクの種類を選択してください。");
        }
        if (type == Task.TYPE_LONG && deadline == null) {
            throw new IllegalArgumentException("長期タスクは完了期限を指定してください。");
        }
    }
}
