package kr.ac.kopo.hhs.todaysdessert.controller;

import kr.ac.kopo.hhs.todaysdessert.domain.Dessert;
import kr.ac.kopo.hhs.todaysdessert.domain.Favorite;
import kr.ac.kopo.hhs.todaysdessert.domain.Member;
import kr.ac.kopo.hhs.todaysdessert.service.DessertService;
import kr.ac.kopo.hhs.todaysdessert.service.FavoriteService;
import kr.ac.kopo.hhs.todaysdessert.service.MemberService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
public class FavoriteController {

    private final FavoriteService favoriteService;
    private final DessertService dessertService;
    private final MemberService memberService;

    public FavoriteController(FavoriteService favoriteService, DessertService dessertService, MemberService memberService) {
        this.favoriteService = favoriteService;
        this.dessertService = dessertService;
        this.memberService = memberService;
    }

    private Member getCurrentMember() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated() && !"anonymousUser".equals(auth.getPrincipal())) {
            return memberService.findByUsername(auth.getName()).orElse(null);
        }
        return null;
    }

    /**
     * 마이페이지(/favorite):
     * 흐름도에 따라 미로그인(No)이면 로그인 페이지(/login)로 이동,
     * 로그인(Yes)이면 DB에서 is_selected = 1 인 즐겨찾기 목록만 필터링하여 조회
     */
    @GetMapping("/favorite")
    public String favoritePage(Model model) {
        Member member = getCurrentMember();
        if (member == null) {
            return "redirect:/login";
        }
        List<Favorite> favorites = favoriteService.getSelectedFavorites(member);
        model.addAttribute("favorites", favorites);
        model.addAttribute("topDesserts", dessertService.findTop5());
        return "favorite";
    }

    /**
     * 상세 페이지에서 즐겨찾기(★) 클릭 시 DB 1/0 토글 API
     */
    @PostMapping("/api/favorites/toggle")
    @ResponseBody
    public ResponseEntity<?> toggleFavorite(
            @RequestParam(value = "dessertId", required = false) Long dessertId,
            @RequestParam(value = "name", required = false) String name) {
        Member member = getCurrentMember();
        if (member == null) {
            Map<String, Object> err = new HashMap<>();
            err.put("authenticated", false);
            err.put("redirectUrl", "/login");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(err);
        }

        Dessert dessert = null;
        if (dessertId != null) {
            dessert = dessertService.findById(dessertId).orElse(null);
        }
        if (dessert == null && name != null && !name.trim().isEmpty()) {
            dessert = dessertService.getOrCreateFallbackDessert(name.trim());
        }
        if (dessert == null) {
            return ResponseEntity.badRequest().body("디저트 정보를 찾을 수 없습니다.");
        }

        int isSelected = favoriteService.toggleFavorite(member, dessert);
        Map<String, Object> result = new HashMap<>();
        result.put("authenticated", true);
        result.put("isSelected", isSelected); // 1 또는 0
        return ResponseEntity.ok(result);
    }

    /**
     * 상세 페이지 로딩 시 현재 디저트의 즐겨찾기 상태(1/0) 확인 API
     */
    @GetMapping("/api/favorites/status")
    @ResponseBody
    public ResponseEntity<?> getFavoriteStatus(
            @RequestParam(value = "dessertId", required = false) Long dessertId,
            @RequestParam(value = "name", required = false) String name) {
        Member member = getCurrentMember();
        Map<String, Object> result = new HashMap<>();
        if (member == null) {
            result.put("authenticated", false);
            result.put("isSelected", 0);
            return ResponseEntity.ok(result);
        }

        Dessert dessert = null;
        if (dessertId != null) {
            dessert = dessertService.findById(dessertId).orElse(null);
        }
        if (dessert == null && name != null && !name.trim().isEmpty()) {
            dessert = dessertService.findByName(name.trim()).orElse(null);
        }

        boolean selected = favoriteService.isDessertSelected(member, dessert);
        result.put("authenticated", true);
        result.put("isSelected", selected ? 1 : 0);
        return ResponseEntity.ok(result);
    }

    /**
     * 마이페이지(/favorite)에서 선택한 디저트들을 일괄 선택 해제(is_selected = 0) 처리
     */
    @PostMapping("/api/favorites/deselect")
    @ResponseBody
    public ResponseEntity<?> deselectFavorites(@RequestParam("names") List<String> names) {
        Member member = getCurrentMember();
        if (member == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("로그인이 필요합니다.");
        }

        List<Dessert> targets = new ArrayList<>();
        for (String name : names) {
            dessertService.findByName(name.trim()).ifPresent(targets::add);
        }
        favoriteService.deselectFavorites(member, targets);

        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        return ResponseEntity.ok(result);
    }
}
