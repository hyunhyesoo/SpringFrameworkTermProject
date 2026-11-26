package kr.ac.kopo.hhs.todaysdessert.config;

import kr.ac.kopo.hhs.todaysdessert.domain.Member;
import kr.ac.kopo.hhs.todaysdessert.service.MemberService;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
public class GlobalMemberAdvice {

    private final MemberService memberService;

    public GlobalMemberAdvice(MemberService memberService) {
        this.memberService = memberService;
    }

    @ModelAttribute
    public void addLoginMemberToModel(Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated() && !"anonymousUser".equals(auth.getPrincipal())) {
            String username = auth.getName();
            Member loginMember = memberService.findByUsername(username).orElse(null);
            if (loginMember != null) {
                model.addAttribute("loginMember", loginMember);
            }
        }
    }
}
