package kr.ac.kopo.hhs.todaysdessert.controller;

import kr.ac.kopo.hhs.todaysdessert.domain.Comment;
import kr.ac.kopo.hhs.todaysdessert.domain.Dessert;
import kr.ac.kopo.hhs.todaysdessert.domain.Member;
import kr.ac.kopo.hhs.todaysdessert.service.CommentService;
import kr.ac.kopo.hhs.todaysdessert.service.DessertService;
import kr.ac.kopo.hhs.todaysdessert.service.MemberService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.time.ZoneId;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/comments")
public class CommentController {

    private final CommentService commentService;
    private final DessertService dessertService;
    private final MemberService memberService;

    @Autowired
    public CommentController(CommentService commentService, DessertService dessertService, MemberService memberService) {
        this.commentService = commentService;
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

    private Dessert resolveDessert(Long dessertId, String dessertName) {
        if (dessertId != null) {
            Dessert found = dessertService.findById(dessertId).orElse(null);
            if (found != null) return found;
        }
        if (dessertName != null && !dessertName.trim().isEmpty()) {
            return dessertService.getOrCreateFallbackDessert(dessertName.trim());
        }
        return null;
    }

    private List<Map<String, Object>> toResponseList(List<Comment> comments, Member currentMember) {
        List<Map<String, Object>> list = new ArrayList<>();
        for (Comment c : comments) {
            Map<String, Object> item = new HashMap<>();
            item.put("id", c.getId());
            item.put("user", c.getUser());
            item.put("text", c.getContent());
            item.put("content", c.getContent());
            long epochMillis = c.getCreatedAt() != null
                    ? c.getCreatedAt().atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
                    : c.getDate();
            item.put("date", epochMillis);
            item.put("updated", c.getUpdatedAt() != null);
            boolean isOwner = currentMember != null && c.getMember() != null
                    && c.getMember().getId().equals(currentMember.getId());
            item.put("isOwner", isOwner);
            list.add(item);
        }
        return list;
    }

    @GetMapping
    public List<Map<String, Object>> getComments(
            @RequestParam(value = "dessertId", required = false) Long dessertId,
            @RequestParam(value = "dessertName", required = false) String dessertName) {
        Member currentMember = getCurrentMember();
        Dessert dessert = resolveDessert(dessertId, dessertName);
        List<Comment> comments = (dessert != null)
                ? commentService.getCommentsByDessert(dessert)
                : commentService.getAllComments();
        return toResponseList(comments, currentMember);
    }

    @PostMapping
    public ResponseEntity<?> addComment(
            @RequestParam(value = "dessertId", required = false) Long dessertId,
            @RequestParam(value = "dessertName", required = false) String dessertName,
            @RequestParam("text") String text) {
        Member currentMember = getCurrentMember();
        if (currentMember == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("로그인이 필요한 기능입니다.");
        }
        if (text == null || text.trim().isEmpty()) {
            return ResponseEntity.badRequest().body("댓글 내용을 입력해주세요.");
        }

        Dessert dessert = resolveDessert(dessertId, dessertName);
        List<Comment> updated = commentService.addComment(currentMember, dessert, text.trim());
        return ResponseEntity.ok(toResponseList(updated, currentMember));
    }

    @PutMapping("/{commentId}")
    public ResponseEntity<?> updateComment(
            @PathVariable("commentId") Long commentId,
            @RequestParam("text") String text) {
        Member currentMember = getCurrentMember();
        if (currentMember == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("로그인이 필요한 기능입니다.");
        }
        try {
            List<Comment> updated = commentService.updateComment(commentId, currentMember, text.trim());
            return ResponseEntity.ok(toResponseList(updated, currentMember));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(e.getMessage());
        }
    }

    @DeleteMapping("/{commentId}")
    public ResponseEntity<?> deleteComment(
            @PathVariable("commentId") Long commentId,
            @RequestParam(value = "password", required = false) String password) {
        Member currentMember = getCurrentMember();
        try {
            List<Comment> updated = commentService.deleteCommentById(commentId, currentMember, password);
            return ResponseEntity.ok(toResponseList(updated, currentMember));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(e.getMessage());
        }
    }
}
