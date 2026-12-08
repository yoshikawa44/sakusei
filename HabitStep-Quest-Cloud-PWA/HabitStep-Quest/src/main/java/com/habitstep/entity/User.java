package com.habitstep.entity;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "userid", nullable = false, unique = true, length = 15)
    private String userid;

    @Column(name = "password", nullable = false, length = 255)
    private String password;

    @Column(name = "question_id", nullable = false)
    private Integer questionId;

    @Column(name = "question_answer", nullable = false, length = 255)
    private String questionAnswer;

    @Column(name = "streak_count", nullable = false)
    private Integer streakCount = 0;

    @Column(name = "last_achieved_date")
    private LocalDate lastAchievedDate;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getUserid() { return userid; }
    public void setUserid(String userid) { this.userid = userid; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public Integer getQuestionId() { return questionId; }
    public void setQuestionId(Integer questionId) { this.questionId = questionId; }

    public String getQuestionAnswer() { return questionAnswer; }
    public void setQuestionAnswer(String questionAnswer) { this.questionAnswer = questionAnswer; }

    public Integer getStreakCount() { return streakCount; }
    public void setStreakCount(Integer streakCount) { this.streakCount = streakCount; }

    public LocalDate getLastAchievedDate() { return lastAchievedDate; }
    public void setLastAchievedDate(LocalDate lastAchievedDate) { this.lastAchievedDate = lastAchievedDate; }
}
