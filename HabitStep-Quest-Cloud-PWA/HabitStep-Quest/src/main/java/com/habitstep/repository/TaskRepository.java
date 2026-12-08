package com.habitstep.repository;

import com.habitstep.entity.Task;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface TaskRepository extends JpaRepository<Task, Integer> {

    @Query("SELECT t FROM Task t WHERE t.userId = :userId AND t.type = 0 ORDER BY t.id ASC")
    List<Task> findHabitTasks(@Param("userId") Integer userId);

    @Query("SELECT t FROM Task t WHERE t.userId = :userId AND t.type = 1 ORDER BY t.deadline ASC, t.id ASC")
    List<Task> findLongTasks(@Param("userId") Integer userId);

    @Query("SELECT t FROM Task t WHERE t.userId = :userId AND t.type = 1 AND t.deadline <= :limitDate ORDER BY t.deadline ASC")
    List<Task> findAlertTasks(@Param("userId") Integer userId, @Param("limitDate") LocalDate limitDate);

    @Query("SELECT t FROM Task t WHERE t.userId = :userId AND t.type = 1 AND t.deadline >= :start AND t.deadline <= :end ORDER BY t.deadline ASC")
    List<Task> findLongInMonth(@Param("userId") Integer userId, @Param("start") LocalDate start, @Param("end") LocalDate end);

    @Query("SELECT t FROM Task t WHERE t.userId = :userId AND t.type = 1 AND t.deadline = :date ORDER BY t.id ASC")
    List<Task> findLongByDate(@Param("userId") Integer userId, @Param("date") LocalDate date);

    Optional<Task> findByIdAndUserId(Integer id, Integer userId);
}
