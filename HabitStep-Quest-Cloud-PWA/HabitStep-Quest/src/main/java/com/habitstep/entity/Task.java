package com.habitstep.entity;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

@Entity
@Table(name = "task")
public class Task {

    public static final int TYPE_HABIT = 0;
    public static final int TYPE_LONG = 1;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "user_id", nullable = false)
    private Integer userId;

    @Column(name = "task_name", nullable = false, length = 30)
    private String taskName;

    @Column(name = "type", nullable = false)
    private Integer type; // 0=習慣タスク, 1=長期タスク

    @Column(name = "memo", length = 255)
    private String memo;

    @Column(name = "deadline")
    private LocalDate deadline;

    @Column(name = "last_done_date")
    private LocalDate lastDoneDate;

    public boolean isDoneToday() {
        return lastDoneDate != null && lastDoneDate.equals(LocalDate.now());
    }

    public Long getDaysRemaining() {
        if (deadline == null) return null;
        return ChronoUnit.DAYS.between(LocalDate.now(), deadline);
    }

    public String getDeadlineStatus() {
        Long days = getDaysRemaining();
        if (days == null) return "none";
        if (days < 0) return "overdue";
        if (days == 0) return "today";
        if (days <= 7) return "soon";
        return "normal";
    }

    public boolean isUrgent() {
        Long days = getDaysRemaining();
        return days != null && days <= 7;
    }

    // RPGボス危険度（★1〜5）
    public String getBossThreatStars() {
        Long days = getDaysRemaining();
        if (days == null) return "★★☆☆☆";
        if (days < 0) return "★★★★★（暴走中）";
        if (days <= 2) return "★★★★★";
        if (days <= 5) return "★★★★☆";
        if (days <= 10) return "★★★☆☆";
        return "★★☆☆☆";
    }

    // ボス討伐報酬XP
    public int getBossRewardXp() {
        Long days = getDaysRemaining();
        if (days == null) return 150;
        if (days <= 3) return 500;
        if (days <= 7) return 350;
        return 200;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public Integer getUserId() { return userId; }
    public void setUserId(Integer userId) { this.userId = userId; }

    public String getTaskName() { return taskName; }
    public void setTaskName(String taskName) { this.taskName = taskName; }

    public Integer getType() { return type; }
    public void setType(Integer type) { this.type = type; }

    public String getMemo() { return memo; }
    public void setMemo(String memo) { this.memo = memo; }

    public LocalDate getDeadline() { return deadline; }
    public void setDeadline(LocalDate deadline) { this.deadline = deadline; }

    public LocalDate getLastDoneDate() { return lastDoneDate; }
    public void setLastDoneDate(LocalDate lastDoneDate) { this.lastDoneDate = lastDoneDate; }
}
