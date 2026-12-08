package com.habitstep.controller;

import com.habitstep.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class PasswordResetController {

    private final UserService userService;

    public PasswordResetController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/password-reset")
    public String showReset(Model model) {
        model.addAttribute("questions", userService.getAllQuestions());
        return "password-reset";
    }

    @PostMapping("/password-reset")
    public String resetPassword(@RequestParam String userid,
                                @RequestParam Integer questionId,
                                @RequestParam String questionAnswer,
                                @RequestParam String newPassword,
                                @RequestParam String confirmPassword,
                                Model model,
                                RedirectAttributes redirectAttributes) {
        if (!newPassword.equals(confirmPassword)) {
            model.addAttribute("errorMessage", "新しいパスワードと確認用パスワードが一致しません。");
            model.addAttribute("userid", userid);
            model.addAttribute("questionId", questionId);
            model.addAttribute("questions", userService.getAllQuestions());
            return "password-reset";
        }
        if (!userService.verifyIdentity(userid, questionId, questionAnswer)) {
            model.addAttribute("errorMessage", "ユーザーID、秘密の質問、または回答が登録内容と一致しません。");
            model.addAttribute("userid", userid);
            model.addAttribute("questionId", questionId);
            model.addAttribute("questions", userService.getAllQuestions());
            return "password-reset";
        }

        try {
            userService.updatePassword(userid, newPassword);
            redirectAttributes.addFlashAttribute("successMessage", "パスワードを再設定しました。新しいパスワードでログインしてください。");
            return "redirect:/login";
        } catch (IllegalArgumentException e) {
            model.addAttribute("errorMessage", e.getMessage());
            model.addAttribute("userid", userid);
            model.addAttribute("questionId", questionId);
            model.addAttribute("questions", userService.getAllQuestions());
            return "password-reset";
        }
    }
}
