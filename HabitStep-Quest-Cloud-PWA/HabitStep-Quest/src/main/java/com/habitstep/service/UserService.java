package com.habitstep.service;

import com.habitstep.entity.Question;
import com.habitstep.entity.Task;
import com.habitstep.entity.User;
import com.habitstep.repository.QuestionRepository;
import com.habitstep.repository.TaskRepository;
import com.habitstep.repository.UserRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class UserService implements UserDetailsService {

    private final UserRepository userRepository;
    private final QuestionRepository questionRepository;
    private final TaskRepository taskRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository,
                       QuestionRepository questionRepository,
                       TaskRepository taskRepository,
                       PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.questionRepository = questionRepository;
        this.taskRepository = taskRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public UserDetails loadUserByUsername(String userid) throws UsernameNotFoundException {
        User user = userRepository.findByUserid(userid)
                .orElseThrow(() -> new UsernameNotFoundException("ユーザーが見つかりません: " + userid));
        return org.springframework.security.core.userdetails.User.builder()
                .username(user.getUserid())
                .password(user.getPassword())
                .roles("USER")
                .build();
    }

    public List<Question> getAllQuestions() {
        return questionRepository.findAll();
    }

    public User findByUserid(String userid) {
        return userRepository.findByUserid(userid)
                .orElseThrow(() -> new IllegalArgumentException("ユーザーが存在しません"));
    }

    @Transactional
    public void register(String userid, String rawPassword, Integer questionId, String rawAnswer, boolean seedSamples) {
        if (userid == null || userid.isBlank() || !userid.matches("^[a-zA-Z0-9]{1,15}$")) {
            throw new IllegalArgumentException("ユーザーIDは半角英数字1〜15文字で入力してください。");
        }
        if (userRepository.existsByUserid(userid)) {
            throw new IllegalArgumentException("このユーザーIDは既に使用されています。別のIDをお試しください。");
        }
        if (rawPassword == null || rawPassword.length() < 4) {
            throw new IllegalArgumentException("パスワードは4文字以上で入力してください。");
        }
        if (questionId == null || rawAnswer == null || rawAnswer.isBlank()) {
            throw new IllegalArgumentException("秘密の質問と回答を入力してください。");
        }

        User user = new User();
        user.setUserid(userid);
        user.setPassword(passwordEncoder.encode(rawPassword));
        user.setQuestionId(questionId);
        user.setQuestionAnswer(passwordEncoder.encode(rawAnswer.trim()));
        user.setStreakCount(0);
        User saved = userRepository.save(user);

        if (seedSamples) {
            createStarterTasks(saved.getId());
        }
    }

    private void createStarterTasks(Integer userId) {
        Task h1 = new Task();
        h1.setUserId(userId);
        h1.setTaskName("朝のストレッチ＆水分補給");
        h1.setType(Task.TYPE_HABIT);
        h1.setMemo("起きてすぐコップ1杯の水を飲み、5分間の軽めのストレッチを行う");
        taskRepository.save(h1);

        Task h2 = new Task();
        h2.setUserId(userId);
        h2.setTaskName("技術書・資格の学習（30分）");
        h2.setType(Task.TYPE_HABIT);
        h2.setMemo("毎日少しずつでも継続してインプットする");
        taskRepository.save(h2);

        Task l1 = new Task();
        l1.setUserId(userId);
        l1.setTaskName("進級制作プレゼン資料の完成");
        l1.setType(Task.TYPE_LONG);
        l1.setMemo("デモ動画の収録とスライドの最終チェックを行う");
        l1.setDeadline(LocalDate.now().plusDays(4));
        taskRepository.save(l1);
    }

    public boolean verifyIdentity(String userid, Integer questionId, String rawAnswer) {
        Optional<User> opt = userRepository.findByUserid(userid);
        if (opt.isEmpty()) return false;
        User user = opt.get();
        return user.getQuestionId().equals(questionId)
                && passwordEncoder.matches(rawAnswer.trim(), user.getQuestionAnswer());
    }

    @Transactional
    public void updatePassword(String userid, String newPassword) {
        if (newPassword == null || newPassword.length() < 4) {
            throw new IllegalArgumentException("新しいパスワードは4文字以上で入力してください。");
        }
        User user = userRepository.findByUserid(userid)
                .orElseThrow(() -> new IllegalArgumentException("ユーザーが見つかりません。"));
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
    }
}
