package kr.ac.kopo.hhs.todaysdessert.controller;

import kr.ac.kopo.hhs.todaysdessert.domain.Dessert;
import kr.ac.kopo.hhs.todaysdessert.domain.Member;
import kr.ac.kopo.hhs.todaysdessert.service.DessertService;
import kr.ac.kopo.hhs.todaysdessert.service.FavoriteService;
import kr.ac.kopo.hhs.todaysdessert.service.MemberService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.ArrayList;
import java.util.List;

@Controller
public class ViewController {

    private final DessertService dessertService;
    private final FavoriteService favoriteService;
    private final MemberService memberService;

    @Autowired
    public ViewController(DessertService dessertService, FavoriteService favoriteService, MemberService memberService) {
        this.dessertService = dessertService;
        this.favoriteService = favoriteService;
        this.memberService = memberService;
    }

    private Member getCurrentMember() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated() && !"anonymousUser".equals(auth.getPrincipal())) {
            return memberService.findByUsername(auth.getName()).orElse(null);
        }
        return null;
    }

    @GetMapping({"/", "/home"})
    public String home(Model model) {
        model.addAttribute("topDesserts", dessertService.findTop5());
        return "home";
    }

    @GetMapping("/presentation")
    public String presentation() {
        return "presentation";
    }

    @GetMapping("/category")
    public String category(Model model) {
        model.addAttribute("topDesserts", dessertService.findTop5());
        return "category";
    }

    @GetMapping("/detail")
    public String detail(
            @RequestParam(name = "id", required = false) Long id,
            @RequestParam(name = "name", required = false, defaultValue = "") String name,
            Model model) {
        Dessert dessert = null;
        if (id != null) {
            dessert = dessertService.findById(id).orElse(null);
        }
        if (dessert == null && !name.isEmpty()) {
            dessert = dessertService.findByName(name).orElse(null);
        }
        if (dessert == null) {
            dessert = dessertService.getOrCreateFallbackDessert(name);
        }

        // 상세 페이지 진입 시 해당 디저트의 오늘 클릭 횟수(view_count) +1 DB 반영
        dessertService.incrementViewCount(dessert);

        Member loginMember = getCurrentMember();
        boolean isFavorite = favoriteService.isDessertSelected(loginMember, dessert);

        model.addAttribute("dessert", dessert);
        model.addAttribute("isFavorite", isFavorite);
        model.addAttribute("topDesserts", dessertService.findTop5());
        return "detail";
    }

    @GetMapping("/detail/{id}")
    public String detailById(@PathVariable("id") Long id, Model model) {
        Dessert dessert = dessertService.findById(id)
                .orElseGet(() -> dessertService.getOrCreateFallbackDessert("추천 디저트"));

        // 상세 페이지 진입 시 해당 디저트의 오늘 클릭 횟수(view_count) +1 DB 반영
        dessertService.incrementViewCount(dessert);

        Member loginMember = getCurrentMember();
        boolean isFavorite = favoriteService.isDessertSelected(loginMember, dessert);

        model.addAttribute("dessert", dessert);
        model.addAttribute("isFavorite", isFavorite);
        model.addAttribute("topDesserts", dessertService.findTop5());
        return "detail";
    }

    @GetMapping("/intro")
    public String intro(Model model) {
        model.addAttribute("topDesserts", dessertService.findTop5());
        return "intro";
    }

    @GetMapping("/filter")
    public String filter(Model model) {
        model.addAttribute("topDesserts", dessertService.findTop5());
        return "filter";
    }

    @GetMapping("/month")
    public String month(Model model) {
        model.addAttribute("topDesserts", dessertService.findTop5());
        return "month";
    }

    @GetMapping("/search")
    public String search(
            @RequestParam(name = "query", required = false, defaultValue = "") String query,
            @RequestParam(name = "filters", required = false, defaultValue = "") String filters,
            @RequestParam(name = "excludes", required = false, defaultValue = "") String excludes,
            Model model) {

        List<Dessert> allDesserts = dessertService.findAll();
        List<Dessert> searchResults = new ArrayList<>();

        for (Dessert d : allDesserts) {
            // 메인 홈 전용 '초코칩 쿠키'는 일반 카테고리/전체 목록에서 기존 13종 구성을 해치지 않도록 검색어가 있을 때만 매칭
            if ("초코칩 쿠키".equals(d.getName()) && query.isEmpty()) {
                continue;
            }
            boolean match = true;
            if (!query.isEmpty()) {
                String[] queryWords = query.split("\\s+");
                for (String word : queryWords) {
                    boolean nameMatch = d.getName() != null && d.getName().contains(word);
                    boolean categoryMatch = d.getCategory() != null && d.getCategory().contains(word);
                    boolean tagMatch = d.getTags() != null && d.getTags().contains(word);

                    if (!nameMatch && !categoryMatch && !tagMatch) {
                        match = false;
                        break;
                    }
                }
            }
            // 상세 필터(맛, 온도/계절 메뉴) AND 조건 필터링: 선택한 모든 필터 항목이 tags에 포함되어 있어야만 매칭
            if (match && !filters.isEmpty()) {
                String[] filterArr = filters.split(",");
                String dessertTags = d.getTags() != null ? d.getTags() : "";
                for (String f : filterArr) {
                    String trimmedFilter = f.trim();
                    if (!trimmedFilter.isEmpty() && !dessertTags.contains(trimmedFilter)) {
                        match = false;
                        break;
                    }
                }
            }
            if (match && !excludes.isEmpty()) {
                String[] excludeArr = excludes.split(",");
                for (String ex : excludeArr) {
                    String trimmedEx = ex.trim();
                    if (!trimmedEx.isEmpty() && d.getAllergy() != null && d.getAllergy().contains(trimmedEx)) {
                        match = false;
                        break;
                    }
                }
            }
            if (match) {
                searchResults.add(d);
            }
        }

        String titleStr = "전체 디저트";
        if (!query.isEmpty()) {
            titleStr = "'" + query + "' 검색 결과";
        } else if (!filters.isEmpty() || !excludes.isEmpty()) {
            if (!filters.isEmpty() && !excludes.isEmpty()) {
                titleStr = "'" + filters + "' 검색 결과 ('" + excludes + "' 제외)";
            } else if (!filters.isEmpty()) {
                titleStr = "'" + filters + "' 검색 결과";
            } else if (!excludes.isEmpty()) {
                titleStr = "'" + excludes + "' 제외 검색 결과";
            }
        }

        model.addAttribute("titleStr", titleStr);
        model.addAttribute("hasExcludes", !excludes.isEmpty());
        model.addAttribute("desserts", searchResults);
        model.addAttribute("topDesserts", dessertService.findTop5());

        return "search";
    }

    @org.springframework.web.bind.annotation.PostMapping("/api/desserts/like")
    @org.springframework.web.bind.annotation.ResponseBody
    public org.springframework.http.ResponseEntity<?> likeDessert(
            @RequestParam(value = "dessertId", required = false) Long dessertId,
            @RequestParam(value = "name", required = false) String name) {
        Member currentMember = getCurrentMember();
        if (currentMember == null) {
            return org.springframework.http.ResponseEntity.status(org.springframework.http.HttpStatus.UNAUTHORIZED)
                    .body("로그인이 필요한 기능입니다.");
        }
        try {
            int updatedLikes = dessertService.incrementLikeCount(dessertId, name, currentMember.getId());
            java.util.Map<String, Object> res = new java.util.HashMap<>();
            res.put("likeCount", updatedLikes);
            return org.springframework.http.ResponseEntity.ok(res);
        } catch (IllegalStateException e) {
            return org.springframework.http.ResponseEntity.status(org.springframework.http.HttpStatus.CONFLICT)
                    .body(e.getMessage());
        }
    }
}
