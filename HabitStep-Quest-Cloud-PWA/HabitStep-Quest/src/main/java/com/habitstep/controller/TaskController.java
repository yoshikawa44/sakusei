package com.habitstep.controller;

import com.habitstep.entity.Task;
import com.habitstep.entity.User;
import com.habitstep.service.TaskService;
import com.habitstep.service.UserService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/tasks")
public class TaskController {

    private final TaskService taskService;
    private final UserService userService;

    public TaskController(TaskService taskService, UserService userService) {
        this.taskService = taskService;
        this.userService = userService;
    }

    private User getLoginUser(UserDetails userDetails) {
        return userService.findByUserid(userDetails.getUsername());
    }

    @GetMapping
    public String showTaskList(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User user = getLoginUser(userDetails);
        int streakCount = taskService.getStreakCount(user.getId());
        List<Task> habitTasks = taskService.getHabitTasks(user.getId());
        List<Task> longTasks = taskService.getLongTasks(user.getId());
        List<Task> alertTasks = taskService.getAlertTasks(user.getId());

        long doneHabitCount = habitTasks.stream().filter(Task::isDoneToday).count();
        long remainingHabitCount = habitTasks.size() - doneHabitCount;
        int habitProgressPercent = habitTasks.isEmpty() ? 0 : (int) Math.round((doneHabitCount * 100.0) / habitTasks.size());

        // RPG パートナー進化＆ランクシステム
        String rankTitle;
        String partnerName;
        String partnerEmoji;
        String partnerStage;
        String partnerSpeech;
        int nextRankTarget;

        if (streakCount >= 30) {
            rankTitle = "Legend（宇宙神）";
            partnerName = "コスモ・フェニックス";
            partnerEmoji = "👑";
            partnerStage = "STAGE 6 / MAX";
            partnerSpeech = "30日以上の継続…もはや習慣は君の呼吸そのものだ！";
            nextRankTarget = 30;
        } else if (streakCount >= 14) {
            rankTitle = "Habit Master（達人）";
            partnerName = "天空のユニコーン・ナイト";
            partnerEmoji = "🦄";
            partnerStage = "STAGE 5 / 6";
            partnerSpeech = "2週間突破おめでとう！光の翼でどんな目標も飛び越えられるぞ！";
            nextRankTarget = 30;
        } else if (streakCount >= 7) {
            rankTitle = "Consistent（守護竜）";
            partnerName = "蒼炎のドラゴン";
            partnerEmoji = "🐉";
            partnerStage = "STAGE 4 / 6";
            partnerSpeech = "1週間の壁を超えたな！あと少しで天空のユニコーンへ進化できるぞ！";
            nextRankTarget = 14;
        } else if (streakCount >= 3) {
            rankTitle = "Challenger（剣士）";
            partnerName = "疾風のキツネ剣士";
            partnerEmoji = "🦊";
            partnerStage = "STAGE 3 / 6";
            partnerSpeech = "三日坊主を打ち破ったね！その調子で1週間を目指そう！";
            nextRankTarget = 7;
        } else if (streakCount >= 1) {
            rankTitle = "Starter（ひよっこ）";
            partnerName = "ひよっこ勇者ピヨ";
            partnerEmoji = "🐣";
            partnerStage = "STAGE 2 / 6";
            partnerSpeech = "タマゴから孵化したよ！今日も習慣をクリアして一緒に成長しよう！";
            nextRankTarget = 3;
        } else {
            rankTitle = "Beginner（タマゴ）";
            partnerName = "眠れる光のタマゴ";
            partnerEmoji = "🥚";
            partnerStage = "STAGE 1 / 6";
            partnerSpeech = "今日の習慣タスクをすべて達成すると、ボクがタマゴから生まれるよ！";
            nextRankTarget = 1;
        }

        // 時間帯に応じた動的アドバイス上書き（未完了が残っている場合）
        int hour = LocalTime.now().getHour();
        if (remainingHabitCount > 0 && !habitTasks.isEmpty()) {
            if (hour >= 21) {
                partnerSpeech = "⚠️ 夜のサボり魔が接近中！あと " + remainingHabitCount + " 件片付けて連続記録を守ろう！";
            } else if (remainingHabitCount == 1) {
                partnerSpeech = "🔥 リーチ！あと1つ完了すれば今日の完全制覇＆連続記録更新だ！";
            }
        } else if (!habitTasks.isEmpty() && remainingHabitCount == 0) {
            partnerSpeech = "🎉 本日のクエスト完全制覇！最高の一日になったね！";
        }

        int rankProgressPercent = (streakCount >= 30) ? 100 : Math.min(100, (int) Math.round((streakCount * 100.0) / nextRankTarget));
        int adventurerLevel = streakCount + 1;
        int totalXp = (streakCount * 100) + ((int) doneHabitCount * 25);

        // 直近7日間のアクティビティバー
        LocalDate today = LocalDate.now();
        List<Map<String, Object>> weeklyBars = new ArrayList<>();
        DateTimeFormatter dayFmt = DateTimeFormatter.ofPattern("E", Locale.JAPANESE);
        for (int i = 6; i >= 0; i--) {
            LocalDate d = today.minusDays(i);
            int daysAgoFromLastAchieved = -1;
            if (user.getLastAchievedDate() != null && !d.isAfter(user.getLastAchievedDate())) {
                daysAgoFromLastAchieved = (int) (user.getLastAchievedDate().toEpochDay() - d.toEpochDay());
            }
            boolean isActiveDay = (daysAgoFromLastAchieved >= 0 && daysAgoFromLastAchieved < streakCount);
            Map<String, Object> bar = new HashMap<>();
            bar.put("label", d.format(dayFmt));
            bar.put("active", isActiveDay);
            bar.put("isToday", d.equals(today));
            weeklyBars.add(bar);
        }

        String formattedToday = today.format(DateTimeFormatter.ofPattern("yyyy年M月d日 (E)", Locale.JAPANESE));

        model.addAttribute("userid", user.getUserid());
        model.addAttribute("formattedToday", formattedToday);
        model.addAttribute("streakCount", streakCount);
        model.addAttribute("adventurerLevel", adventurerLevel);
        model.addAttribute("totalXp", totalXp);
        model.addAttribute("rankTitle", rankTitle);
        model.addAttribute("partnerName", partnerName);
        model.addAttribute("partnerEmoji", partnerEmoji);
        model.addAttribute("partnerStage", partnerStage);
        model.addAttribute("partnerSpeech", partnerSpeech);
        model.addAttribute("nextRankTarget", nextRankTarget);
        model.addAttribute("rankProgressPercent", rankProgressPercent);
        model.addAttribute("weeklyBars", weeklyBars);
        model.addAttribute("habitTasks", habitTasks);
        model.addAttribute("doneHabitCount", doneHabitCount);
        model.addAttribute("remainingHabitCount", remainingHabitCount);
        model.addAttribute("habitProgressPercent", habitProgressPercent);
        model.addAttribute("longTasks", longTasks);
        model.addAttribute("alertTasks", alertTasks);
        return "tasks";
    }

