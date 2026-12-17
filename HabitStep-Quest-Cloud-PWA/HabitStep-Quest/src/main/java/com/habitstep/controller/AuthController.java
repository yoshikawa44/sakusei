package com.habitstep.controller;

import com.habitstep.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/")
    public String root() {
        return "redirect:/tasks";
    }

    @GetMapping("/login")
    public String showLogin(Model model, @org.springframework.beans.factory.annotation.Value("${demo.enabled:true}") boolean demo) {
        model.addAttribute("showDemo", demo);
        return "login";
    }

    @GetMapping("/register")
    public String showRegister(Model model) {
        model.addAttribute("questions", userService.getAllQuestions());
        return "register";
    }

    @PostMapping("/register")
    public String register(@RequestParam String userid,
                           @RequestParam String password,
                           @RequestParam Integer questionId,
                           @RequestParam String questionAnswer,
                           @RequestParam(defaultValue = "false") boolean seedSamples,
                           Model model,
                           RedirectAttributes redirectAttributes) {
        try {
            userService.register(userid, password, questionId, questionAnswer, seedSamples);
            redirectAttributes.addFlashAttribute("successMessage", "冒険者アカウントを作成しました！設定したID・パスワードでログインしてください。");
            return "redirect:/login";
        } catch (IllegalArgumentException e) {
            model.addAttribute("errorMessage", e.getMessage());
            model.addAttribute("userid", userid);
            model.addAttribute("questionId", questionId);
            model.addAttribute("questions", userService.getAllQuestions());
            return "register";
        }
    }
}
