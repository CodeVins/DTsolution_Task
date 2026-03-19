package com.dtsolution.auth.controller;

import com.dtsolution.auth.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;

    // 루트 → 홈으로 리다이렉트
    @GetMapping("/")
    public String root() {
        return "redirect:/home";
    }

    // 로그인 화면
    @GetMapping("/login")
    public String loginPage(
            @RequestParam(value = "error", required = false) String error,
            @RequestParam(value = "expired", required = false) String expired,
            Model model) {

        if (error != null) {
            model.addAttribute("errorMsg", "아이디 또는 비밀번호가 올바르지 않습니다.");
        }
        if (expired != null) {
            model.addAttribute("errorMsg", "세션이 만료되었습니다. 다시 로그인해 주세요.");
        }
        return "login";
    }

    // 회원가입 화면
    @GetMapping("/register")
    public String registerPage() {
        return "register";
    }

    // 회원가입 처리
    @PostMapping("/register")
    public String register(
            @RequestParam String username,
            @RequestParam String email,
            @RequestParam String password,
            RedirectAttributes redirectAttributes) {
        try {
            userService.register(username, email, password);
            redirectAttributes.addFlashAttribute("successMsg", "회원가입이 완료되었습니다. 로그인해 주세요.");
            return "redirect:/login";
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMsg", e.getMessage());
            return "redirect:/register";
        }
    }

    // 홈 화면 (로그인 후)
    @GetMapping("/home")
    public String homePage(Authentication authentication, Model model) {
        model.addAttribute("username", authentication.getName());
        return "home";
    }

    // 로그아웃 완료 화면
    @GetMapping("/logout-complete")
    public String logoutComplete() {
        return "logout";
    }
}
