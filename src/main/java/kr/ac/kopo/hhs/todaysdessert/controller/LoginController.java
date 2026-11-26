package kr.ac.kopo.hhs.todaysdessert.controller;

import kr.ac.kopo.hhs.todaysdessert.service.MemberService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class LoginController {

    private final MemberService memberService;

    public LoginController(MemberService memberService) {
        this.memberService = memberService;
    }

    @GetMapping("/login")
    public String loginForm(@RequestParam(value = "signup", required = false) String signup, Model model) {
        if (signup != null) {
            model.addAttribute("successMsg", "회원가입이 완료되었습니다. 로그인해 주세요!");
        }
        return "login";
    }

    @GetMapping("/loginfailed")
    public String loginFailed(Model model) {
        model.addAttribute("errorMsg", "아이디 또는 비밀번호가 일치하지 않습니다.");
        return "login";
    }

    @GetMapping("/signup")
    public String signupForm() {
        return "signup";
    }

    @PostMapping("/signup")
    public String register(
            @RequestParam("username") String username,
            @RequestParam("password") String password,
            @RequestParam("nickname") String nickname,
            Model model) {
        try {
            if (username.trim().isEmpty() || password.trim().isEmpty() || nickname.trim().isEmpty()) {
                model.addAttribute("errorMsg", "모든 항목을 입력해 주세요.");
                return "signup";
            }
            memberService.registerMember(username.trim(), password.trim(), nickname.trim());
            return "redirect:/login?signup=success";
        } catch (IllegalArgumentException e) {
            model.addAttribute("errorMsg", e.getMessage());
            model.addAttribute("username", username);
            model.addAttribute("nickname", nickname);
            return "signup";
        }
    }
}