    @GetMapping("/new")
    public String showCreateForm(@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate deadline,
                                 @AuthenticationPrincipal UserDetails userDetails,
                                 Model model) {
        User user = getLoginUser(userDetails);
        Task task = new Task();
        if (deadline != null) {
            task.setType(Task.TYPE_LONG);
            task.setDeadline(deadline);
        } else {
            task.setType(Task.TYPE_HABIT);
        }
        model.addAttribute("userid", user.getUserid());
        model.addAttribute("task", task);
        model.addAttribute("isEdit", false);
        return "task-form";
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Integer id,
                               @AuthenticationPrincipal UserDetails userDetails,
                               Model model) {
        User user = getLoginUser(userDetails);
        Task task = taskService.findTask(id, user.getId());
        model.addAttribute("userid", user.getUserid());
        model.addAttribute("task", task);
        model.addAttribute("isEdit", true);
        return "task-form";
    }

    @PostMapping("/save")
    public String saveTask(@RequestParam(required = false) Integer id,
                           @RequestParam String taskName,
                           @RequestParam Integer type,
                           @RequestParam(required = false) String memo,
                           @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate deadline,
                           @AuthenticationPrincipal UserDetails userDetails,
                           RedirectAttributes redirectAttributes,
                           Model model) {
        User user = getLoginUser(userDetails);
        try {
            if (id == null) {
                taskService.createTask(user.getId(), taskName, type, memo, deadline);
                redirectAttributes.addFlashAttribute("soundEffect", "coin");
                redirectAttributes.addFlashAttribute("toastMessage", "✨ 新クエスト「" + taskName.trim() + "」を受注しました！");
            } else {
                taskService.updateTask(id, user.getId(), taskName, type, memo, deadline);
                redirectAttributes.addFlashAttribute("soundEffect", "coin");
                redirectAttributes.addFlashAttribute("toastMessage", "✏️ クエスト「" + taskName.trim() + "」を更新しました");
            }
            return "redirect:/tasks";
        } catch (IllegalArgumentException e) {
            Task task = new Task();
            task.setId(id);
            task.setTaskName(taskName);
            task.setType(type);
            task.setMemo(memo);
            task.setDeadline(deadline);
            model.addAttribute("userid", user.getUserid());
            model.addAttribute("task", task);
            model.addAttribute("isEdit", id != null);
            model.addAttribute("errorMessage", e.getMessage());
            return "task-form";
        }
    }

