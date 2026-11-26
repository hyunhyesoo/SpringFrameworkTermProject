package kr.ac.kopo.hhs.todaysdessert.controller;

import kr.ac.kopo.hhs.todaysdessert.domain.Comment;
import kr.ac.kopo.hhs.todaysdessert.domain.Dessert;
import kr.ac.kopo.hhs.todaysdessert.domain.Favorite;
import kr.ac.kopo.hhs.todaysdessert.domain.Member;
import kr.ac.kopo.hhs.todaysdessert.repository.CommentJpaRepository;
import kr.ac.kopo.hhs.todaysdessert.repository.DessertJpaRepository;
import kr.ac.kopo.hhs.todaysdessert.repository.FavoriteRepository;
import kr.ac.kopo.hhs.todaysdessert.repository.MemberRepository;
import kr.ac.kopo.hhs.todaysdessert.service.MemberService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.format.DateTimeFormatter;
import java.util.*;

@RestController
@RequestMapping("/api/demo")
public class DemoPresentationController {

    private final MemberService memberService;
    private final MemberRepository memberRepository;
    private final DessertJpaRepository dessertJpaRepository;
    private final FavoriteRepository favoriteRepository;
    private final CommentJpaRepository commentJpaRepository;

    public DemoPresentationController(
            MemberService memberService,
            MemberRepository memberRepository,
            DessertJpaRepository dessertJpaRepository,
            FavoriteRepository favoriteRepository,
            CommentJpaRepository commentJpaRepository) {
        this.memberService = memberService;
        this.memberRepository = memberRepository;
        this.dessertJpaRepository = dessertJpaRepository;
        this.favoriteRepository = favoriteRepository;
        this.commentJpaRepository = commentJpaRepository;
    }

    @PostMapping("/auto-login")
    @org.springframework.transaction.annotation.Transactional
    public ResponseEntity<?> autoLoginForDemo(HttpServletRequest request) {
        String demoUsername = "hyesoo";
        String demoNickname = "혜수";

        Member member = memberService.findByUsername(demoUsername).orElseGet(() ->
                memberService.registerMember(demoUsername, "1234", demoNickname)
        );

        // 기존 DB에 '혜수(시연계정)'으로 저장되어 있었다면 '혜수'로 즉시 갱신
        if (!demoNickname.equals(member.getNickname())) {
            member.setNickname(demoNickname);
            memberRepository.save(member);
        }

        // 이전 프레젠테이션 테스트에서 쌓인 모든 시연용 중복 댓글들을 깨끗하게 삭제
        commentJpaRepository.deleteAll();

        // 군고구마 바스크 치즈케이크의 추천 기록도 초기화하여 시연 때마다 추천하기 클릭이 정상 작동하도록 보장
        dessertJpaRepository.findFirstByName("군고구마 바스크 치즈케이크").ifPresent(d -> {
            d.setLikedMemberIds("");
            if (d.getLikeCount() > 0) {
                d.setLikeCount(0);
            }
            dessertJpaRepository.save(d);
        });

        UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(
                member.getUsername(),
                null,
                Collections.singletonList(new SimpleGrantedAuthority(member.getRole()))
        );

        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(auth);
        SecurityContextHolder.setContext(context);

        HttpSession session = request.getSession(true);
        session.setAttribute(HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY, context);

        Map<String, Object> res = new HashMap<>();
        res.put("username", member.getUsername());
        res.put("nickname", member.getNickname());
        return ResponseEntity.ok(res);
    }

    @PostMapping("/auto-logout")
    @org.springframework.transaction.annotation.Transactional
    public ResponseEntity<?> autoLogoutForDemo(HttpServletRequest request) {
        // 발표 시작 시점에 기존 DB의 '혜수(시연계정)' 닉네임을 '혜수'로 고치고 쌓여있던 중복 댓글 모두 삭제
        memberService.findByUsername("hyesoo").ifPresent(m -> {
            if (!"혜수".equals(m.getNickname())) {
                m.setNickname("혜수");
                memberRepository.save(m);
            }
        });
        commentJpaRepository.deleteAll();

        SecurityContextHolder.clearContext();
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        return ResponseEntity.ok(Collections.singletonMap("loggedOut", true));
    }

    /**
     * 프레젠테이션 영상에서 실제 H2 DB에 영속 저장된 테이블(MEMBER, FAVORITE, COMMENT, DESSERT) 레코드를 실시간 조회
     */
    @GetMapping("/db-snapshot")
    public ResponseEntity<?> getDbSnapshot() {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        Map<String, Object> data = new HashMap<>();

        // 1. MEMBER 테이블
        List<Map<String, Object>> members = new ArrayList<>();
        for (Member m : memberRepository.findAll()) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("member_id", m.getId());
            row.put("username", m.getUsername());
            String pw = m.getPassword() != null && m.getPassword().length() > 22
                    ? m.getPassword().substring(0, 22) + "..."
                    : m.getPassword();
            row.put("password", pw);
            row.put("nickname", m.getNickname());
            row.put("role", m.getRole());
            members.add(row);
        }
        data.put("members", members);

        // 2. FAVORITE 테이블
        List<Map<String, Object>> favorites = new ArrayList<>();
        for (Favorite f : favoriteRepository.findAll()) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("favorite_id", f.getId());
            row.put("member_id", f.getMember() != null ? f.getMember().getId() + " (" + f.getMember().getNickname() + ")" : "-");
            row.put("dessert_id", f.getDessert() != null ? f.getDessert().getId() + " (" + f.getDessert().getName() + ")" : "-");
            row.put("is_selected", f.getIsSelected());
            row.put("updated_at", f.getUpdatedAt() != null ? f.getUpdatedAt().format(fmt) : "-");
            favorites.add(row);
        }
        data.put("favorites", favorites);

        // 3. COMMENT 테이블
        List<Map<String, Object>> comments = new ArrayList<>();
        for (Comment c : commentJpaRepository.findAll()) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("comment_id", c.getId());
            row.put("member_id", c.getMember() != null ? c.getMember().getId() + " (" + c.getMember().getNickname() + ")" : c.getUser());
            row.put("dessert_id", c.getDessert() != null ? c.getDessert().getId() + " (" + c.getDessert().getName() + ")" : "-");
            row.put("content", c.getContent());
            row.put("updated_at", c.getUpdatedAt() != null ? c.getUpdatedAt().format(fmt) : (c.getCreatedAt() != null ? c.getCreatedAt().format(fmt) : "-"));
            comments.add(row);
        }
        data.put("comments", comments);

        // 4. DESSERT 테이블 (상위 인기 5개 샘플)
        List<Dessert> allDesserts = dessertJpaRepository.findAll();
        allDesserts.sort((a, b) -> Integer.compare(
                b.getViewCount() + b.getLikeCount() * 2,
                a.getViewCount() + a.getLikeCount() * 2
        ));
        List<Map<String, Object>> desserts = new ArrayList<>();
        for (int i = 0; i < Math.min(5, allDesserts.size()); i++) {
            Dessert d = allDesserts.get(i);
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("dessert_id", d.getId());
            row.put("name", d.getName());
            row.put("category", d.getCategory());
            row.put("view_count", d.getViewCount());
            row.put("like_count", d.getLikeCount());
            desserts.add(row);
        }
        data.put("desserts", desserts);

        return ResponseEntity.ok(data);
    }
}
