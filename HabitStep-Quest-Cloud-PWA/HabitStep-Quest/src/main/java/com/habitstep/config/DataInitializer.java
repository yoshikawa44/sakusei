package com.habitstep.config;

import com.habitstep.entity.Question;
import com.habitstep.entity.Task;
import com.habitstep.entity.User;
import com.habitstep.repository.QuestionRepository;
import com.habitstep.repository.TaskRepository;
import com.habitstep.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {

    @org.springframework.beans.factory.annotation.Value("${demo.enabled:true}")
    private boolean demoEnabled;
    private final QuestionRepository questionRepository;
    private final UserRepository userRepository;
    private final TaskRepository taskRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(QuestionRepository questionRepository,
                           UserRepository userRepository,
                           TaskRepository taskRepository,
                           PasswordEncoder passwordEncoder) {
        this.questionRepository = questionRepository;
        this.userRepository = userRepository;
        this.taskRepository = taskRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (questionRepository.count() == 0) {
            questionRepository.saveAll(List.of(
                new Question("好きな食べ物は？"),
                new Question("出身地は？"),
                new Question("初めて飼ったペットの名前は？"),
                new Question("通っていた小学校の名前は？"),
                new Question("一番好きな映画・本のタイトルは？")
            ));
        }

        // デモ用冒険者データ（Lv.14 目前！残り1件の習慣クリアで「蒼炎のドラゴン」から「天空のユニコーン」へ進化！）
        if (demoEnabled && !userRepository.existsByUserid("demo")) {
            Question firstQ = questionRepository.findAll().get(0);
            User demo = new User();
            demo.setUserid("demo");
            demo.setPassword(passwordEncoder.encode("demo1234"));
            demo.setQuestionId(firstQ.getId());
            demo.setQuestionAnswer(passwordEncoder.encode("カレー"));
            demo.setStreakCount(13);
            demo.setLastAchievedDate(LocalDate.now().minusDays(1));
            User savedDemo = userRepository.save(demo);

            // デモ用習慣タスク（2件完了・残り1件）
            Task t1 = new Task();
            t1.setUserId(savedDemo.getId());
            t1.setTaskName("朝のウォーキング＆深呼吸（15分）");
            t1.setType(Task.TYPE_HABIT);
            t1.setMemo("朝日を浴びて体内時計をリセットし、今日の最優先クエストを決める");
            t1.setLastDoneDate(LocalDate.now());
            taskRepository.save(t1);

            Task t2 = new Task();
            t2.setUserId(savedDemo.getId());
            t2.setTaskName("Java / Spring Boot 実装演習");
            t2.setType(Task.TYPE_HABIT);
            t2.setMemo("毎日1機能ずつ設計書通りに実装し、スキル経験値を獲得する");
            t2.setLastDoneDate(LocalDate.now());
            taskRepository.save(t2);

            Task t3 = new Task();
            t3.setUserId(savedDemo.getId());
            t3.setTaskName("就寝前の読書＆デジタルデトックス");
            t3.setType(Task.TYPE_HABIT);
            t3.setMemo("寝る30分前はスマホを置いて技術書を読む（これを達成で進化！）");
            taskRepository.save(t3);

            // デモ用長期クエスト（ボスモンスター）
            Task l1 = new Task();
            l1.setUserId(savedDemo.getId());
            l1.setTaskName("進級制作 最終発表スライド提出");
            l1.setType(Task.TYPE_LONG);
            l1.setMemo("画面キャプチャとシステム構成図を最新化してPDF出力する");
            l1.setDeadline(LocalDate.now().plusDays(2));
            taskRepository.save(l1);

            Task l2 = new Task();
            l2.setUserId(savedDemo.getId());
            l2.setTaskName("基本情報技術者試験 模擬試験受験");
            l2.setType(Task.TYPE_LONG);
            l2.setMemo("午前・午後問題を通しで解き、苦手分野を攻略する");
            l2.setDeadline(LocalDate.now().plusDays(6));
            taskRepository.save(l2);

            Task l3 = new Task();
            l3.setUserId(savedDemo.getId());
            l3.setTaskName("ポートフォリオサイト公開");
            l3.setType(Task.TYPE_LONG);
            l3.setMemo("HabitStep Questの制作背景・設計書・デモ動画を掲載する");
            l3.setDeadline(LocalDate.now().plusDays(18));
            taskRepository.save(l3);
        }
    }
}