    @PostMapping("/{id}/delete")
    public String deleteTask(@PathVariable Integer id,
                             @AuthenticationPrincipal UserDetails userDetails,
                             RedirectAttributes redirectAttributes) {
        User user = getLoginUser(userDetails);
        Task task = taskService.findTask(id, user.getId());
        String name = task.getTaskName();
        taskService.deleteTask(id, user.getId());
        redirectAttributes.addFlashAttribute("toastMessage", "🗑️ タスク「" + name + "」を破棄しました");
        return "redirect:/tasks";
    }

    @PostMapping("/{id}/complete")
    public String completeTask(@PathVariable Integer id,
                               @AuthenticationPrincipal UserDetails userDetails,
                               RedirectAttributes redirectAttributes) {
        User user = getLoginUser(userDetails);
        Task task = taskService.findTask(id, user.getId());
        if (task.getType() == Task.TYPE_HABIT) {
            boolean allCompletedNow = taskService.completeHabitTask(id, user.getId());
            if (allCompletedNow) {
                redirectAttributes.addFlashAttribute("celebrateStreak", true);
                redirectAttributes.addFlashAttribute("soundEffect", "levelup");
                redirectAttributes.addFlashAttribute("toastMessage", "🎊 LEVEL UP!! 本日の習慣を全件制覇！連続達成ストリークが加算されました！");
            } else {
                redirectAttributes.addFlashAttribute("soundEffect", "coin");
                redirectAttributes.addFlashAttribute("toastMessage", "⚔️ 「" + task.getTaskName() + "」を達成！（+25 XP）");
            }
        } else {
            String name = task.getTaskName();
            int xp = task.getBossRewardXp();
            taskService.completeLongTask(id, user.getId());
            redirectAttributes.addFlashAttribute("celebrateStreak", true);
            redirectAttributes.addFlashAttribute("soundEffect", "boss");
            redirectAttributes.addFlashAttribute("toastMessage", "🏆 BOSS DEFEATED!! 長期目標「" + name + "」を討伐！（+" + xp + " XP）");
        }
        return "redirect:/tasks";
    }

    @PostMapping("/{id}/uncomplete")
    public String uncompleteTask(@PathVariable Integer id,
                                 @AuthenticationPrincipal UserDetails userDetails,
                                 RedirectAttributes redirectAttributes) {
        User user = getLoginUser(userDetails);
        Task task = taskService.findTask(id, user.getId());
        taskService.uncompleteHabitTask(id, user.getId());
        redirectAttributes.addFlashAttribute("toastMessage", "↩️ 「" + task.getTaskName() + "」を未完了に戻しました");
        return "redirect:/tasks";
    }

    @GetMapping("/calendar")
    public String showCalendar(@RequestParam(required = false) Integer year,
                               @RequestParam(required = false) Integer month,
                               @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate selectedDate,
                               @AuthenticationPrincipal UserDetails userDetails,
                               Model model) {
        User user = getLoginUser(userDetails);
        LocalDate today = LocalDate.now();
        int y = (year != null) ? year : today.getYear();
        int m = (month != null) ? month : today.getMonthValue();
        YearMonth ym = YearMonth.of(y, m);

        YearMonth prevYm = ym.minusMonths(1);
        YearMonth nextYm = ym.plusMonths(1);

        List<Task> monthTasks = taskService.getTasksByMonth(user.getId(), y, m);
        Map<Integer, List<Task>> tasksByDayMap = monthTasks.stream()
                .collect(Collectors.groupingBy(t -> t.getDeadline().getDayOfMonth()));

        List<List<LocalDate>> weeks = new ArrayList<>();
        LocalDate firstDay = ym.atDay(1);
        int startOffset = firstDay.getDayOfWeek().getValue() % 7;
        LocalDate cursor = firstDay.minusDays(startOffset);
        while (weeks.size() < 6) {
            List<LocalDate> week = new ArrayList<>();
            for (int i = 0; i < 7; i++) {
                week.add(cursor);
                cursor = cursor.plusDays(1);
            }
            weeks.add(week);
            if (cursor.getMonthValue() != m && cursor.isAfter(ym.atEndOfMonth())) {
                break;
            }
        }

        LocalDate activeDate = (selectedDate != null) ? selectedDate : today;
        List<Task> dayTasks = taskService.getTasksByDate(user.getId(), activeDate);

        model.addAttribute("userid", user.getUserid());
        model.addAttribute("year", y);
        model.addAttribute("month", m);
        model.addAttribute("prevYear", prevYm.getYear());
        model.addAttribute("prevMonth", prevYm.getMonthValue());
        model.addAttribute("nextYear", nextYm.getYear());
        model.addAttribute("nextMonth", nextYm.getMonthValue());
        model.addAttribute("today", today);
        model.addAttribute("weeks", weeks);
        model.addAttribute("tasksByDayMap", tasksByDayMap);
        model.addAttribute("selectedDate", activeDate);
        model.addAttribute("dayTasks", dayTasks);
        return "calendar";
    }

    @GetMapping("/export.csv")
    public ResponseEntity<byte[]> exportCsv(@AuthenticationPrincipal UserDetails userDetails) {
        User user = getLoginUser(userDetails);
        List<Task> habits = taskService.getHabitTasks(user.getId());
        List<Task> longs = taskService.getLongTasks(user.getId());

        StringBuilder sb = new StringBuilder();
        sb.append("\uFEFF");
        sb.append("種別,タスク名,期限,本日完了状況,メモ\n");

        for (Task t : habits) {
            sb.append("習慣タスク,")
              .append(escapeCsv(t.getTaskName())).append(",")
              .append("毎日,")
              .append(t.isDoneToday() ? "完了" : "未完了").append(",")
              .append(escapeCsv(t.getMemo())).append("\n");
        }
        for (Task t : longs) {
            sb.append("長期タスク,")
              .append(escapeCsv(t.getTaskName())).append(",")
              .append(t.getDeadline() != null ? t.getDeadline().toString() : "").append(",")
              .append("進行中,")
              .append(escapeCsv(t.getMemo())).append("\n");
        }

        byte[] bytes = sb.toString().getBytes(StandardCharsets.UTF_8);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=habitstep_quest_" + LocalDate.now() + ".csv")
                .contentType(new MediaType("text", "csv", StandardCharsets.UTF_8))
                .body(bytes);
    }

    private String escapeCsv(String val) {
        if (val == null) return "";
        String escaped = val.replace("\"", "\"\"").replace("\r", " ").replace("\n", " ");
        return "\"" + escaped + "\"";
    }
}
